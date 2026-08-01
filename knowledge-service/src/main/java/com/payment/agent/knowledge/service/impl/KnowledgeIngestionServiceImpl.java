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
import com.payment.agent.knowledge.mapper.KbDocumentChunkMapper;
import com.payment.agent.knowledge.mapper.KbDocumentMapper;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.knowledge.service.DocumentParser;
import com.payment.agent.knowledge.service.KnowledgeIngestionService;
import com.payment.agent.knowledge.service.TextChunker;
import com.payment.agent.knowledge.service.TextCleaner;
import com.payment.agent.rag.domain.model.VectorDocument;
import com.payment.agent.rag.service.EmbeddingService;
import com.payment.agent.rag.service.RagIndexService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @description 知识文档入库服务实现，串联解析、清洗、切分、向量化和索引写入流程。
 * @since 0.0.1
 */
@Service
public class KnowledgeIngestionServiceImpl implements KnowledgeIngestionService {

    private static final List<String> SUPPORTED_TYPES = List.of("pdf", "docx", "md", "markdown");

    private final KbSpaceMapper kbSpaceMapper;
    private final KbDocumentMapper kbDocumentMapper;
    private final KbDocumentChunkMapper kbDocumentChunkMapper;
    private final DocumentParser documentParser;
    private final TextCleaner textCleaner;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final RagIndexService ragIndexService;

    public KnowledgeIngestionServiceImpl(
            KbSpaceMapper kbSpaceMapper,
            KbDocumentMapper kbDocumentMapper,
            KbDocumentChunkMapper kbDocumentChunkMapper,
            DocumentParser documentParser,
            TextCleaner textCleaner,
            TextChunker textChunker,
            EmbeddingService embeddingService,
            RagIndexService ragIndexService
    ) {
        this.kbSpaceMapper = kbSpaceMapper;
        this.kbDocumentMapper = kbDocumentMapper;
        this.kbDocumentChunkMapper = kbDocumentChunkMapper;
        this.documentParser = documentParser;
        this.textCleaner = textCleaner;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
        this.ragIndexService = ragIndexService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeUploadResponse upload(Long spaceId, MultipartFile file, String tags) {
        validate(spaceId, file);
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        String fileType = detectFileType(fileName);

        // 入库流程保持线性：解析原文、清洗噪声、切分 chunk，再分别写 MySQL 和向量索引。
        String rawText = documentParser.parse(file);
        String cleanText = textCleaner.clean(rawText);
        List<TextChunk> chunks = textChunker.split(cleanText);
        if (chunks.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Document has no extractable text");
        }

        KbDocument document = createDocument(spaceId, file, fileName, fileType, tags, chunks.size());
        kbDocumentMapper.insert(document);

        List<KbDocumentChunk> persistedChunks = chunks.stream()
                .map(chunk -> createChunk(document, chunk))
                .toList();
        persistedChunks.forEach(kbDocumentChunkMapper::insert);

        // Embedding 与已持久化 chunk 按 chunkIndex 对齐，确保 ES 文档可以回查 MySQL 原文。
        List<float[]> vectors = embeddingService.embedBatch(chunks.stream().map(TextChunk::content).toList());
        List<String> tagList = splitTags(tags);
        List<VectorDocument> vectorDocuments = persistedChunks.stream()
                .map(chunk -> toVectorDocument(document, chunk, fileType, tagList, vectors.get(chunk.getChunkIndex())))
                .toList();
        ragIndexService.indexChunks(vectorDocuments);

        document.setStatus(DocumentStatus.INDEXED.getCode());
        kbDocumentMapper.update(document);
        return new KnowledgeUploadResponse(
                document.getId(),
                document.getSpaceId(),
                document.getFileName(),
                document.getFileType(),
                document.getChunkCount(),
                document.getStatus()
        );
    }

    private void validate(Long spaceId, MultipartFile file) {
        if (spaceId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "spaceId is required");
        }
        KbSpace space = kbSpaceMapper.selectById(spaceId);
        if (space == null || !Integer.valueOf(1).equals(space.getStatus())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Knowledge space is not available");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "File is required");
        }
        String fileType = detectFileType(file.getOriginalFilename());
        if (!SUPPORTED_TYPES.contains(fileType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Unsupported file type: " + fileType);
        }
    }

    private KbDocument createDocument(
            Long spaceId,
            MultipartFile file,
            String fileName,
            String fileType,
            String tags,
            int chunkCount
    ) {
        KbDocument document = new KbDocument();
        document.setId(IdWorker.getId());
        document.setSpaceId(spaceId);
        document.setTitle(removeExtension(fileName));
        document.setFileName(fileName);
        document.setFileType(fileType);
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
        chunk.setChunkIndex(textChunk.index());
        chunk.setContent(textChunk.content());
        chunk.setTokenEstimate(textChunk.tokenEstimate());
        chunk.setStatus(DocumentStatus.INDEXED.getCode());
        return chunk;
    }

    private VectorDocument toVectorDocument(
            KbDocument document,
            KbDocumentChunk chunk,
            String fileType,
            List<String> tags,
            float[] vector
    ) {
        return new VectorDocument(
                chunk.getId(),
                document.getId(),
                document.getSpaceId(),
                document.getTitle(),
                chunk.getContent(),
                fileType,
                tags,
                vector
        );
    }

    private String detectFileType(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private String removeExtension(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            return fileName;
        }
        return fileName.substring(0, fileName.lastIndexOf('.'));
    }

    private List<String> splitTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .toList();
    }

    private String hash(MultipartFile file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(file.getBytes()));
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Calculate file hash failed");
        }
    }
}
