package com.payment.agent.rag.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.rag.api.request.ChatRequest;
import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.api.response.ChatResponse;
import com.payment.agent.rag.api.response.KnowledgeSearchResponse;
import com.payment.agent.rag.service.RagService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RAG search and chat REST API.
 */
@Validated
@RestController
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/knowledge/search")
    public ApiResult<KnowledgeSearchResponse> search(@Valid @RequestBody KnowledgeSearchRequest request) {
        return ApiResult.success(ragService.search(request));
    }

    @PostMapping("/chat")
    public ApiResult<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ApiResult.success(ragService.answer(request));
    }
}
