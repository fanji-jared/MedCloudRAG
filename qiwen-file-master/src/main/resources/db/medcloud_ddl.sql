-- =====================================================
-- MedCloudRAG 完整数据库DDL脚本
-- 兼容MySQL 5.7+
-- =====================================================

-- ==================== 1. 表创建 ====================

-- 1.1 存储配额表
CREATE TABLE IF NOT EXISTS `storage_quota` (
  `quota_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配额ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `total_quota` bigint(20) NOT NULL DEFAULT '10737418240' COMMENT '总配额(字节)',
  `used_quota` bigint(20) NOT NULL DEFAULT '0' COMMENT '已用配额(字节)',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`quota_id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='存储配额表';

-- 1.2 文件元数据表
CREATE TABLE IF NOT EXISTS `file_metadata` (
  `metadata_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '元数据ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '用户文件ID',
  `patient_id` varchar(50) DEFAULT NULL COMMENT '患者ID',
  `patient_name` varchar(50) DEFAULT NULL COMMENT '患者姓名',
  `doctor_id` varchar(50) DEFAULT NULL COMMENT '医生ID',
  `doctor_name` varchar(50) DEFAULT NULL COMMENT '医生姓名',
  `diagnosis` varchar(500) DEFAULT NULL COMMENT '诊断结果',
  `visit_date` varchar(25) DEFAULT NULL COMMENT '就诊日期',
  `department` varchar(100) DEFAULT NULL COMMENT '科室',
  `visit_type` varchar(50) DEFAULT NULL COMMENT '就诊类型',
  `note` text COMMENT '备注',
  `file_summary` text COMMENT '文件摘要(AI生成)',
  `suggested_name` varchar(255) DEFAULT NULL COMMENT '建议文件名(AI生成)',
  `file_category` varchar(50) DEFAULT NULL COMMENT '文件分类',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`metadata_id`),
  UNIQUE KEY `uk_user_file_id` (`user_file_id`),
  KEY `idx_patient_id` (`patient_id`),
  KEY `idx_doctor_id` (`doctor_id`),
  KEY `idx_visit_date` (`visit_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件元数据表';

-- 1.3 文件摘要表
CREATE TABLE IF NOT EXISTS `file_summary` (
  `summary_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '摘要ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '用户文件ID',
  `summary` text COMMENT '文件摘要',
  `keywords` varchar(500) DEFAULT NULL COMMENT '关键词(JSON数组)',
  `model_used` varchar(100) DEFAULT NULL COMMENT '使用的模型',
  `generate_time` varchar(25) DEFAULT NULL COMMENT '生成时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`summary_id`),
  UNIQUE KEY `uk_user_file_id` (`user_file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件摘要表';

-- 1.4 知识库表
CREATE TABLE IF NOT EXISTS `knowledge_base` (
  `kb_id` varchar(32) NOT NULL COMMENT '知识库ID',
  `name` varchar(100) NOT NULL COMMENT '知识库名称',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `owner_id` varchar(20) NOT NULL COMMENT '所有者ID',
  `visibility` varchar(20) DEFAULT 'private' COMMENT '可见性(private/shared/public)',
  `status` varchar(20) DEFAULT 'ready' COMMENT '状态(ready/processing/failed)',
  `file_count` int(11) DEFAULT '0' COMMENT '文件数量',
  `document_count` int(11) DEFAULT '0' COMMENT '文档数量',
  `total_size` bigint(20) DEFAULT '0' COMMENT '总大小(字节)',
  `parse_mode` varchar(50) DEFAULT 'general' COMMENT '解析模式',
  `embedding_model` varchar(100) DEFAULT NULL COMMENT '嵌入模型',
  `llm_model` varchar(100) DEFAULT NULL COMMENT '大语言模型',
  `top_k` int(11) DEFAULT '5' COMMENT 'Top-K参数',
  `chunk_size` int(11) DEFAULT '512' COMMENT '分块大小',
  `prompt_template` text DEFAULT NULL COMMENT '提示词模板',
  `chat_config` text DEFAULT NULL COMMENT '对话配置JSON',
  `parser_config` varchar(2000) DEFAULT NULL COMMENT '解析配置JSON',
  `ragflow_dataset_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow数据集ID',
  `ragflow_chat_id` varchar(64) DEFAULT NULL COMMENT 'RAGFlow Chat Assistant ID',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`kb_id`),
  KEY `idx_owner_id` (`owner_id`),
  KEY `idx_status` (`status`),
  KEY `idx_visibility` (`visibility`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库表';

-- 1.5 知识库文件关联表
CREATE TABLE IF NOT EXISTS `kb_file_association` (
  `association_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `kb_id` varchar(32) NOT NULL COMMENT '知识库ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '用户文件ID',
  `status` varchar(20) DEFAULT 'pending' COMMENT '索引状态(pending/indexing/indexed/failed)',
  `indexed_time` varchar(25) DEFAULT NULL COMMENT '索引时间',
  `chunk_count` int(11) DEFAULT '0' COMMENT '分块数量',
  `ragflow_document_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow文档ID',
  `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  `enabled` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `progress` int(11) DEFAULT '0' COMMENT '同步进度',
  `sync_time` varchar(25) DEFAULT NULL COMMENT '同步时间',
  PRIMARY KEY (`association_id`),
  UNIQUE KEY `uk_kb_file` (`kb_id`, `user_file_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_user_file_id` (`user_file_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库文件关联表';

-- 1.6 知识库权限表
CREATE TABLE IF NOT EXISTS `kb_permission` (
  `permission_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `kb_id` varchar(32) NOT NULL COMMENT '知识库ID',
  `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  `permission` varchar(20) DEFAULT 'read' COMMENT '权限(read/write/admin)',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`permission_id`),
  UNIQUE KEY `uk_kb_user` (`kb_id`, `user_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库权限表';

-- 1.7 聊天会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
  `session_id` varchar(32) NOT NULL COMMENT '会话ID',
  `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  `kb_id` varchar(32) DEFAULT NULL COMMENT '知识库ID',
  `title` varchar(200) DEFAULT NULL COMMENT '会话标题',
  `message_count` int(11) DEFAULT '0' COMMENT '消息数量',
  `pinned` tinyint(1) DEFAULT '0' COMMENT '是否置顶',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  `ragflow_session_id` varchar(64) DEFAULT NULL COMMENT 'RAGFlow会话ID',
  PRIMARY KEY (`session_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';

-- 1.8 聊天记录表
CREATE TABLE IF NOT EXISTS `chat_history` (
  `chat_id` varchar(32) NOT NULL COMMENT '聊天ID',
  `session_id` varchar(32) NOT NULL COMMENT '会话ID',
  `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  `kb_id` varchar(32) DEFAULT NULL COMMENT '知识库ID',
  `question` text NOT NULL COMMENT '用户问题',
  `answer` text COMMENT 'AI回答',
  `sources` text COMMENT '引用来源(JSON)',
  `rating` int(1) DEFAULT NULL COMMENT '评分',
  `helpful` tinyint(1) DEFAULT NULL COMMENT '是否有帮助',
  `model_used` varchar(100) DEFAULT NULL COMMENT '使用的模型',
  `response_time` decimal(10,2) DEFAULT NULL COMMENT '响应时间',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`chat_id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天记录表';

-- 1.9 文件同步记录表
CREATE TABLE IF NOT EXISTS `file_sync_record` (
  `sync_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '同步ID',
  `user_file_id` varchar(20) NOT NULL COMMENT '用户文件ID',
  `file_id` varchar(20) NOT NULL COMMENT '物理文件ID',
  `kb_id` varchar(32) DEFAULT NULL COMMENT '知识库ID',
  `ragflow_file_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow文件ID',
  `ragflow_document_id` varchar(32) DEFAULT NULL COMMENT 'RAGFlow文档ID',
  `sync_status` tinyint(1) DEFAULT '0' COMMENT '同步状态(0-待同步,1-同步中,2-已同步,3-失败)',
  `sync_time` varchar(25) DEFAULT NULL COMMENT '同步时间',
  `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`sync_id`),
  UNIQUE KEY `uk_user_file_id` (`user_file_id`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_kb_id` (`kb_id`),
  KEY `idx_sync_status` (`sync_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件同步记录表';

-- 1.10 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
  `log_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `operation` varchar(200) NOT NULL COMMENT '操作描述',
  `operation_type` varchar(50) NOT NULL DEFAULT '' COMMENT '操作类型',
  `module` varchar(50) DEFAULT NULL COMMENT '所属模块',
  `target_id` varchar(50) DEFAULT NULL COMMENT '操作对象ID',
  `target_name` varchar(200) DEFAULT NULL COMMENT '操作对象名称',
  `details` text COMMENT '详细信息(JSON)',
  `status` varchar(20) DEFAULT 'success' COMMENT '操作状态',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '用户代理',
  `duration` int(11) DEFAULT NULL COMMENT '耗时',
  `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `request_uri` varchar(500) DEFAULT NULL COMMENT '请求URI',
  `request_method` varchar(10) DEFAULT NULL COMMENT '请求方法',
  PRIMARY KEY (`log_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_module` (`module`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 1.11 系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
  `config_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_group` varchar(50) NOT NULL COMMENT '配置分组',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `config_desc` varchar(500) DEFAULT NULL COMMENT '配置描述',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_group_key` (`config_group`, `config_key`),
  KEY `idx_config_group` (`config_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 1.12 模型配置表
CREATE TABLE IF NOT EXISTS `model_config` (
  `config_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `model_type` varchar(50) NOT NULL COMMENT '模型类型',
  `provider` varchar(50) NOT NULL COMMENT '提供商',
  `model_name` varchar(100) NOT NULL COMMENT '模型名称',
  `api_key` varchar(200) DEFAULT NULL COMMENT 'API密钥',
  `api_url` varchar(200) DEFAULT NULL COMMENT 'API地址',
  `config_json` text COMMENT '其他配置(JSON)',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认',
  `status` varchar(20) DEFAULT 'active' COMMENT '状态',
  `create_time` varchar(25) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`config_id`),
  KEY `idx_model_type` (`model_type`),
  KEY `idx_provider` (`provider`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型配置表';

-- ==================== 2. 表字段修改 ====================

-- 2.1 用户表添加新字段（使用存储过程安全添加）
DROP PROCEDURE IF EXISTS add_column_if_not_exists;
DELIMITER $$
CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    -- 添加 real_name 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'real_name') THEN
        ALTER TABLE `user` ADD COLUMN `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名' AFTER `password`;
    END IF;
    
    -- 添加 role 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'role') THEN
        ALTER TABLE `user` ADD COLUMN `role` varchar(20) DEFAULT 'patient' COMMENT '角色(admin/doctor/patient)' AFTER `email`;
    END IF;
    
    -- 添加 department 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'department') THEN
        ALTER TABLE `user` ADD COLUMN `department` varchar(100) DEFAULT NULL COMMENT '所属科室' AFTER `role`;
    END IF;
    
    -- 添加 hospital 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'hospital') THEN
        ALTER TABLE `user` ADD COLUMN `hospital` varchar(100) DEFAULT NULL COMMENT '所属医院' AFTER `department`;
    END IF;
    
    -- 添加 status 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'status') THEN
        ALTER TABLE `user` ADD COLUMN `status` varchar(20) DEFAULT 'active' COMMENT '状态(active/inactive)' AFTER `hospital`;
    END IF;
    
    -- 添加 last_login_ip 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'last_login_ip') THEN
        ALTER TABLE `user` ADD COLUMN `last_login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录IP' AFTER `lastLoginTime`;
    END IF;
    
    -- 添加索引
    IF NOT EXISTS (SELECT * FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'user' AND index_name = 'idx_role') THEN
        CREATE INDEX `idx_role` ON `user` (`role`);
    END IF;
    
    IF NOT EXISTS (SELECT * FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'user' AND index_name = 'idx_status') THEN
        CREATE INDEX `idx_status` ON `user` (`status`);
    END IF;
    
    -- user_file 表添加新字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_file' AND column_name = 'file_category') THEN
        ALTER TABLE `user_file` ADD COLUMN `file_category` varchar(50) DEFAULT NULL COMMENT '文件分类' AFTER `extendName`;
    END IF;
    
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_file' AND column_name = 'is_starred') THEN
        ALTER TABLE `user_file` ADD COLUMN `is_starred` tinyint(1) DEFAULT '0' COMMENT '是否收藏' AFTER `deleteBatchNum`;
    END IF;
    
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user_file' AND column_name = 'is_shared') THEN
        ALTER TABLE `user_file` ADD COLUMN `is_shared` tinyint(1) DEFAULT '0' COMMENT '是否已分享' AFTER `is_starred`;
    END IF;
END$$
DELIMITER ;

CALL add_column_if_not_exists();
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- ==================== 3. 数据初始化 ====================

-- 3.1 系统配置初始化
INSERT INTO `system_config` (`config_group`, `config_key`, `config_value`, `config_desc`, `create_time`) VALUES
('system', 'name', '智能医疗网盘系统', '系统名称', NOW()),
('system', 'version', '1.0.0', '系统版本', NOW()),
('system', 'max_file_size', '104857600', '最大文件大小(字节)', NOW()),
('system', 'default_quota', '10737418240', '默认存储配额(字节)', NOW()),
('system', 'token_expiration', '86400', 'Token过期时间(秒)', NOW()),
('ragflow', 'url', 'http://localhost:9380', 'RAGFlow服务地址', NOW()),
('ragflow', 'api_key', '', 'RAGFlow API密钥', NOW()),
('ragflow', 'default_embedding_model', '', '默认嵌入模型', NOW()),
('ragflow', 'default_llm_model', '', '默认LLM模型', NOW()),
('ragflow', 'default_top_k', '5', '默认Top-K参数', NOW()),
('ragflow', 'default_chunk_size', '512', '默认分块大小', NOW()),
('feature', 'knowledge_base', 'true', '知识库功能开关', NOW()),
('feature', 'smart_qa', 'true', '智能问答功能开关', NOW()),
('feature', 'file_summary', 'true', '文件摘要功能开关', NOW()),
('feature', 'operation_log', 'true', '操作日志功能开关', NOW()),
('ragflow', 'default_prompt_template', '你是一个智能医疗助手。请根据知识库内容回答问题。如果知识库中没有相关内容，请如实告知。\n以下是知识库内容：\n{knowledge}\n以上是知识库内容。', '默认提示词模板', NOW()),
('ragflow', 'default_llm_model', 'deepseek-v3.1:671b-cloud', '默认LLM模型', NOW()),
('ragflow', 'default_temperature', '0.1', '默认Temperature', NOW()),
('ragflow', 'default_top_p', '0.3', '默认Top-P', NOW()),
('ragflow', 'default_max_tokens', '512', '默认最大Token数', NOW())
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`), `update_time` = NOW();

-- 3.2 更新现有用户数据
UPDATE `user` SET `role` = 'patient', `status` = 'active' WHERE `role` IS NULL;
