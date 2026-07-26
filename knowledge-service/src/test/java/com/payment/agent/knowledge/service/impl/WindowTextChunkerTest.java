package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.payment.agent.rag.config.RagProperties;
import org.junit.jupiter.api.Test;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for text chunking.
 */
class WindowTextChunkerTest {

    @Test
    void splitShouldCreateOverlappedChunksNearTargetSize() {
        RagProperties properties = new RagProperties();
        properties.getChunk().setTargetSize(80);
        properties.getChunk().setOverlapSize(12);
        WindowTextChunker chunker = new WindowTextChunker(properties);

        String text = """
                订单退款失败时，客服需要先查询订单支付状态。
                如果订单支付成功，再查询退款记录和渠道错误码。
                如果错误码是 BALANCE_NOT_ENOUGH，应通知财务充值后重新发起退款。
                如果错误码是 RISK_REJECTED，应升级技术支持处理。
                """;

        var chunks = chunker.split(text);

        assertTrue(chunks.size() > 1);
        assertTrue(chunks.stream().allMatch(chunk -> chunk.content().length() <= 100));
        assertFalse(chunks.get(0).content().equals(chunks.get(1).content()));
    }
}
