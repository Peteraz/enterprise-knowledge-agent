package com.payment.agent.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentChunkResponse;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentResponse;
import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import com.payment.agent.knowledge.mapper.KbDocumentChunkMapper;
import com.payment.agent.knowledge.mapper.KbDocumentMapper;
import com.payment.agent.knowledge.service.KnowledgeDocumentQueryService;
import com.payment.agent.rag.service.VectorStoreService;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description MyBatis Plus implementation for knowledge document management.
 */
@Service
public class KnowledgeDocumentQueryServiceImpl implements KnowledgeDocumentQueryService {

    private final KbDocumentMapper kbDocumentMapper;
    private final KbDocumentChunkMapper kbDocumentChunkMapper;
    private final VectorStoreService vectorStoreService;

    public KnowledgeDocumentQueryServiceImpl(
            KbDocumentMapper kbDocumentMapper,
            KbDocumentChunkMapper kbDocumentChunkMapper,
            VectorStoreService vectorStoreService
    ) {
        this.kbDocumentMapper = kbDocumentMapper;
        this.kbDocumentChunkMapper = kbDocumentChunkMapper;
        this.vectorStoreService = vectorStoreService;
    }

    @Override
    public List<KnowledgeDocumentResponse> listDocuments(Long spaceId) {
        LambdaQueryWrapper<KbDocument> wrapper = new LambdaQueryWrapper<KbDocument>()
                .eq(spaceId != null, KbDocument::getSpaceId, spaceId)
                .orderByDesc(KbDocument::getCreatedTime);
        return kbDocumentMapper.selectList(wrapper).stream()
                .map(this::toDocumentResponse)
                .toList();
    }

    @Override
    public List<KnowledgeDocumentChunkResponse> listChunks(Long documentId) {
        KbDocument document = getRequiredDocument(documentId);
        return kbDocumentChunkMapper.selectList(new LambdaQueryWrapper<KbDocumentChunk>()
                        .eq(KbDocumentChunk::getDocumentId, documentId)
                        .orderByAsc(KbDocumentChunk::getChunkIndex))
                .stream()
                .map(this::toChunkResponse)
                .toList();
    }

    @Override
    public Long getDocumentSpaceId(Long documentId) {
        return getRequiredDocument(documentId).getSpaceId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long documentId) {
        KbDocument document = getRequiredDocument(documentId);
        vectorStoreService.deleteByDocumentId(documentId);
        kbDocumentChunkMapper.delete(new LambdaQueryWrapper<KbDocumentChunk>()
                .eq(KbDocumentChunk::getDocumentId, documentId));
        kbDocumentMapper.deleteById(documentId);
    }

    private KbDocument getRequiredDocument(Long documentId) {
        Objects.requireNonNull(documentId, "documentId is required");
        KbDocument document = kbDocumentMapper.selectById(documentId);
        if (document == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Knowledge document not found: " + documentId);
        }
        return document;
    }

    private KnowledgeDocumentResponse toDocumentResponse(KbDocument document) {
        return new KnowledgeDocumentResponse(
                document.getId(),
                document.getSpaceId(),
                document.getTitle(),
                document.getFileName(),
                document.getFileType(),
                document.getFileSize(),
                document.getChunkCount(),
                document.getTags(),
                document.getStatus(),
                document.getErrorMessage(),
                document.getCreatedTime(),
                document.getUpdatedTime()
        );
    }

    private KnowledgeDocumentChunkResponse toChunkResponse(KbDocumentChunk chunk) {
        return new KnowledgeDocumentChunkResponse(
                chunk.getId(),
                chunk.getDocumentId(),
                chunk.getSpaceId(),
                chunk.getChunkIndex(),
                chunk.getContent(),
                chunk.getTokenEstimate(),
                chunk.getStatus(),
                chunk.getCreatedTime()
        );
    }
}
