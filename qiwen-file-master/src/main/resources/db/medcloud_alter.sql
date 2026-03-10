-- =====================================================
-- MedCloudRAG 数据库字段补充脚本
-- 兼容MySQL 5.7+ - 只添加缺失的字段
-- =====================================================

-- ==================== 用户表字段修改 ====================

-- 使用存储过程安全添加字段
DROP PROCEDURE IF EXISTS add_user_columns;
DELIMITER $$
CREATE PROCEDURE add_user_columns()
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
END$$
DELIMITER ;

CALL add_user_columns();
DROP PROCEDURE IF EXISTS add_user_columns;

-- ==================== 用户文件表字段修改 ====================

DROP PROCEDURE IF EXISTS add_userfile_columns;
DELIMITER $$
CREATE PROCEDURE add_userfile_columns()
BEGIN
    -- 添加 file_category 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'userfile' AND column_name = 'file_category') THEN
        ALTER TABLE `userfile` ADD COLUMN `file_category` varchar(50) DEFAULT NULL COMMENT '文件分类' AFTER `extendName`;
    END IF;
    
    -- 添加 is_starred 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'userfile' AND column_name = 'is_starred') THEN
        ALTER TABLE `userfile` ADD COLUMN `is_starred` tinyint(1) DEFAULT '0' COMMENT '是否收藏' AFTER `deleteBatchNum`;
    END IF;
    
    -- 添加 is_shared 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'userfile' AND column_name = 'is_shared') THEN
        ALTER TABLE `userfile` ADD COLUMN `is_shared` tinyint(1) DEFAULT '0' COMMENT '是否已分享' AFTER `is_starred`;
    END IF;
END$$
DELIMITER ;

CALL add_userfile_columns();
DROP PROCEDURE IF EXISTS add_userfile_columns;

-- ==================== 数据初始化 ====================

-- 更新现有用户数据
UPDATE `user` SET `role` = 'patient', `status` = 'active' WHERE `role` IS NULL;

-- 系统配置初始化（使用INSERT IGNORE避免重复）
INSERT IGNORE INTO `system_config` (`config_group`, `config_key`, `config_value`, `config_desc`, `create_time`) VALUES
('system', 'name', '智能医疗网盘系统', '系统名称', NOW()),
('system', 'version', '1.0.0', '系统版本', NOW()),
('system', 'max_file_size', '104857600', '最大文件大小(字节)', NOW()),
('system', 'default_quota', '10737418240', '默认存储配额(字节)', NOW()),
('system', 'token_expiration', '86400', 'Token过期时间(秒)', NOW()),
('ragflow', 'url', 'http://localhost:9380', 'RAGFlow服务地址', NOW()),
('ragflow', 'api_key', '', 'RAGFlow API密钥', NOW()),
('ragflow', 'embedding_model', 'text-embedding-ada-002', '嵌入模型', NOW()),
('ragflow', 'llm_model', 'gpt-4', '大语言模型', NOW()),
('ragflow', 'top_k', '5', 'Top-K参数', NOW()),
('ragflow', 'chunk_size', '512', '分块大小', NOW()),
('ragflow', 'chunk_overlap', '50', '分块重叠', NOW()),
('feature', 'knowledge_base', 'true', '知识库功能开关', NOW()),
('feature', 'smart_qa', 'true', '智能问答功能开关', NOW()),
('feature', 'file_summary', 'true', '文件摘要功能开关', NOW()),
('feature', 'operation_log', 'true', '操作日志功能开关', NOW());

-- ==================== 文件元数据表字段修改 ====================

DROP PROCEDURE IF EXISTS add_file_metadata_columns;
DELIMITER $$
CREATE PROCEDURE add_file_metadata_columns()
BEGIN
    -- 添加 file_summary 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'file_metadata' AND column_name = 'file_summary') THEN
        ALTER TABLE `file_metadata` ADD COLUMN `file_summary` text COMMENT '文件摘要(AI生成)' AFTER `note`;
    END IF;
    
    -- 添加 suggested_name 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'file_metadata' AND column_name = 'suggested_name') THEN
        ALTER TABLE `file_metadata` ADD COLUMN `suggested_name` varchar(255) DEFAULT NULL COMMENT '建议文件名(AI生成)' AFTER `file_summary`;
    END IF;
    
    -- 添加 file_category 字段
    IF NOT EXISTS (SELECT * FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'file_metadata' AND column_name = 'file_category') THEN
        ALTER TABLE `file_metadata` ADD COLUMN `file_category` varchar(50) DEFAULT NULL COMMENT '文件分类' AFTER `suggested_name`;
    END IF;
END$$
DELIMITER ;

CALL add_file_metadata_columns();
DROP PROCEDURE IF EXISTS add_file_metadata_columns;
