package com.payment.agent.rag.service;

import com.payment.agent.rag.api.request.ChatRequest;
import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.api.response.ChatResponse;
import com.payment.agent.rag.api.response.KnowledgeSearchResponse;

/**
 * RAG服务接口。
 */
public interface RagService {

    KnowledgeSearchResponse search(KnowledgeSearchRequest request);

    ChatResponse answer(ChatRequest request);
}
