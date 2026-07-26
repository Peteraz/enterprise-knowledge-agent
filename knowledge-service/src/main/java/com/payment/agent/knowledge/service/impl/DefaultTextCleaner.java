package com.payment.agent.knowledge.service.impl;

import com.payment.agent.knowledge.service.TextCleaner;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Default text cleaner for RAG ingestion.
 */
@Service
public class DefaultTextCleaner implements TextCleaner {

    @Override
    public String clean(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }
        return rawText
                .replace('\u00A0', ' ')
                .replaceAll("(?m)^\\s{0,3}#{1,6}\\s*", "")
                .replaceAll("(?m)^\\s*>\\s?", "")
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
