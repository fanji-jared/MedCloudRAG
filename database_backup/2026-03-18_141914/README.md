# MedCloudRAG 数据库备份文档

## 备份信息

| 项目 | 值 |
|------|-----|
| 备份时间 | 2026-03-18 14:19:14 |
| 备份目录 | `database_backup/2026-03-18_141914/` |
| 数据库名 | medcloud_file |
| MySQL版本 | 8.0.39 |
| 备份工具 | mysqldump 8.0.44 |

## 备份文件清单

| 文件名 | 大小 | 说明 |
|--------|------|------|
| `medcloud_file_schema.sql` | 43 KB | 仅数据库结构（DDL），不含数据 |
| `medcloud_file_full_backup.sql` | 132 KB | 完整备份（结构 + 数据） |

## 数据库连接信息

| 配置项 | 值 |
|--------|-----|
| 主机 | localhost:5455 (Docker映射) |
| 用户名 | root |
| 密码 | infini_rag_flow |
| 字符集 | utf8mb4 |
| 存储引擎 | InnoDB |

## 数据库表清单（共38个表）

### 核心业务表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| user | 用户表 | 3 |
| userfile | 用户文件表 | 10 |
| file | 物理文件表 | 8 |
| storage | 存储信息表 | 3 |
| storage_quota | 存储配额表 | 0 |

### 知识库相关表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| knowledge_base | 知识库表 | 2 |
| kb_file_association | 知识库文件关联表 | 5 |
| kb_permission | 知识库权限表 | 1 |
| file_sync_record | 文件同步记录表 | 0 |

### 聊天相关表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| chat_session | 聊天会话表 | 0 |
| chat_history | 聊天记录表 | 0 |

### 文件元数据表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| file_metadata | 文件元数据表（医疗信息） | 4 |
| file_summary | 文件摘要表（AI生成） | 0 |

### 系统配置表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| system_config | 系统配置表 | 17 |
| model_config | 模型配置表 | 0 |
| operation_log | 操作日志表 | 0 |
| sysparam | 系统参数表 | 3 |

### 文件分类表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| filetype | 文件类型表 | 6 |
| fileclassification | 文件分类表 | 71 |
| fileextend | 文件扩展名表 | 68 |

### 分享相关表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| share | 分享表 | 4 |
| sharefile | 分享文件表 | 4 |
| commonfile | 公共文件表 | 0 |
| filepermission | 文件权限表 | 0 |

### 其他表

| 表名 | 说明 | 记录数 |
|------|------|--------|
| role | 角色表 | 2 |
| user_role | 用户角色关联表 | 2 |
| permission | 权限表 | 0 |
| role_permission | 角色权限关联表 | 0 |
| recoveryfile | 回收站文件表 | 0 |
| uploadtask | 上传任务表 | 29 |
| uploadtaskdetail | 上传任务详情表 | 0 |
| image | 图片信息表 | 9 |
| music | 音乐信息表 | 2 |
| notice | 公告表 | 0 |
| picturefile | 图片文件表 | 0 |
| userlogininfo | 用户登录信息表 | 15 |
| operationlog | 操作日志表（旧） | 462 |
| hibernate_sequence | Hibernate序列表 | 1 |

## 恢复方法

### 方式一：命令行恢复

```powershell
# 恢复完整备份（结构+数据）
mysql -h localhost -P 5455 -u root -pinfini_rag_flow medcloud_file < medcloud_file_full_backup.sql

# 仅恢复结构
mysql -h localhost -P 5455 -u root -pinfini_rag_flow medcloud_file < medcloud_file_schema.sql
```

### 方式二：MySQL客户端恢复

```sql
-- 登录MySQL
mysql -h localhost -P 5455 -u root -pinfini_rag_flow

-- 选择数据库
USE medcloud_file;

-- 执行备份文件
SOURCE /path/to/medcloud_file_full_backup.sql;
```

### 方式三：Docker容器内恢复

```bash
# 将备份文件复制到容器
docker cp medcloud_file_full_backup.sql ragflow-mysql:/tmp/

# 进入容器执行恢复
docker exec -it ragflow-mysql bash
mysql -u root -pinfini_rag_flow medcloud_file < /tmp/medcloud_file_full_backup.sql
```

## 重要数据摘要

### 用户数据

| userId | username | role | realName |
|--------|----------|------|----------|
| 1 | admin | admin | 系统管理员 |
| 2 | doctor1 | doctor | 张医生1 |
| 3 | patient1 | patient | 李患者 |

### 知识库数据

| kb_id | name | owner_id | visibility |
|-------|------|----------|------------|
| 068b1c447f664668bde0c841542be8f4 | 公开知识库 | 1 | public |
| 6e4f6aec70f64353b36b948d6968d5d5 | 77697 | 1 | private |

### 系统配置

| config_group | config_key | config_value |
|--------------|------------|--------------|
| system | name | 智能医疗网盘系统 |
| system | version | 1.0.0 |
| ragflow | url | http://localhost:9380 |
| feature | knowledge_base | true |
| feature | smart_qa | true |

## 备份命令参考

### 创建新备份

```powershell
# 仅结构备份
mysqldump -h localhost -P 5455 -u root -pinfini_rag_flow --no-data medcloud_file -r schema.sql

# 完整备份（结构+数据）
mysqldump -h localhost -P 5455 -u root -pinfini_rag_flow medcloud_file -r full_backup.sql

# 仅数据备份（不含结构）
mysqldump -h localhost -P 5455 -u root -pinfini_rag_flow --no-create-info medcloud_file -r data_only.sql
```

## 注意事项

1. **字符编码**：备份文件使用 utf8mb4 编码，恢复时请确保数据库字符集一致
2. **外键约束**：备份文件已禁用外键检查，恢复时会自动处理
3. **敏感数据**：备份文件包含用户密码哈希，请妥善保管
4. **存储位置**：建议将备份文件复制到安全位置或云存储
5. **定期备份**：建议设置定时任务，每日自动备份
