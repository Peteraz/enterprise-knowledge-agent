package com.payment.agent.agent.domain.model;

import com.payment.agent.agent.domain.enums.AgentStepType;
import java.time.Instant;

/**
 * 智能体步骤数据模型。
 */
public final class AgentStep {
    private final int sequence;
    private final AgentStepType type;
    private final String name;
    private final String content;
    private final Instant createdAt;

    @com.fasterxml.jackson.annotation.JsonCreator
    public AgentStep(
            @com.fasterxml.jackson.annotation.JsonProperty("sequence") int sequence,
            @com.fasterxml.jackson.annotation.JsonProperty("type") AgentStepType type,
            @com.fasterxml.jackson.annotation.JsonProperty("name") String name,
            @com.fasterxml.jackson.annotation.JsonProperty("content") String content,
            @com.fasterxml.jackson.annotation.JsonProperty("createdAt") Instant createdAt
    ) {
        this.sequence = sequence;
        this.type = type;
        this.name = name;
        this.content = content;
        this.createdAt = createdAt;
    }

    public int sequence() {
        return sequence;
    }

    public int getSequence() {
        return sequence;
    }

    public AgentStepType type() {
        return type;
    }

    public AgentStepType getType() {
        return type;
    }

    public String name() {
        return name;
    }

    public String getName() {
        return name;
    }

    public String content() {
        return content;
    }

    public String getContent() {
        return content;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AgentStep)) {
            return false;
        }
        AgentStep that = (AgentStep) other;
        return sequence == that.sequence && java.util.Objects.equals(type, that.type) && java.util.Objects.equals(name, that.name) && java.util.Objects.equals(content, that.content) && java.util.Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(sequence, type, name, content, createdAt);
    }

    @Override
    public String toString() {
        return "AgentStep[" + "sequence=" + sequence + ", " + "type=" + type + ", " + "name=" + name + ", " + "content=" + content + ", " + "createdAt=" + createdAt + ']';
    }


}
