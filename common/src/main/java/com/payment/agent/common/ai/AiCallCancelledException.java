package com.payment.agent.common.ai;

/**
 * AI 调用因客户端断连或服务停止而取消。
 */
public class AiCallCancelledException extends RuntimeException {

    public AiCallCancelledException() {
        super("AI 调用已取消");
    }
}
