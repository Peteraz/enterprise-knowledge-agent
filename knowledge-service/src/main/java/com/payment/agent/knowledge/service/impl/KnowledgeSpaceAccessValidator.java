package com.payment.agent.knowledge.service.impl;

import com.payment.agent.common.security.SpaceAccessValidator;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import org.springframework.stereotype.Service;

/**
 * 知识知识空间访问权限校验器。
 */
@Service
public class KnowledgeSpaceAccessValidator implements SpaceAccessValidator {

    private final KnowledgeSpaceService knowledgeSpaceService;

    public KnowledgeSpaceAccessValidator(KnowledgeSpaceService knowledgeSpaceService) {
        this.knowledgeSpaceService = knowledgeSpaceService;
    }

    @Override
    public void validateReadable(Long userId, Long spaceId) {
        knowledgeSpaceService.validateReadable(userId, spaceId);
    }
}
