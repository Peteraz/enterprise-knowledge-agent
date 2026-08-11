package com.payment.agent.knowledge.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.api.response.KnowledgeUploadResponse;
import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.domain.enums.DocumentStatus;
import com.payment.agent.knowledge.domain.model.TextChunk;
import com.payment.agent.knowledge.domain.model.UploadFileMetadata;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.knowledge.service.DocumentParser;
import com.payment.agent.knowledge.service.KnowledgeIngestionService;
import com.payment.agent.knowledge.service.TextChunker;
import com.payment.agent.knowledge.service.TextCleaner;
import com.payment.agent.rag.domain.model.VectorDocument;
import com.payment.agent.rag.service.EmbeddingService;
import com.payment.agent.rag.service.RagIndexService;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 知识入库服务实现。
 */
@Service
public class KnowledgeIngestionServiceImpl implements KnowledgeIngestionService {

    private static final String EXTERNAL_INDEX_FAILURE = "Embedding or Elasticsearch indexing failed";
    private static final int HASH_BUFFER_SIZE = 8 * 1024;

    private final KbSpaceMapper kbSpaceMapper;
    private final KnowledgeUploadValidator uploadValidator;
    private final DocumentParser documentParser;
    private final TextCleaner textCleaner;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final RagIndexService ragIndexService;
    private final KnowledgeDocumentPersistenceService documentPersistenceService;

    public KnowledgeIngestionServiceImpl(
            KbSpaceMapper kbSpaceMapper,
            KnowledgeUploadValidator uploadValidator,
            DocumentParser documentParser,
            TextCleaner textCleaner,
            TextChunker textChunker,
            EmbeddingService embeddingService,
            RagIndexService ragIndexService,
            KnowledgeDocumentPersistenceService documentPersistenceService
    ) {
        this.kbSpaceMapper = kbSpaceMapper;
        this.uploadValidator = uploadValidator;
        this.documentParser = documentParser;
        this.textCleaner = textCleaner;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
        this.ragIndexService = ragIndexService;
        this.documentPersistenceService = documentPersistenceService;
    }

    @Override
    public KnowledgeUploadResponse upload(Long spaceId, MultipartFile file, String tags) {
        validateSpace(spaceId);
        // 在分配解析器、向量或数据库资源前强制校验文件和标签限制。
        UploadFileMetadata uploadMetadata = uploadValidator.validate(file);
        List<String> tagList = uploadValidator.splitAndValidateTags(tags);

        String rawText = documentParser.parse(file);
        String cleanText = textCleaner.clean(rawText);
        List<TextChunk> chunks = textChunker.split(cleanText);
        if (chunks.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Document has no extractable text");
        }
        uploadValidator.validateChunkCount(chunks.size());

        KbDocument document = createDocument(spaceId, file, uploadMetadata, tags, chunks.size());
        List<KbDocumentChunk> persistedChunks = chunks.stream()
                .map(chunk -> createChunk(document, chunk))
                .toList();

        // 此短事务会在远程操作开始前提交 PROCESSING 状态的元数据。
        documentPersistenceService.persistProcessingDocument(document, persistedChunks);

        boolean indexWriteStarted = false;
        try {
            List<float[]> vectors = embeddingService.embedBatch(chunks.stream().map(TextChunk::getContent).toList());
            validateEmbeddingResult(vectors, persistedChunks.size());
            List<VectorDocument> vectorDocuments = persistedChunks.stream()
                    .map(chunk -> toVectorDocument(document, chunk, uploadMetadata.getFileType(), tagList,
                            vectors.get(chunk.getChunkIndex())))
                    .toList();
            // Elasticsearch 对整篇文档的写入不具备原子性，需要补偿部分写入。
            indexWriteStarted = true;
            ragIndexService.indexChunks(vectorDocuments);

            documentPersistenceService.markIndexed(document.getId());
            document.setStatus(DocumentStatus.INDEXED.getCode());
            return toUploadResponse(document);
        } catch (RuntimeException exception) {
            if (indexWriteStarted) {
                compensatePartialIndex(document.getId(), exception);
            }
            recordExternalFailure(document.getId(), exception);
            throw exception;
        }
    }

    private void validateSpace(Long spaceId) {
        if (spaceId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "spaceId is required");
        }
        KbSpace space = kbSpaceMapper.selectById(spaceId);
        if (space == null || !Integer.valueOf(1).equals(space.getStatus())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Knowledge space is not available");
        }
    }

    private void compensatePartialIndex(Long documentId, RuntimeException originalException) {
        try {
            ragIndexService.deleteDocumentVectors(documentId);
        } catch (RuntimeException cleanupException) {
            // 保留原始索引失败作为主因，同时记录清理失败的信息。
            originalException.addSuppressed(cleanupException);
        }
    }

    private void recordExternalFailure(Long documentId, RuntimeException originalException) {
        try {
            // 不持久化模型提供方的异常文本，避免暴露内部端点信息。
            documentPersistenceService.markFailed(documentId, EXTERNAL_INDEX_FAILURE);
        } catch (RuntimeException statusException) {
            originalException.addSuppressed(statusException);
        }
    }

    private void validateEmbeddingResult(List<float[]> vectors, int expectedCount) {
        if (vectors == null || vectors.size() != expectedCount) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Embedding result count does not match document chunks");
        }
    }

    private KnowledgeUploadResponse toUploadResponse(KbDocument document) {
        return new KnowledgeUploadResponse(document.getId(), document.getSpaceId(), document.getFileName(),
                document.getFileType(), document.getChunkCount(), document.getStatus());
    }

    private KbDocument createDocument(Long spaceId, MultipartFile file, UploadFileMetadata metadata,
                                      String tags, int chunkCount) {
        KbDocument document = new KbDocument();
        document.setId(IdWorker.getId());
        document.setSpaceId(spaceId);
        document.setTitle(removeExtension(metadata.getFileName()));
        document.setFileName(metadata.getFileName());
        document.setFileType(metadata.getFileType());
        document.setFileSize(file.getSize());
        document.setContentHash(hash(file));
        document.setChunkCount(chunkCount);
        document.setTags(tags);
        document.setStatus(DocumentStatus.PROCESSING.getCode());
        return document;
    }

    private KbDocumentChunk createChunk(KbDocument document, TextChunk textChunk) {
        KbDocumentChunk chunk = new KbDocumentChunk();
        chunk.setId(IdWorker.getId());
        chunk.setDocumentId(document.getId());
        chunk.setSpaceId(document.getSpaceId());
        chunk.setChunkIndex(textChunk.getIndex());
        chunk.setContent(textChunk.getContent());
        chunk.setTokenEstimate(textChunk.getTokenEstimate());
        chunk.setStatus(DocumentStatus.PROCESSING.getCode());
        return chunk;
    }

    private VectorDocument toVectorDocument(KbDocument document, KbDocumentChunk chunk, String fileType,
                                            List<String> tags, float[] vector) {
        return new VectorDocument(chunk.getId(), document.getId(), document.getSpaceId(), document.getTitle(),
                chunk.getContent(), fileType, tags, vector);
    }

    private String removeExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex <= 0 ? fileName : fileName.substring(0, dotIndex);
    }

    private String hash(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[HASH_BUFFER_SIZE];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Calculate file hash failed");
        }
    }
}
