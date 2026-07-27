package com.payment.agent.knowledge.service.impl;

import com.payment.agent.knowledge.domain.model.TextChunk;
import com.payment.agent.knowledge.service.TextChunker;
import com.payment.agent.rag.config.RagProperties;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description 支持重叠窗口和句子边界优先的文本切分器。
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
        // 使用滑动窗口切分长文档，保留少量重叠内容，避免关键语义被切在两个 chunk 边界外。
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
        // 在合理长度范围内优先选择句子或段落边界，让召回片段更完整、可读。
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
