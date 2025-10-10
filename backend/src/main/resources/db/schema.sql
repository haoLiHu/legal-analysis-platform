-- 文件解析结果表
CREATE TABLE IF NOT EXISTS file_parse_result (
    id BIGSERIAL PRIMARY KEY,
    file_id BIGINT NOT NULL,
    raw_text TEXT,
    parsed_text TEXT,
    status INTEGER DEFAULT 0,
    error_message TEXT,
    text_length INTEGER,
    parse_duration BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 添加表注释
COMMENT ON TABLE file_parse_result IS '文件解析结果表';

-- 添加列注释
COMMENT ON COLUMN file_parse_result.id IS '主键ID';
COMMENT ON COLUMN file_parse_result.file_id IS '文档ID';
COMMENT ON COLUMN file_parse_result.raw_text IS '原始文本内容';
COMMENT ON COLUMN file_parse_result.parsed_text IS '清洗后的文本内容';
COMMENT ON COLUMN file_parse_result.status IS '解析状态 0-待解析 1-解析中 2-解析成功 3-解析失败';
COMMENT ON COLUMN file_parse_result.error_message IS '错误信息';
COMMENT ON COLUMN file_parse_result.text_length IS '文本长度（字符数）';
COMMENT ON COLUMN file_parse_result.parse_duration IS '解析耗时（毫秒）';
COMMENT ON COLUMN file_parse_result.create_time IS '创建时间';
COMMENT ON COLUMN file_parse_result.update_time IS '更新时间';
COMMENT ON COLUMN file_parse_result.deleted IS '逻辑删除标记 0-未删除 1-已删除';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_file_parse_result_file_id ON file_parse_result(file_id);
CREATE INDEX IF NOT EXISTS idx_file_parse_result_status ON file_parse_result(status);

-- 添加外键约束（可选，如果 documents 表存在）
-- ALTER TABLE file_parse_result ADD CONSTRAINT fk_file_parse_result_file
-- FOREIGN KEY (file_id) REFERENCES documents(id) ON DELETE CASCADE;
