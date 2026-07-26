package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.domain.model.TextChunk;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Splits clean text into retrieval-friendly chunks.
 */
public interface TextChunker {

    List<TextChunk> split(String text);
}
