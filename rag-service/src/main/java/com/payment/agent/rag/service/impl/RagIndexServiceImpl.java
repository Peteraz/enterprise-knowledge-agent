package com.payment.agent.rag.service.impl;

import com.payment.agent.rag.domain.model.VectorDocument;
import com.payment.agent.rag.service.RagIndexService;
import com.payment.agent.rag.service.VectorStoreService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RAG indexing implementation.
 */
@Service
public class RagIndexServiceImpl implements RagIndexService {

    private final VectorStoreService vectorStoreService;

    public RagIndexServiceImpl(VectorStoreService vectorStoreService) {
        this.vectorStoreService = vectorStoreService;
    }

    @Override
    public void indexChunks(List<VectorDocument> documents) {
        vectorStoreService.upsert(documents);
    }
}
