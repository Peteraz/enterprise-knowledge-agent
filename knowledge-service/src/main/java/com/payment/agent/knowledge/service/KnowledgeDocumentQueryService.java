package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.api.response.KnowledgeDocumentChunkResponse;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentResponse;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document query service for management UI.
 */
public interface KnowledgeDocumentQueryService {

    List<KnowledgeDocumentResponse> listDocuments(Long spaceId);

    List<KnowledgeDocumentChunkResponse> listChunks(Long documentId);

    Long getDocumentSpaceId(Long documentId);

    void deleteDocument(Long documentId);
}
