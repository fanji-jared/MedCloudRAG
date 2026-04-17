-- =====================================================
-- 用户聊天配置表 + 知识库配置扩展
-- Task 6: 后端配置管理体系
-- =====================================================

-- 创建用户聊天配置表
CREATE TABLE IF NOT EXISTS `user_chat_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键(freedom_level/temperature/top_p等)',
  `config_value` text COMMENT '配置值(JSON或字符串)',
  `config_group` varchar(50) DEFAULT 'user_prefs' COMMENT '配置组',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_config` (`user_id`, `config_key`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户聊天配置表';

-- 为知识库表添加chat_config字段（如果不存在）
ALTER TABLE `knowledge_base` ADD COLUMN IF NOT EXISTS `chat_config` text DEFAULT NULL COMMENT '聊天参数配置(JSON格式)' AFTER `ragflow_chat_id`;

-- 为知识库表添加parser_config字段（如果不存在）
ALTER TABLE `knowledge_base` ADD COLUMN IF NOT EXISTS `parser_config` text DEFAULT NULL COMMENT '解析器配置(JSON格式，包含delimiter/auto_keywords/auto_questions/graphrag等)' AFTER `chat_config`;

-- 插入默认的RAG配置到system_config表（用于三级合并的基础配置）
INSERT IGNORE INTO `system_config` (`config_group`, `config_key`, `config_value`, `config_desc`, `create_time`, `update_time`) VALUES
('rag_defaults', 'temperature', '0.7', 'LLM温度参数，越高越随机', NOW(), NOW()),
('rag_defaults', 'top_p', '0.9', '核采样参数', NOW(), NOW()),
('rag_defaults', 'max_tokens', '4096', '最大生成长度', NOW(), NOW()),
('rag_defaults', 'top_k', '5', '检索返回的文档数量', NOW(), NOW()),
('rag_defaults', 'chunk_size', '512', '文本分块大小', NOW(), NOW()),
('rag_defaults', 'freedom_level', 'medium', '自由度级别(low/medium/high)', NOW(), NOW()),
('rag_defaults', 'adjustable_param_whitelist', '[\"temperature\",\"top_p\",\"max_tokens\",\"top_k\",\"freedom_level\"]', '允许用户调整的参数白名单(JSON数组)', NOW(), NOW());
