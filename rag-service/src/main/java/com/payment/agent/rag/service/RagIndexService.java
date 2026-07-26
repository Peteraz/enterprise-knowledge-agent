package com.payment.agent.rag.service;

import com.payment.agent.rag.domain.model.VectorDocument;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Indexing entry used by knowledge ingestion.
 */
public interface RagIndexService {

    void indexChunks(List<VectorDocument> documents);
}
