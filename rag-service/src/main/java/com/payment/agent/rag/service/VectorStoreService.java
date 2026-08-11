package com.payment.agent.rag.service;

import com.payment.agent.rag.domain.model.RagSearchResult;
import com.payment.agent.rag.domain.model.VectorDocument;
import java.util.List;

/**
 * 向量存储服务接口。
 */
public interface VectorStoreService {

    void ensureIndex();

    void upsert(List<VectorDocument> documents);

    void deleteByDocumentId(Long documentId);

    List<RagSearchResult> search(String query, Long spaceId, int topK);
}
