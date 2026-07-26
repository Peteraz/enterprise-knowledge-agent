package com.payment.agent.knowledge.service.impl;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.service.DocumentParser;
import java.io.InputStream;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Apache Tika based parser for PDF, DOCX and Markdown.
 */
@Service
public class TikaDocumentParser implements DocumentParser {

    private final Tika tika = new Tika();

    @Override
    public String parse(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return tika.parseToString(inputStream);
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Parse document failed: " + file.getOriginalFilename());
        }
    }
}
