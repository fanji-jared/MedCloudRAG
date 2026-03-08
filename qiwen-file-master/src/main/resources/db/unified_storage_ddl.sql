-- =====================================================
-- MedCloudRAG 统一存储方案数据库DDL脚本
-- =====================================================

-- 1. 创建知识库文件关联表
CREATE TABLE IF NOT EXISTS `kb_file_association` (
  `association_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `kb_id` varchar(32) NOT NULL COMMENT '知识库ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '用户文件ID',
  `ragflow_document_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow文档ID',
  `status` varchar(20) DEFAULT 'pending' COMMENT '状态(pending/syncing/synced/failed/removed)',
  `sync_time` varchar(25) DEFAULT NULL COMMENT '同步时间',
  `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`association_id`),
  UNIQUE KEY `uk_kb_file` (`kb_id`, `user_file_id`),
  KEY `idx_user_file_id` (`user_file_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库文件关联表';

-- 2. 修改file表fileUrl字段长度（如果需要）
-- ALTER TABLE `file` MODIFY COLUMN `file_url` varchar(500) DEFAULT NULL COMMENT '文件URL';

-- 3. 创建知识库表（可选，用于管理知识库信息）
CREATE TABLE IF NOT EXISTS `knowledge_base` (
  `kb_id` varchar(32) NOT NULL COMMENT '知识库ID',
  `kb_name` varchar(100) NOT NULL COMMENT '知识库名称',
  `user_id` varchar(20) NOT NULL COMMENT '创建用户ID',
  `description` varchar(500) DEFAULT NULL COMMENT '知识库描述',
  `status` int(1) DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`kb_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库表';
