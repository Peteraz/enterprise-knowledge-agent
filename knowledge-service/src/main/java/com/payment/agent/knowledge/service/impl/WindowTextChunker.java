package com.payment.agent.knowledge.service.impl;

import com.payment.agent.knowledge.domain.model.TextChunk;
import com.payment.agent.knowledge.service.TextChunker;
import com.payment.agent.rag.config.RagProperties;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Window chunker with overlap and sentence boundary preference.
 */
@Service
public class WindowTextChunker implements TextChunker {

    private static final int CHARS_PER_TOKEN_ESTIMATE = 2;

    private final RagProperties ragProperties;

    public WindowTextChunker(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    @Override
    public List<TextChunk> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        int targetSize = ragProperties.getChunk().getTargetSize();
        int overlapSize = ragProperties.getChunk().getOverlapSize();
        List<TextChunk> chunks = new ArrayList<>();
        int start = 0;
        int index = 0;
        while (start < text.length()) {
            int end = chooseEnd(text, start, targetSize);
            String content = text.substring(start, end).trim();
            if (!content.isBlank()) {
                chunks.add(new TextChunk(index++, content, Math.max(1, content.length() / CHARS_PER_TOKEN_ESTIMATE)));
            }
            if (end >= text.length()) {
                break;
            }
            start = Math.max(0, end - overlapSize);
            if (start >= end) {
                start = end;
            }
        }
        return chunks;
    }

    private int chooseEnd(String text, int start, int targetSize) {
        int hardEnd = Math.min(text.length(), start + targetSize);
        int softEnd = Math.min(text.length(), start + targetSize + targetSize / 4);
        int minEnd = Math.min(text.length(), start + targetSize * 3 / 5);
        int boundary = lastBoundary(text, minEnd, softEnd);
        return boundary > start ? boundary : hardEnd;
    }

    private int lastBoundary(String text, int fromInclusive, int toExclusive) {
        int boundary = -1;
        String boundaryChars = "\n。！？.!?；;";
        for (int i = fromInclusive; i < toExclusive; i++) {
            if (boundaryChars.indexOf(text.charAt(i)) >= 0) {
                boundary = i + 1;
            }
        }
        return boundary;
    }
}
