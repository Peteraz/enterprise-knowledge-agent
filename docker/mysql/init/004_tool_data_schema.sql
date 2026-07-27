create table if not exists tool_order (
    id bigint not null primary key,
    order_no varchar(64) not null,
    order_status varchar(32) not null,
    payment_channel varchar(64) not null,
    refund_status varchar(32) not null,
    error_code varchar(64) not null,
    refund_no varchar(64) not null,
    amount_fen bigint not null default 0,
    status tinyint not null default 1 comment '1 enabled, 0 disabled',
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    unique key uk_tool_order_no (order_no),
    key idx_tool_order_status (status),
    key idx_tool_order_error_code (error_code)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists tool_error_code (
    id bigint not null primary key,
    error_code varchar(64) not null,
    description varchar(500) not null,
    reason varchar(500) not null,
    suggestion varchar(500) not null,
    escalation_policy varchar(500) not null,
    status tinyint not null default 1 comment '1 enabled, 0 disabled',
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    unique key uk_tool_error_code (error_code),
    key idx_tool_error_code_status (status)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

insert into tool_order (
    id,
    order_no,
    order_status,
    payment_channel,
    refund_status,
    error_code,
    refund_no,
    amount_fen,
    status
) values
    (5001, '10086', 'PAID', 'ALIPAY', 'FAILED', 'BALANCE_NOT_ENOUGH', 'RF202607260001', 19900, 1),
    (5002, '10087', 'PAID', 'WECHAT_PAY', 'FAILED', 'RISK_REJECTED', 'RF202607260002', 9900, 1)
on duplicate key update
    order_status = values(order_status),
    payment_channel = values(payment_channel),
    refund_status = values(refund_status),
    error_code = values(error_code),
    refund_no = values(refund_no),
    amount_fen = values(amount_fen),
    status = values(status);

insert into tool_error_code (
    id,
    error_code,
    description,
    reason,
    suggestion,
    escalation_policy,
    status
) values
    (
        6001,
        'BALANCE_NOT_ENOUGH',
        'Merchant channel balance is insufficient and the channel rejected the refund.',
        'The payment channel account does not have enough balance for original-route refund.',
        'Ask finance to recharge the channel account, then retry the refund.',
        'Escalate to finance and developer support if the same order fails more than twice or amount exceeds 5000 CNY.',
        1
    ),
    (
        6002,
        'RISK_REJECTED',
        'The payment channel risk-control system rejected the refund.',
        'The refund request matched channel-side risk-control rules.',
        'Create a developer support ticket and check channel risk-control details; use manual refund if needed.',
        'Escalate to developer support for complaints or high-value orders.',
        1
    ),
    (
        6003,
        'ORDER_NOT_FOUND',
        'The order tool did not find an active matching order record.',
        'The order number may be wrong, not synchronized, or outside the connected business dataset.',
        'Verify the order number and source system, then retry after data synchronization.',
        'Escalate to operations or developer support if the source system confirms the order exists.',
        1
    )
on duplicate key update
    description = values(description),
    reason = values(reason),
    suggestion = values(suggestion),
    escalation_policy = values(escalation_policy),
    status = values(status);
