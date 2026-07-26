package com.payment.agent.rag.service;

import com.payment.agent.rag.api.request.ChatRequest;
import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.api.response.ChatResponse;
import com.payment.agent.rag.api.response.KnowledgeSearchResponse;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RAG query and answer generation service.
 */
public interface RagService {

    KnowledgeSearchResponse search(KnowledgeSearchRequest request);

    ChatResponse answer(ChatRequest request);
}
