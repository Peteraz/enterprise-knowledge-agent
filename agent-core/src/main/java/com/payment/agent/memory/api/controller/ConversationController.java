package com.payment.agent.memory.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.memory.api.request.CreateConversationRequest;
import com.payment.agent.memory.api.response.ConversationDetailResponse;
import com.payment.agent.memory.api.response.ConversationMessageResponse;
import com.payment.agent.memory.api.response.ConversationResponse;
import com.payment.agent.memory.entity.ConversationEntity;
import com.payment.agent.memory.entity.MessageEntity;
import com.payment.agent.memory.service.LongTermMemoryService;
import com.payment.agent.user.domain.model.AuthenticatedUser;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：闀挎湡浼氳瘽鍘嗗彶 API锛屼緵鍓嶇鍘嗗彶璁板綍涓庣户缁亰澶╀娇鐢ㄣ€?
 */
@RestController
@PreAuthorize("hasAuthority('chat:use')")
public class ConversationController {

    private final LongTermMemoryService longTermMemoryService;

    public ConversationController(LongTermMemoryService longTermMemoryService) {
        this.longTermMemoryService = longTermMemoryService;
    }

    @PostMapping("/memory/conversations")
    public ApiResult<ConversationResponse> createConversation(@RequestBody(required = false) CreateConversationRequest request, Authentication authentication) {
        ConversationEntity conversation = longTermMemoryService.createConversation(currentUserId(authentication), request == null ? null : request.getTitle());
        return ApiResult.success(toConversationResponse(conversation));
    }

    @GetMapping("/memory/conversations")
    public ApiResult<List<ConversationResponse>> listConversations(
            @RequestParam(required = false) String keyword,
            Authentication authentication
    ) {
        return ApiResult.success(longTermMemoryService.listConversations(currentUserId(authentication), keyword)
                .stream()
                .map(this::toConversationResponse)
                .toList());
    }

    @GetMapping("/memory/conversations/{conversationId}")
    public ApiResult<ConversationDetailResponse> getConversation(
            @PathVariable Long conversationId,
            Authentication authentication
    ) {
        Long userId = currentUserId(authentication);
        ConversationEntity conversation = longTermMemoryService.getConversation(userId, conversationId);
        List<MessageEntity> messages = longTermMemoryService.listHistoryMessages(userId, conversationId);
        return ApiResult.success(new ConversationDetailResponse(
                toConversationResponse(conversation),
                messages.stream().map(this::toMessageResponse).toList()
        ));
    }

    @DeleteMapping("/memory/conversations/{conversationId}")
    public ApiResult<Void> deleteConversation(@PathVariable Long conversationId, Authentication authentication) {
        longTermMemoryService.deleteConversation(currentUserId(authentication), conversationId);
        return ApiResult.success();
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        return user.getUserId();
    }

    private ConversationResponse toConversationResponse(ConversationEntity conversation) {
        return new ConversationResponse(
                String.valueOf(conversation.getId()),
                String.valueOf(conversation.getUserId()),
                conversation.getTitle(),
                conversation.getStatus(),
                conversation.getCreatedTime(),
                conversation.getUpdatedTime()
        );
    }

    private ConversationMessageResponse toMessageResponse(MessageEntity message) {
        return new ConversationMessageResponse(
                String.valueOf(message.getId()),
                String.valueOf(message.getConversationId()),
                message.getRole(),
                message.getContent(),
                message.getTokenCount(),
                message.getCreatedTime()
        );
    }
}
