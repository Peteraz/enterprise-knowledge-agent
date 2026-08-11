package com.payment.agent.tool.domain.model;

/**
 * 订单工具结果数据模型。
 */
public final class OrderToolResult {
    private final String orderNo;
    private final String orderStatus;
    private final String paymentChannel;
    private final String refundStatus;
    private final String errorCode;
    private final String refundNo;
    private final Long amountFen;

    @com.fasterxml.jackson.annotation.JsonCreator
    public OrderToolResult(
            @com.fasterxml.jackson.annotation.JsonProperty("orderNo") String orderNo,
            @com.fasterxml.jackson.annotation.JsonProperty("orderStatus") String orderStatus,
            @com.fasterxml.jackson.annotation.JsonProperty("paymentChannel") String paymentChannel,
            @com.fasterxml.jackson.annotation.JsonProperty("refundStatus") String refundStatus,
            @com.fasterxml.jackson.annotation.JsonProperty("errorCode") String errorCode,
            @com.fasterxml.jackson.annotation.JsonProperty("refundNo") String refundNo,
            @com.fasterxml.jackson.annotation.JsonProperty("amountFen") Long amountFen
    ) {
        this.orderNo = orderNo;
        this.orderStatus = orderStatus;
        this.paymentChannel = paymentChannel;
        this.refundStatus = refundStatus;
        this.errorCode = errorCode;
        this.refundNo = refundNo;
        this.amountFen = amountFen;
    }

    public String orderNo() {
        return orderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public String orderStatus() {
        return orderStatus;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String paymentChannel() {
        return paymentChannel;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public String refundStatus() {
        return refundStatus;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public String errorCode() {
        return errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String refundNo() {
        return refundNo;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public Long amountFen() {
        return amountFen;
    }

    public Long getAmountFen() {
        return amountFen;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OrderToolResult)) {
            return false;
        }
        OrderToolResult that = (OrderToolResult) other;
        return java.util.Objects.equals(orderNo, that.orderNo) && java.util.Objects.equals(orderStatus, that.orderStatus) && java.util.Objects.equals(paymentChannel, that.paymentChannel) && java.util.Objects.equals(refundStatus, that.refundStatus) && java.util.Objects.equals(errorCode, that.errorCode) && java.util.Objects.equals(refundNo, that.refundNo) && java.util.Objects.equals(amountFen, that.amountFen);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(orderNo, orderStatus, paymentChannel, refundStatus, errorCode, refundNo, amountFen);
    }

    @Override
    public String toString() {
        return "OrderToolResult[" + "orderNo=" + orderNo + ", " + "orderStatus=" + orderStatus + ", " + "paymentChannel=" + paymentChannel + ", " + "refundStatus=" + refundStatus + ", " + "errorCode=" + errorCode + ", " + "refundNo=" + refundNo + ", " + "amountFen=" + amountFen + ']';
    }


    public String channel() {
        return paymentChannel;
    }

}
