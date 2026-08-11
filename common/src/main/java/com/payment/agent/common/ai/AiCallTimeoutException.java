package com.payment.agent.common.ai;

/**
 * AI 调用超过单次执行时限。
 */
public class AiCallTimeoutException extends RuntimeException {

    public AiCallTimeoutException() {
        super("AI 调用超时");
    }
}
