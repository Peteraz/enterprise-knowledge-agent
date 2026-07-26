package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.api.response.KnowledgeUploadResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document ingestion use case.
 */
public interface KnowledgeIngestionService {

    KnowledgeUploadResponse upload(Long spaceId, MultipartFile file, String tags);
}
