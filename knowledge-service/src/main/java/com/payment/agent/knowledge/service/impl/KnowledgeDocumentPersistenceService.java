package com.payment.agent.knowledge.service.impl;

import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import com.payment.agent.knowledge.domain.enums.DocumentStatus;
import com.payment.agent.knowledge.mapper.KbDocumentChunkMapper;
import com.payment.agent.knowledge.mapper.KbDocumentMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 知识文档持久化服务接口。
 */
@Service
public class KnowledgeDocumentPersistenceService {

    private static final int MAX_ERROR_MESSAGE_LENGTH = 500;

    private final KbDocumentMapper kbDocumentMapper;
    private final KbDocumentChunkMapper kbDocumentChunkMapper;

    public KnowledgeDocumentPersistenceService(KbDocumentMapper kbDocumentMapper,
                                               KbDocumentChunkMapper kbDocumentChunkMapper) {
        this.kbDocumentMapper = kbDocumentMapper;
        this.kbDocumentChunkMapper = kbDocumentChunkMapper;
    }

    /**
 * 知识文档持久化服务接口。
 */
    @Transactional
    public void persistProcessingDocument(KbDocument document, List<KbDocumentChunk> chunks) {
        kbDocumentMapper.insert(document);
        chunks.forEach(kbDocumentChunkMapper::insert);
    }

    /**
 * 知识文档持久化服务接口。
 */
    @Transactional
    public void markIndexed(Long documentId) {
        updateStatus(documentId, DocumentStatus.INDEXED.getCode(), null);
    }

    /**
 * 知识文档持久化服务接口。
 */
    @Transactional
    public void markFailed(Long documentId, String failureMessage) {
        updateStatus(documentId, DocumentStatus.FAILED.getCode(), truncate(failureMessage));
    }

    private void updateStatus(Long documentId, int status, String errorMessage) {
        KbDocument document = new KbDocument();
        document.setId(documentId);
        document.setStatus(status);
        document.setErrorMessage(errorMessage);
        kbDocumentMapper.update(document);
    }

    private String truncate(String message) {
        if (message == null || message.isBlank()) {
            return "Indexing failed";
        }
        return message.length() <= MAX_ERROR_MESSAGE_LENGTH
                ? message
                : message.substring(0, MAX_ERROR_MESSAGE_LENGTH);
    }
}
