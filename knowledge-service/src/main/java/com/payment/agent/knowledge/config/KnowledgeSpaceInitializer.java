package com.payment.agent.knowledge.config;

import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动后初始化默认知识空间，保证演示环境和本地环境都有可用的 spaceId。
 */
@Component
public class KnowledgeSpaceInitializer implements ApplicationRunner {

    private final KnowledgeSpaceService knowledgeSpaceService;

    public KnowledgeSpaceInitializer(KnowledgeSpaceService knowledgeSpaceService) {
        this.knowledgeSpaceService = knowledgeSpaceService;
    }

    @Override
    public void run(ApplicationArguments args) {
        knowledgeSpaceService.ensureDefaultSpace();
    }
}
