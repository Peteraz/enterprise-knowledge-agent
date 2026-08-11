package com.payment.agent.rag.service;

import com.payment.agent.rag.domain.model.VectorDocument;
import java.util.List;

/**
 * RAG索引服务接口。
 */
public interface RagIndexService {

    void indexChunks(List<VectorDocument> documents);

    void deleteDocumentVectors(Long documentId);
}
