package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.knowledge.config.KnowledgeUploadProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

/**
 * 知识上传校验单元测试。
 */
class KnowledgeUploadValidatorTest {

    @Test
    void validateShouldRejectOversizedFileBeforeContentInspection() {
        KnowledgeUploadProperties properties = properties();
        properties.setMaxFileSizeBytes(3);
        KnowledgeUploadValidator validator = new KnowledgeUploadValidator(properties);
        MockMultipartFile file = new MockMultipartFile("file", "guide.md", "text/markdown", "four".getBytes());

        assertThrows(BusinessException.class, () -> validator.validate(file));
    }

    @Test
    void validateShouldRejectPathTraversalFileName() {
        KnowledgeUploadValidator validator = new KnowledgeUploadValidator(properties());
        MockMultipartFile file = new MockMultipartFile("file", "../guide.md", "text/markdown", "# guide".getBytes());

        assertThrows(BusinessException.class, () -> validator.validate(file));
    }

    @Test
    void validateShouldRejectPdfExtensionWithNonPdfContent() {
        KnowledgeUploadValidator validator = new KnowledgeUploadValidator(properties());
        MockMultipartFile file = new MockMultipartFile("file", "guide.pdf", "application/pdf", "not a PDF".getBytes());

        assertThrows(BusinessException.class, () -> validator.validate(file));
    }

    @Test
    void validateShouldAcceptUtf8Markdown() {
        KnowledgeUploadValidator validator = new KnowledgeUploadValidator(properties());
        MockMultipartFile file = new MockMultipartFile("file", "guide.md", "text/markdown", "# 支付说明".getBytes());

        assertEquals("md", validator.validate(file).getFileType());
    }

    @Test
    void validateChunkCountShouldRejectExcessiveEmbeddingWork() {
        KnowledgeUploadProperties properties = properties();
        properties.setMaxChunkCount(2);
        KnowledgeUploadValidator validator = new KnowledgeUploadValidator(properties);

        assertThrows(BusinessException.class, () -> validator.validateChunkCount(3));
    }

    private KnowledgeUploadProperties properties() {
        return new KnowledgeUploadProperties();
    }
}
