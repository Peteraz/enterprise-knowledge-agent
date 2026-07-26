create table if not exists agent_conversation (
    id bigint not null primary key,
    user_id bigint not null,
    title varchar(128) not null,
    status tinyint not null default 1 comment '1 active, 2 archived',
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    key idx_agent_conversation_user_time (user_id, updated_time),
    key idx_agent_conversation_status_time (status, updated_time)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists agent_message (
    id bigint not null primary key,
    conversation_id bigint not null,
    role varchar(32) not null,
    content text not null,
    token_count int not null default 0,
    created_time datetime not null default current_timestamp,
    key idx_agent_message_conversation_time (conversation_id, created_time),
    key idx_agent_message_conversation_id (conversation_id, id),
    key idx_agent_message_role_time (role, created_time)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;
