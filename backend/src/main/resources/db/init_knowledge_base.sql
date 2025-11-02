-- 知识库初始化脚本
-- 请按顺序执行以下SQL语句

-- 1. 启用 pgvector 扩展
CREATE EXTENSION IF NOT EXISTS vector;

-- 2. 创建法律语料库表
CREATE TABLE IF NOT EXISTS legal_corpus (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    source VARCHAR(200),
    category VARCHAR(100),
    tags VARCHAR(500),
    chunk_index INTEGER DEFAULT 0,
    parent_id BIGINT,
    embedding vector(1536),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 3. 添加表注释
COMMENT ON TABLE legal_corpus IS '法律语料库表，存储法律知识和文档分块';
COMMENT ON COLUMN legal_corpus.id IS '主键ID';
COMMENT ON COLUMN legal_corpus.title IS '标题';
COMMENT ON COLUMN legal_corpus.content IS '内容文本';
COMMENT ON COLUMN legal_corpus.source IS '来源（如：民法典、刑法等）';
COMMENT ON COLUMN legal_corpus.category IS '分类（如：合同法、侵权法等）';
COMMENT ON COLUMN legal_corpus.tags IS '标签（JSON数组格式）';
COMMENT ON COLUMN legal_corpus.chunk_index IS '分块索引（0表示原始文档，>0表示分块）';
COMMENT ON COLUMN legal_corpus.parent_id IS '父文档ID（分块时指向原始文档）';
COMMENT ON COLUMN legal_corpus.embedding IS '文本向量（使用pgvector）';
COMMENT ON COLUMN legal_corpus.create_time IS '创建时间';
COMMENT ON COLUMN legal_corpus.update_time IS '更新时间';
COMMENT ON COLUMN legal_corpus.deleted IS '逻辑删除标记 0-未删除 1-已删除';

-- 4. 创建索引
CREATE INDEX IF NOT EXISTS idx_legal_corpus_source ON legal_corpus(source);
CREATE INDEX IF NOT EXISTS idx_legal_corpus_category ON legal_corpus(category);
CREATE INDEX IF NOT EXISTS idx_legal_corpus_parent_id ON legal_corpus(parent_id);
CREATE INDEX IF NOT EXISTS idx_legal_corpus_deleted ON legal_corpus(deleted);

-- 5. 创建向量相似度搜索索引（HNSW算法，适合高维向量）
CREATE INDEX IF NOT EXISTS idx_legal_corpus_embedding ON legal_corpus
USING hnsw (embedding vector_cosine_ops);

-- 6. 验证表和扩展是否创建成功
SELECT 'pgvector扩展已启用' AS status WHERE EXISTS (
    SELECT 1 FROM pg_extension WHERE extname = 'vector'
);

SELECT 'legal_corpus表已创建' AS status WHERE EXISTS (
    SELECT 1 FROM information_schema.tables
    WHERE table_name = 'legal_corpus'
);
