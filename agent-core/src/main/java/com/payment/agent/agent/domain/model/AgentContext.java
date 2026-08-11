package com.payment.agent.agent.domain.model;

import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import java.util.List;

/**
 * 智能体上下文数据模型。
 */
public final class AgentContext {
    private final String orderNo;
    private final OrderToolResult order;
    private final ErrorCodeToolResult errorCode;
    private final List<KnowledgeToolResult.KnowledgeHit> sopReferences;

    @com.fasterxml.jackson.annotation.JsonCreator
    public AgentContext(
            @com.fasterxml.jackson.annotation.JsonProperty("orderNo") String orderNo,
            @com.fasterxml.jackson.annotation.JsonProperty("order") OrderToolResult order,
            @com.fasterxml.jackson.annotation.JsonProperty("errorCode") ErrorCodeToolResult errorCode,
            @com.fasterxml.jackson.annotation.JsonProperty("sopReferences") List<KnowledgeToolResult.KnowledgeHit> sopReferences
    ) {
        this.orderNo = orderNo;
        this.order = order;
        this.errorCode = errorCode;
        this.sopReferences = sopReferences;
    }

    public String orderNo() {
        return orderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public OrderToolResult order() {
        return order;
    }

    public OrderToolResult getOrder() {
        return order;
    }

    public ErrorCodeToolResult errorCode() {
        return errorCode;
    }

    public ErrorCodeToolResult getErrorCode() {
        return errorCode;
    }

    public List<KnowledgeToolResult.KnowledgeHit> sopReferences() {
        return sopReferences;
    }

    public List<KnowledgeToolResult.KnowledgeHit> getSopReferences() {
        return sopReferences;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AgentContext)) {
            return false;
        }
        AgentContext that = (AgentContext) other;
        return java.util.Objects.equals(orderNo, that.orderNo) && java.util.Objects.equals(order, that.order) && java.util.Objects.equals(errorCode, that.errorCode) && java.util.Objects.equals(sopReferences, that.sopReferences);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(orderNo, order, errorCode, sopReferences);
    }

    @Override
    public String toString() {
        return "AgentContext[" + "orderNo=" + orderNo + ", " + "order=" + order + ", " + "errorCode=" + errorCode + ", " + "sopReferences=" + sopReferences + ']';
    }


}
