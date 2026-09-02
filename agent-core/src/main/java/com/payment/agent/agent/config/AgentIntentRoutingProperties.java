package com.payment.agent.agent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 智能体意图路由配置。规则优先可减少明确业务场景中的分类模型调用。
 */
@ConfigurationProperties(prefix = "payment-agent.agent.intent-routing")
public class AgentIntentRoutingProperties {

    private boolean ruleFirstEnabled = true;
    private boolean classifierFallbackEnabled = true;
    private boolean shadowClassificationEnabled = false;

    public boolean isRuleFirstEnabled() {
        return ruleFirstEnabled;
    }

    public void setRuleFirstEnabled(boolean ruleFirstEnabled) {
        this.ruleFirstEnabled = ruleFirstEnabled;
    }

    public boolean isClassifierFallbackEnabled() {
        return classifierFallbackEnabled;
    }

    public void setClassifierFallbackEnabled(boolean classifierFallbackEnabled) {
        this.classifierFallbackEnabled = classifierFallbackEnabled;
    }

    public boolean isShadowClassificationEnabled() {
        return shadowClassificationEnabled;
    }

    public void setShadowClassificationEnabled(boolean shadowClassificationEnabled) {
        this.shadowClassificationEnabled = shadowClassificationEnabled;
    }
}