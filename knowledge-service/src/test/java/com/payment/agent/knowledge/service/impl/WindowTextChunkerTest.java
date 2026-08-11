package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.payment.agent.rag.config.RagProperties;
import org.junit.jupiter.api.Test;

/**
 * 窗口文本分块器单元测试。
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
        assertTrue(chunks.stream().allMatch(chunk -> chunk.getContent().length() <= 100));
        assertFalse(chunks.get(0).getContent().equals(chunks.get(1).getContent()));
    }
}
