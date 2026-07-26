create table if not exists sys_user (
    id bigint not null primary key,
    username varchar(32) not null,
    password_hash varchar(100) not null,
    display_name varchar(64) not null,
    email varchar(128) null,
    status tinyint not null default 1 comment '1 enabled, 0 disabled',
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_sys_user_username (username),
    key idx_sys_user_status (status)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists sys_role (
    id bigint not null primary key,
    role_code varchar(32) not null,
    role_name varchar(64) not null,
    description varchar(255) null,
    status tinyint not null default 1,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_sys_role_code (role_code),
    key idx_sys_role_status (status)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists sys_permission (
    id bigint not null primary key,
    permission_code varchar(64) not null,
    permission_name varchar(64) not null,
    resource_type varchar(32) not null,
    resource_path varchar(128) null,
    status tinyint not null default 1,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_sys_permission_code (permission_code),
    key idx_sys_permission_status (status)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists sys_user_role (
    id bigint not null primary key,
    user_id bigint not null,
    role_id bigint not null,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_sys_user_role (user_id, role_id),
    key idx_sys_user_role_role_id (role_id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

create table if not exists sys_role_permission (
    id bigint not null primary key,
    role_id bigint not null,
    permission_id bigint not null,
    created_time datetime not null default current_timestamp,
    updated_time datetime not null default current_timestamp on update current_timestamp,
    created_by bigint null,
    updated_by bigint null,
    deleted tinyint not null default 0,
    unique key uk_sys_role_permission (role_id, permission_id),
    key idx_sys_role_permission_permission_id (permission_id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_0900_ai_ci;

insert into sys_role (id, role_code, role_name, description)
values
    (1001, 'ADMIN', 'Administrator', 'Manage knowledge base and system configuration'),
    (1002, 'OPERATOR', 'Customer Operator', 'Handle customer service and operation questions'),
    (1003, 'DEVELOPER', 'Developer Support', 'Investigate technical payment issues')
on duplicate key update role_name = values(role_name), description = values(description);

insert into sys_permission (id, permission_code, permission_name, resource_type, resource_path)
values
    (2001, 'knowledge:manage', 'Manage Knowledge Base', 'API', '/knowledge/**'),
    (2002, 'chat:use', 'Use AI Chat', 'API', '/chat/**'),
    (2003, 'order:read', 'Read Payment Orders', 'API', '/orders/**'),
    (2004, 'tool:execute', 'Execute Agent Tools', 'API', '/tools/**'),
    (2005, 'audit:read', 'Read Audit Logs', 'API', '/audit/**')
on duplicate key update permission_name = values(permission_name), resource_path = values(resource_path);

insert into sys_role_permission (id, role_id, permission_id)
values
    (3001, 1001, 2001),
    (3002, 1001, 2002),
    (3003, 1001, 2003),
    (3004, 1001, 2004),
    (3005, 1001, 2005),
    (3006, 1002, 2002),
    (3007, 1002, 2003),
    (3008, 1003, 2002),
    (3009, 1003, 2003),
    (3010, 1003, 2004),
    (3011, 1003, 2005)
on duplicate key update role_id = values(role_id), permission_id = values(permission_id);
