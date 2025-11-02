-- 启用 pgvector 扩展
-- 注意：需要在 PostgreSQL 中先安装 pgvector 扩展
-- 安装方法参考：https://github.com/pgvector/pgvector

-- 创建扩展（如果不存在）
CREATE EXTENSION IF NOT EXISTS vector;

-- 验证扩展已安装
SELECT * FROM pg_extension WHERE extname = 'vector';
