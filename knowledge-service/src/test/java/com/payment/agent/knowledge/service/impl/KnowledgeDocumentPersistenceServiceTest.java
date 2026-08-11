package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

/**
 * 知识文档持久化服务单元测试。
 */
class KnowledgeDocumentPersistenceServiceTest {

    @Test
    void databasePersistenceMethodsShouldBeTransactional() throws NoSuchMethodException {
        assertTransactional(KnowledgeDocumentPersistenceService.class.getMethod(
                "persistProcessingDocument", KbDocument.class, List.class));
        assertTransactional(KnowledgeDocumentPersistenceService.class.getMethod("markIndexed", Long.class));
        assertTransactional(KnowledgeDocumentPersistenceService.class.getMethod("markFailed", Long.class, String.class));
    }

    private void assertTransactional(Method method) {
        assertNotNull(method.getAnnotation(Transactional.class));
    }
}
