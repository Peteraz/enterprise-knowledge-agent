package com.payment.agent.rag.service;

import com.payment.agent.rag.domain.model.RagSearchResult;
import com.payment.agent.rag.domain.model.VectorDocument;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Vector store contract for knowledge chunks.
 */
public interface VectorStoreService {

    void ensureIndex();

    void upsert(List<VectorDocument> documents);

    void deleteByDocumentId(Long documentId);

    List<RagSearchResult> search(String query, Long spaceId, int topK);
}
