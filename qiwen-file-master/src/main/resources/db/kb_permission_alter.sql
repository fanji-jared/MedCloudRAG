-- =====================================================
-- 知识库授权表字段补充脚本
-- 添加过期时间、授权人、备注等字段
-- 注意：如果字段已存在会报错，可忽略
-- =====================================================

-- 添加 authorized_by 字段（授权人ID）
ALTER TABLE `kb_permission` ADD COLUMN `authorized_by` varchar(20) DEFAULT NULL COMMENT '授权人ID' AFTER `user_id`;

-- 添加 expire_time 字段（过期时间）
ALTER TABLE `kb_permission` ADD COLUMN `expire_time` datetime DEFAULT NULL COMMENT '过期时间，NULL表示永久有效' AFTER `permission`;

-- 添加 remark 字段（授权备注）
ALTER TABLE `kb_permission` ADD COLUMN `remark` varchar(255) DEFAULT NULL COMMENT '授权备注' AFTER `expire_time`;

-- 添加 update_time 字段（更新时间）
ALTER TABLE `kb_permission` ADD COLUMN `update_time` varchar(25) DEFAULT NULL COMMENT '更新时间' AFTER `create_time`;

-- 添加过期时间索引
ALTER TABLE `kb_permission` ADD INDEX `idx_expire_time` (`expire_time`);

-- 修改 permission 字段注释（扩展权限级别）
ALTER TABLE `kb_permission` MODIFY COLUMN `permission` varchar(20) DEFAULT 'read' COMMENT '权限级别(query_only/read/full/collaborate)';
