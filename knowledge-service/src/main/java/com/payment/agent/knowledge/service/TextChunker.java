package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.domain.model.TextChunk;
import java.util.List;

/**
 * 文本分块服务接口。
 */
public interface TextChunker {

    List<TextChunk> split(String text);
}
