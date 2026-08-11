package com.payment.agent.rag.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.common.security.SpaceAccessValidator;
import com.payment.agent.rag.api.request.ChatRequest;
import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.api.response.ChatResponse;
import com.payment.agent.rag.api.response.KnowledgeSearchResponse;
import com.payment.agent.rag.service.RagService;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * RAG接口控制器。
 */
@Validated
@RestController
@PreAuthorize("hasAuthority('chat:use')")
public class RagController {

    private static final Long DEFAULT_SPACE_ID = 1L;

    private final RagService ragService;
    private final SpaceAccessValidator spaceAccessValidator;

    public RagController(RagService ragService, SpaceAccessValidator spaceAccessValidator) {
        this.ragService = ragService;
        this.spaceAccessValidator = spaceAccessValidator;
    }

    @PostMapping("/knowledge/search")
    public ApiResult<KnowledgeSearchResponse> search(@Valid @RequestBody KnowledgeSearchRequest request,
                                                      Authentication authentication) {
        Long spaceId = resolveSpaceId(request.getSpaceId());
        spaceAccessValidator.validateReadable(currentUserId(authentication), spaceId);
        request.setSpaceId(spaceId);
        return ApiResult.success(ragService.search(request));
    }

    @PostMapping("/chat")
    public ApiResult<ChatResponse> chat(@Valid @RequestBody ChatRequest request, Authentication authentication) {
        Long spaceId = resolveSpaceId(request.getSpaceId());
        spaceAccessValidator.validateReadable(currentUserId(authentication), spaceId);
        request.setSpaceId(spaceId);
        return ApiResult.success(ragService.answer(request));
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        return ((AuthenticatedUser) authentication.getPrincipal()).getUserId();
    }

    /**
 * RAG接口控制器。
 */
    private Long resolveSpaceId(Long requestedSpaceId) {
        return requestedSpaceId == null ? DEFAULT_SPACE_ID : requestedSpaceId;
    }
}
