-- =====================================================
-- 添加Chat Assistant ID字段到knowledge_base表
-- 用于存储RAGFlow Chat Assistant ID
-- =====================================================

-- 添加 ragflow_chat_id 字段
ALTER TABLE `knowledge_base` 
ADD COLUMN `ragflow_chat_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow Chat Assistant ID' AFTER `ragflow_dataset_id`;

-- 添加索引
CREATE INDEX `idx_ragflow_chat_id` ON `knowledge_base` (`ragflow_chat_id`);
