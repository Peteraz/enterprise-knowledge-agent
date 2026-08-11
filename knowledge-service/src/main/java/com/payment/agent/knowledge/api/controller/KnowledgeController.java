package com.payment.agent.knowledge.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentChunkResponse;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentResponse;
import com.payment.agent.knowledge.api.response.KnowledgeSpaceResponse;
import com.payment.agent.knowledge.api.response.KnowledgeUploadResponse;
import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.service.KnowledgeDocumentQueryService;
import com.payment.agent.knowledge.service.KnowledgeIngestionService;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import java.util.List;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 知识接口控制器。
 */
@Validated
@RestController
public class KnowledgeController {

    private final KnowledgeIngestionService knowledgeIngestionService;
    private final KnowledgeDocumentQueryService knowledgeDocumentQueryService;
    private final KnowledgeSpaceService knowledgeSpaceService;

    public KnowledgeController(
            KnowledgeIngestionService knowledgeIngestionService,
            KnowledgeDocumentQueryService knowledgeDocumentQueryService,
            KnowledgeSpaceService knowledgeSpaceService
    ) {
        this.knowledgeIngestionService = knowledgeIngestionService;
        this.knowledgeDocumentQueryService = knowledgeDocumentQueryService;
        this.knowledgeSpaceService = knowledgeSpaceService;
    }

    @GetMapping("/knowledge/spaces")
    public ApiResult<List<KnowledgeSpaceResponse>> listSpaces(Authentication authentication) {
        return ApiResult.success(knowledgeSpaceService.listAccessibleSpaces(currentUserId(authentication)).stream()
                .map(this::toSpaceResponse)
                .toList());
    }

    @PreAuthorize("hasAuthority('knowledge:manage')")
    @PostMapping("/knowledge/upload")
    public ApiResult<KnowledgeUploadResponse> upload(
            @RequestParam @NotNull Long spaceId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String tags,
            Authentication authentication
    ) {
        knowledgeSpaceService.validateWritable(currentUserId(authentication), spaceId);
        return ApiResult.success(knowledgeIngestionService.upload(spaceId, file, tags));
    }

    @PreAuthorize("hasAuthority('knowledge:manage')")
    @GetMapping("/knowledge/documents")
    public ApiResult<List<KnowledgeDocumentResponse>> listDocuments(
            @RequestParam(required = false) Long spaceId,
            Authentication authentication
    ) {
        Long resolvedSpaceId = spaceId == null ? KnowledgeSpaceService.DEFAULT_SPACE_ID : spaceId;
        knowledgeSpaceService.validateReadable(currentUserId(authentication), resolvedSpaceId);
        return ApiResult.success(knowledgeDocumentQueryService.listDocuments(resolvedSpaceId));
    }

    @PreAuthorize("hasAuthority('knowledge:manage')")
    @GetMapping("/knowledge/documents/{documentId}/chunks")
    public ApiResult<List<KnowledgeDocumentChunkResponse>> listChunks(
            @PathVariable Long documentId,
            Authentication authentication
    ) {
        Long spaceId = knowledgeDocumentQueryService.getDocumentSpaceId(documentId);
        knowledgeSpaceService.validateReadable(currentUserId(authentication), spaceId);
        return ApiResult.success(knowledgeDocumentQueryService.listChunks(documentId));
    }

    @PreAuthorize("hasAuthority('knowledge:manage')")
    @DeleteMapping("/knowledge/documents/{documentId}")
    public ApiResult<Void> deleteDocument(@PathVariable Long documentId, Authentication authentication) {
        Long spaceId = knowledgeDocumentQueryService.getDocumentSpaceId(documentId);
        knowledgeSpaceService.validateWritable(currentUserId(authentication), spaceId);
        knowledgeDocumentQueryService.deleteDocument(documentId);
        return ApiResult.success();
    }

    private KnowledgeSpaceResponse toSpaceResponse(KbSpace space) {
        return new KnowledgeSpaceResponse(
                String.valueOf(space.getId()),
                space.getSpaceName(),
                space.getDescription(),
                space.getStatus(),
                space.getCreatedTime(),
                space.getUpdatedTime()
        );
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        return user.getUserId();
    }
}
