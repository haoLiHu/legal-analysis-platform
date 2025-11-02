-- 系统操作日志表
CREATE TABLE IF NOT EXISTS system_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    action_type VARCHAR(50) COMMENT '操作类型(CREATE,UPDATE,DELETE,QUERY,EXPORT等)',
    object_type VARCHAR(100) COMMENT '操作对象类型(document,analysis_task,knowledge等)',
    object_id BIGINT COMMENT '操作对象ID',
    detail TEXT COMMENT '操作详情/描述',
    http_method VARCHAR(20) COMMENT '请求方法(GET,POST,PUT,DELETE等)',
    request_path VARCHAR(500) COMMENT '请求路径',
    result VARCHAR(20) COMMENT '操作结果(SUCCESS,FAIL)',
    error_message TEXT COMMENT '错误信息',
    ip_address VARCHAR(50) COMMENT '客户端IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理信息',
    duration_ms BIGINT COMMENT '操作耗时(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_action_type (action_type),
    INDEX idx_result (result),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- 用户登录日志表
CREATE TABLE IF NOT EXISTS login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    login_status VARCHAR(20) COMMENT '登录状态(SUCCESS,FAILED)',
    fail_reason VARCHAR(200) COMMENT '失败原因',
    ip_address VARCHAR(50) COMMENT '登录IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理信息',
    device VARCHAR(100) COMMENT '设备信息',
    login_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    logout_time DATETIME COMMENT '登出时间',
    session_duration_seconds BIGINT COMMENT '会话持续时间(秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_login_status (login_status),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户登录日志表';

-- 为现有的 user_account 表添加索引(如果不存在)
ALTER TABLE user_account ADD INDEX IF NOT EXISTS idx_username (username);
ALTER TABLE user_account ADD INDEX IF NOT EXISTS idx_role (role);
