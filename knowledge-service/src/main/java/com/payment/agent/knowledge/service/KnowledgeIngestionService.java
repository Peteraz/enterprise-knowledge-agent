package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.api.response.KnowledgeUploadResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 知识入库服务接口。
 */
public interface KnowledgeIngestionService {

    KnowledgeUploadResponse upload(Long spaceId, MultipartFile file, String tags);
}
