-- MedCloud 测试数据脚本
-- 包含不同角色的测试账号和相关数据
-- 登录方式: 使用手机号(telephone)登录

-- ========================================
-- 测试账号信息汇总
-- ========================================
-- +----------+-------------+----------+----------+-------------------+
-- | 用户名   | 手机号      | 密码     | 角色     | 说明              |
-- +----------+-------------+----------+----------+-------------------+
-- | admin    | admin       | admin    | admin    | 系统管理员(初始)  |
-- | doctor1  | 13800000001 | 123456   | doctor   | 医生              |
-- | patient1 | 13800000002 | 123456   | patient  | 患者              |
-- +----------+-------------+----------+----------+-------------------+
-- 注意: admin用户是系统初始化创建的，密码为admin
--       doctor1和patient1是测试账号，密码为123456

-- ========================================
-- 1. 清理旧测试数据
-- ========================================
DELETE FROM kb_file_association WHERE kb_id IN ('kb001', 'kb002', 'kb003');
DELETE FROM knowledge_base WHERE kb_id IN ('kb001', 'kb002', 'kb003');
DELETE FROM file_metadata WHERE metadata_id IN (1, 2, 3);

-- ========================================
-- 2. 更新/创建测试用户数据
-- 密码加密方式: HashUtils.hashHex(password, salt)
-- ========================================

-- 管理员账号 (userId=1) - 系统初始化创建，密码为admin
-- 用户名: admin, 手机号: admin, 密码: admin, salt: admin
-- HashUtils.hashHex("MD5", "admin", "admin", 1024) = df655ad8d3229f3269fad2a8bab59b6c
UPDATE user SET 
    password = 'df655ad8d3229f3269fad2a8bab59b6c',
    salt = 'admin',
    role = 'admin',
    realName = '系统管理员'
WHERE userId = '1';

-- 医生账号 (userId=2)
-- 用户名: doctor1, 手机号: 13800000001, 密码: 123456
INSERT INTO user (userId, username, password, salt, role, realName, telephone, email, department, hospital, available, status, registerTime) VALUES
('2', 'doctor1', '8bdd2c3fb23c392cecce844e1b102d94', '2931812035370799', 'doctor', '张医生', '13800000001', 'doctor1@medcloud.com', '内科', '测试医院', 1, 'active', NOW())
ON DUPLICATE KEY UPDATE 
    password = VALUES(password),
    salt = VALUES(salt),
    role = VALUES(role),
    realName = VALUES(realName),
    telephone = VALUES(telephone);

-- 患者账号 (userId=3)
-- 用户名: patient1, 手机号: 13800000002, 密码: 123456
INSERT INTO user (userId, username, password, salt, role, realName, telephone, email, available, status, registerTime) VALUES
('3', 'patient1', '8bdd2c3fb23c392cecce844e1b102d94', '2931812035370799', 'patient', '李患者', '13800000002', 'patient1@medcloud.com', 1, 'active', NOW())
ON DUPLICATE KEY UPDATE 
    password = VALUES(password),
    salt = VALUES(salt),
    role = VALUES(role),
    realName = VALUES(realName),
    telephone = VALUES(telephone);

-- ========================================
-- 3. 知识库测试数据
-- ========================================

INSERT INTO knowledge_base (kb_id, name, description, owner_id, visibility, status, file_count, document_count, create_time, update_time) VALUES
('kb001', '内科病历知识库', '收集内科相关病历文档，包含高血压、糖尿病等常见病例', '1', 'public', 'ready', 2, 2, NOW(), NOW()),
('kb002', '外科病历知识库', '收集外科相关病历文档，包含骨折、手术记录等', '1', 'public', 'ready', 1, 1, NOW(), NOW()),
('kb003', '儿科病历知识库', '收集儿科相关病历文档，包含儿童常见病', '2', 'private', 'ready', 0, 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- ========================================
-- 4. 文件元数据测试数据
-- ========================================

INSERT INTO file_metadata (metadata_id, user_file_id, patient_id, patient_name, doctor_id, doctor_name, diagnosis, visit_date, department, visit_type, note, file_summary, suggested_name, file_category, create_time, update_time) VALUES
(1, '2030920774449635328', 'P001', '张三', 'D001', '李医生', '高血压', '2026-03-01', '内科', '门诊', '定期复查', '患者高血压复查，血压控制良好，建议继续用药', '高血压复查记录_张三_20260301.pdf', '病历', NOW(), NOW()),
(2, '2030920774449635329', 'P002', '李四', 'D002', '王医生', '糖尿病', '2026-03-02', '内分泌科', '门诊', '血糖监测', '糖尿病患者血糖监测记录，血糖控制稳定', '糖尿病监测记录_李四_20260302.pdf', '病历', NOW(), NOW()),
(3, '2030920774449635330', 'P003', '王五', 'D003', '赵医生', '骨折', '2026-03-03', '骨科', '急诊', 'X光检查', '右腿骨折，需要手术治疗', '骨折诊断报告_王五_20260303.pdf', '检查报告', NOW(), NOW())
ON DUPLICATE KEY UPDATE patient_name = VALUES(patient_name);

-- ========================================
-- 5. 知识库文件关联测试数据
-- ========================================

INSERT INTO kb_file_association (id, kb_id, user_file_id, status, ragflow_doc_id, create_time) VALUES
(1, 'kb001', '2030920774449635328', 'synced', 'doc001', NOW()),
(2, 'kb001', '2030920774449635329', 'pending', NULL, NOW()),
(3, 'kb002', '2030920774449635330', 'synced', 'doc002', NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status);

SELECT '测试数据创建成功！' as result;
