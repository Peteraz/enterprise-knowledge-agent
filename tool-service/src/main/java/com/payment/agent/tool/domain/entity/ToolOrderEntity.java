package com.payment.agent.tool.domain.entity;

import lombok.Data;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @description 工具调用使用的订单查询数据。
 * @since 0.0.1
 */
@Data
public class ToolOrderEntity {

    /**
     * 订单工具数据主键。
     */
    private Long id;

    /**
     * 订单号。
     */
    private String orderNo;

    /**
     * 订单状态。
     */
    private String orderStatus;

    /**
     * 支付渠道。
     */
    private String paymentChannel;

    /**
     * 退款状态。
     */
    private String refundStatus;

    /**
     * 退款失败错误码。
     */
    private String errorCode;

    /**
     * 退款单号。
     */
    private String refundNo;

    /**
     * 订单金额，单位为分。
     */
    private Long amountFen;

    /**
     * 数据状态：1 启用，0 停用。
     */
    private Integer status;

}
