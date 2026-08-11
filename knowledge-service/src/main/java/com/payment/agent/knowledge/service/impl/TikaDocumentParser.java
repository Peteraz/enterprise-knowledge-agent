package com.payment.agent.knowledge.service.impl;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.config.KnowledgeUploadProperties;
import com.payment.agent.knowledge.service.DocumentParser;
import java.io.InputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Tika 文档解析器。
 */
@Service
public class TikaDocumentParser implements DocumentParser {

    private final KnowledgeUploadProperties uploadProperties;

    public TikaDocumentParser(KnowledgeUploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
    }

    @Override
    public String parse(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            BodyContentHandler handler = new BodyContentHandler(uploadProperties.getMaxExtractedTextCharacters());
            new AutoDetectParser().parse(inputStream, handler, new Metadata(), new ParseContext());
            return handler.toString();
        } catch (Exception exception) {
            // API 响应不得暴露解析器细节或用户可控的文件名。
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Parse document failed");
        }
    }
}
