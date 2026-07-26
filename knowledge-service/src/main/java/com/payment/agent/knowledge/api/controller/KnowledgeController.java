package com.payment.agent.knowledge.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentChunkResponse;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentResponse;
import com.payment.agent.knowledge.api.response.KnowledgeUploadResponse;
import com.payment.agent.knowledge.service.KnowledgeDocumentQueryService;
import com.payment.agent.knowledge.service.KnowledgeIngestionService;
import java.util.List;
import jakarta.validation.constraints.NotNull;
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
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document management API.
 */
@Validated
@RestController
public class KnowledgeController {

    private final KnowledgeIngestionService knowledgeIngestionService;
    private final KnowledgeDocumentQueryService knowledgeDocumentQueryService;

    public KnowledgeController(
            KnowledgeIngestionService knowledgeIngestionService,
            KnowledgeDocumentQueryService knowledgeDocumentQueryService
    ) {
        this.knowledgeIngestionService = knowledgeIngestionService;
        this.knowledgeDocumentQueryService = knowledgeDocumentQueryService;
    }

    @PostMapping("/knowledge/upload")
    public ApiResult<KnowledgeUploadResponse> upload(
            @RequestParam @NotNull Long spaceId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String tags
    ) {
        return ApiResult.success(knowledgeIngestionService.upload(spaceId, file, tags));
    }

    @GetMapping("/knowledge/documents")
    public ApiResult<List<KnowledgeDocumentResponse>> listDocuments(@RequestParam(required = false) Long spaceId) {
        return ApiResult.success(knowledgeDocumentQueryService.listDocuments(spaceId));
    }

    @GetMapping("/knowledge/documents/{documentId}/chunks")
    public ApiResult<List<KnowledgeDocumentChunkResponse>> listChunks(@PathVariable Long documentId) {
        return ApiResult.success(knowledgeDocumentQueryService.listChunks(documentId));
    }

    @DeleteMapping("/knowledge/documents/{documentId}")
    public ApiResult<Void> deleteDocument(@PathVariable Long documentId) {
        knowledgeDocumentQueryService.deleteDocument(documentId);
        return ApiResult.success();
    }
}
