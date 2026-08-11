package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.api.response.KnowledgeDocumentChunkResponse;
import com.payment.agent.knowledge.api.response.KnowledgeDocumentResponse;
import java.util.List;

/**
 * 知识文档查询服务接口。
 */
public interface KnowledgeDocumentQueryService {

    List<KnowledgeDocumentResponse> listDocuments(Long spaceId);

    List<KnowledgeDocumentChunkResponse> listChunks(Long documentId);

    Long getDocumentSpaceId(Long documentId);

    void deleteDocument(Long documentId);
}
