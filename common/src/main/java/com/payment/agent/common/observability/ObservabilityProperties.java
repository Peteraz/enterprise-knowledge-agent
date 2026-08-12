package com.payment.agent.common.observability;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 请求日志与可观测性相关的运行参数。
 */
@Component
@ConfigurationProperties(prefix = "payment-agent.observability")
public class ObservabilityProperties {

    private Duration slowRequestThreshold = Duration.ofSeconds(1);

    public Duration getSlowRequestThreshold() {
        return slowRequestThreshold;
    }

    public void setSlowRequestThreshold(Duration slowRequestThreshold) {
        this.slowRequestThreshold = slowRequestThreshold;
    }
}