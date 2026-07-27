create table if not exists kb_space (
    id bigint not null primary key,
    space_name varchar(64) not null,
    description varchar(255) null,
    status tinyint not null default 1,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_kb_space_name (space_name),
    key idx_kb_space_status (status)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists kb_document (
    id bigint not null primary key,
    space_id bigint not null,
    title varchar(128) not null,
    file_name varchar(255) not null,
    file_type varchar(16) not null,
    file_size bigint not null,
    content_hash char(64) not null,
    chunk_count int not null default 0,
    tags varchar(255) null,
    status tinyint not null default 0 comment '0 processing, 1 indexed, 2 failed',
    error_message varchar(500) null,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    key idx_kb_document_space_status (space_id, status),
    key idx_kb_document_hash (content_hash)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists kb_space_member (
    id bigint not null primary key,
    space_id bigint not null,
    user_id bigint not null,
    role varchar(32) not null default 'VIEWER',
    status tinyint not null default 1,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_kb_space_member_user (space_id, user_id),
    key idx_kb_space_member_user_status (user_id, status),
    key idx_kb_space_member_space_status (space_id, status)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists kb_document_chunk (
    id bigint not null primary key,
    document_id bigint not null,
    space_id bigint not null,
    chunk_index int not null,
    content text not null,
    token_estimate int not null,
    status tinyint not null default 1,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_kb_chunk_document_index (document_id, chunk_index),
    key idx_kb_chunk_space (space_id),
    key idx_kb_chunk_document (document_id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

insert into kb_space (id, space_name, description)
values
    (1, '默认知识库', '系统默认知识空间，用于未选择部门或团队空间时的文档上传与检索。'),
    (2, '技术支持知识库', '技术支持排障与接口说明')
on duplicate key update
    space_name = values(space_name),
    description = values(description),
    status = 1;
