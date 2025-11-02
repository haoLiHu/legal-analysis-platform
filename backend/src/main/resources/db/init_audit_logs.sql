-- 系统操作日志表 (PostgreSQL)
CREATE TABLE IF NOT EXISTS system_log (
    id SERIAL PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    action_type VARCHAR(50),
    object_type VARCHAR(100),
    object_id BIGINT,
    detail TEXT,
    http_method VARCHAR(20),
    request_path VARCHAR(500),
    result VARCHAR(20),
    error_message TEXT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    duration_ms BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_system_log_user_id ON system_log(user_id);
CREATE INDEX IF NOT EXISTS idx_system_log_action_type ON system_log(action_type);
CREATE INDEX IF NOT EXISTS idx_system_log_result ON system_log(result);
CREATE INDEX IF NOT EXISTS idx_system_log_create_time ON system_log(create_time);

-- 用户登录日志表 (PostgreSQL)
CREATE TABLE IF NOT EXISTS login_log (
    id SERIAL PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    login_status VARCHAR(20),
    fail_reason VARCHAR(200),
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    device VARCHAR(100),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    logout_time TIMESTAMP,
    session_duration_seconds BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_login_log_user_id ON login_log(user_id);
CREATE INDEX IF NOT EXISTS idx_login_log_status ON login_log(login_status);
CREATE INDEX IF NOT EXISTS idx_login_log_time ON login_log(login_time);

-- 为现有的 users 表添加索引(如果不存在)
CREATE INDEX IF NOT EXISTS idx_username ON users(username);
