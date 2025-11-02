-- 分析任务表 (PostgreSQL)
CREATE TABLE IF NOT EXISTS analysis_task (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT,
    document_title VARCHAR(500),
    status INTEGER DEFAULT 0,
    analysis_type VARCHAR(100),
    prompt TEXT,
    result TEXT,
    error_message TEXT,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    duration_ms BIGINT,
    model_name VARCHAR(100),
    token_count INTEGER,
    created_by BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 添加表注释
COMMENT ON TABLE analysis_task IS '分析任务表，记录AI分析任务的状态和相关信息';

-- 添加列注释
COMMENT ON COLUMN analysis_task.id IS '主键ID';
COMMENT ON COLUMN analysis_task.document_id IS '文档ID';
COMMENT ON COLUMN analysis_task.document_title IS '文档标题';
COMMENT ON COLUMN analysis_task.status IS '任务状态 0-待处理 1-处理中 2-已完成 3-处理失败';
COMMENT ON COLUMN analysis_task.analysis_type IS '分析类型';
COMMENT ON COLUMN analysis_task.prompt IS '用户提供的分析提示词';
COMMENT ON COLUMN analysis_task.result IS 'AI分析结果（JSON格式）';
COMMENT ON COLUMN analysis_task.error_message IS '错误信息';
COMMENT ON COLUMN analysis_task.start_time IS '处理开始时间';
COMMENT ON COLUMN analysis_task.end_time IS '处理结束时间';
COMMENT ON COLUMN analysis_task.duration_ms IS '处理耗时（毫秒）';
COMMENT ON COLUMN analysis_task.model_name IS '使用的模型名称';
COMMENT ON COLUMN analysis_task.token_count IS 'token使用数';
COMMENT ON COLUMN analysis_task.created_by IS '创建人ID';
COMMENT ON COLUMN analysis_task.create_time IS '创建时间';
COMMENT ON COLUMN analysis_task.update_time IS '更新时间';
COMMENT ON COLUMN analysis_task.deleted IS '逻辑删除标记 0-未删除 1-已删除';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_analysis_task_document_id ON analysis_task(document_id);
CREATE INDEX IF NOT EXISTS idx_analysis_task_status ON analysis_task(status);
CREATE INDEX IF NOT EXISTS idx_analysis_task_analysis_type ON analysis_task(analysis_type);
CREATE INDEX IF NOT EXISTS idx_analysis_task_created_by ON analysis_task(created_by);
CREATE INDEX IF NOT EXISTS idx_analysis_task_create_time ON analysis_task(create_time);
