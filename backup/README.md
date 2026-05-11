# MedCloudRAG 备份与恢复指南

## 目录结构

```
backup/
├── mysql/                                    # MySQL 数据库备份
│   ├── rag_flow_full_latest.sql              # rag_flow 数据库（最新版）
│   ├── rag_flow_full_20260506_175036.sql     # rag_flow 数据库（带时间戳）
│   ├── medcloud_file_full_latest.sql         # medcloud_file 数据库（最新版）
│   └── medcloud_file_full_20260506_175036.sql # medcloud_file 数据库（带时间戳）
├── minio/                                    # MinIO 对象存储备份
│   ├── medcloud-files_latest.zip             # medcloud-files 桶数据（最新版）
│   └── medcloud-files_20260506_175140.zip    # medcloud-files 桶数据（带时间戳）
├── elasticsearch/                            # Elasticsearch 索引备份
│   ├── es_snapshot_latest.zip                # ES 快照（最新版）
│   └── es_snapshot_20260506_180017.zip       # ES 快照（带时间戳）
├── redis/                                    # Redis 缓存备份
│   ├── dump_latest.rdb                       # Redis RDB 快照（最新版）
│   └── dump_20260506_180113.rdb              # Redis RDB 快照（带时间戳）
├── configs/                                  # 关键配置文件备份
│   ├── service_conf.yaml                     # RAGFlow 核心服务配置
│   ├── service_conf.yaml.template            # 服务配置模板
│   ├── .env                                  # Docker 环境变量
│   ├── application.properties                # Spring Boot 应用配置
│   ├── llm_factories.json                    # LLM 厂商配置
│   ├── mapping.json                          # ES 索引映射
│   ├── os_mapping.json                       # OpenSearch 映射
│   ├── infinity_mapping.json                 # Infinity 映射
│   ├── private.pem                           # RSA 私钥
│   ├── public.pem                            # RSA 公钥
│   ├── entrypoint.sh                         # RAGFlow 容器入口脚本
│   ├── init.sql                              # MySQL 初始化 SQL
│   ├── onlyoffice-docker-compose.yml         # OnlyOffice Docker Compose
│   └── nginx/                                # Nginx 配置
│       ├── nginx.conf                        # Nginx 主配置
│       ├── proxy.conf                        # 代理通用配置
│       ├── ragflow.conf                      # HTTP 虚拟主机
│       └── ragflow.https.conf                # HTTPS 虚拟主机
├── scripts/                                  # 备份与恢复脚本
│   ├── backup_all.ps1                        # 一键备份所有数据
│   ├── backup_mysql.ps1                      # MySQL 备份
│   ├── backup_minio.ps1                      # MinIO 备份
│   ├── backup_elasticsearch.ps1              # Elasticsearch 备份
│   ├── backup_redis.ps1                      # Redis 备份
│   ├── deploy.ps1                            # 一键部署到新电脑
│   ├── init_mysql.ps1                        # MySQL 数据恢复
│   ├── init_minio.ps1                        # MinIO 数据恢复
│   └── init_elasticsearch.ps1                # Elasticsearch 数据恢复
└── README.md                                 # 本文档
```

---

## 数据概览

| 数据 | 说明 | 重要性 | 备份方式 |
|------|------|--------|----------|
| **MySQL - rag_flow** | RAGFlow 核心数据（用户/租户/知识库/文档/对话/LLM配置等27张表） | 必须 | mysqldump |
| **MySQL - medcloud_file** | 网盘服务数据（用户/文件/知识库/聊天/医疗元数据等30+张表） | 必须 | mysqldump |
| **MinIO - medcloud-files** | 所有上传文件的二进制数据 | 必须 | mc cp |
| **Elasticsearch** | RAG 文档 chunk + 向量嵌入（索引 `filesearch` + `ragflow_*`） | 必须 | ES Snapshot API |
| **Redis** | 会话缓存/任务队列/分布式锁（db=0 网盘, db=1 RAGFlow） | 建议 | BGSAVE + RDB |
| **配置文件** | 自定义的服务配置、密钥、映射模板 | 必须 | 文件复制 |

---

## 备份操作

### 前提条件

- Docker 服务正在运行
- 以下容器已启动且健康：`mysql`、`minio`、`redis`、`es01`
- 在 PowerShell 中执行脚本

### 一键备份（推荐）

```powershell
cd c:\Users\29675\Desktop\MedCloudRAG
powershell -ExecutionPolicy Bypass -File backup\scripts\backup_all.ps1
```

该脚本会依次执行：
1. MySQL 数据库备份（rag_flow + medcloud_file）
2. MinIO 数据备份（medcloud-files 桶）
3. Elasticsearch 快照备份（所有索引）
4. Redis 数据备份（RDB 快照）
5. 配置文件备份

### 单独备份

```powershell
# 仅备份 MySQL
powershell -ExecutionPolicy Bypass -File backup\scripts\backup_mysql.ps1

# 仅备份 MinIO
powershell -ExecutionPolicy Bypass -File backup\scripts\backup_minio.ps1

# 仅备份 Elasticsearch
powershell -ExecutionPolicy Bypass -File backup\scripts\backup_elasticsearch.ps1

# 仅备份 Redis
powershell -ExecutionPolicy Bypass -File backup\scripts\backup_redis.ps1
```

### 备份文件命名规则

- 带时间戳版本：`{名称}_{yyyyMMdd_HHmmss}.{扩展名}` — 每次备份生成，保留历史
- 最新版副本：`{名称}_latest.{扩展名}` — 每次备份自动更新，恢复脚本默认使用此文件

---

## 恢复操作

### 一键部署到新电脑（推荐）

```powershell
cd c:\Users\29675\Desktop\MedCloudRAG
powershell -ExecutionPolicy Bypass -File backup\scripts\deploy.ps1
```

该脚本会依次执行：
1. 检查 Docker 和 Docker Compose 是否安装
2. 启动 Docker 基础服务（MySQL、MinIO、Redis、Elasticsearch）
3. 等待所有基础服务健康检查通过
4. 恢复 MySQL 数据（rag_flow + medcloud_file）
5. 恢复 MinIO 数据（创建桶 + 导入文件）
6. 恢复 Elasticsearch 索引数据
7. 启动 RAGFlow 应用
8. 启动 OnlyOffice 服务
9. 验证所有服务状态

部署完成后，还需手动启动：
```powershell
# Spring Boot 后端
cd qiwen-file-master
mvn spring-boot:run

# Vue.js 前端
cd qiwen-file-web-master
npm run serve
```

### 单独恢复

```powershell
# 仅恢复 MySQL
powershell -ExecutionPolicy Bypass -File backup\scripts\init_mysql.ps1

# 仅恢复 MinIO
powershell -ExecutionPolicy Bypass -File backup\scripts\init_minio.ps1

# 仅恢复 Elasticsearch
powershell -ExecutionPolicy Bypass -File backup\scripts\init_elasticsearch.ps1
```

### 手动恢复 MySQL

```powershell
# 进入 MySQL 容器
docker exec -it docker-mysql-1 bash

# 导入数据库
mysql -uroot -pinfini_rag_flow --default-character-set=utf8mb4 < /path/to/rag_flow_full_latest.sql
mysql -uroot -pinfini_rag_flow --default-character-set=utf8mb4 < /path/to/medcloud_file_full_latest.sql
```

### 手动恢复 MinIO

```powershell
# 配置 mc 客户端
docker exec docker-minio-1 mc alias set local http://localhost:9000 rag_flow infini_rag_flow

# 创建桶
docker exec docker-minio-1 mc mb local/medcloud-files --ignore-existing

# 上传数据
docker exec docker-minio-1 mc cp --recursive /path/to/backup/data/ local/medcloud-files/
```

### 手动恢复 Elasticsearch

```powershell
# 1. 将快照文件复制到容器
docker cp es_snapshot_latest.zip docker-es01-1:/usr/share/elasticsearch/backup/

# 2. 注册快照仓库
curl -u elastic:infini_rag_flow -X PUT "http://localhost:1200/_snapshot/medcloud_backup" -H "Content-Type: application/json" -d '{"type":"fs","settings":{"location":"/usr/share/elasticsearch/backup","compress":true}}'

# 3. 查看可用快照
curl -u elastic:infini_rag_flow "http://localhost:1200/_snapshot/medcloud_backup/_all?pretty"

# 4. 恢复最新快照
curl -u elastic:infini_rag_flow -X POST "http://localhost:1200/_snapshot/medcloud_backup/<snapshot_name>/_restore?wait_for_completion=true" -H "Content-Type: application/json" -d '{"indices":"*","ignore_unavailable":true,"include_global_state":true}'
```

---

## 服务连接信息

| 服务 | 容器内地址 | 宿主机地址 | 用户名 | 密码 |
|------|-----------|-----------|--------|------|
| MySQL | `mysql:3306` | `localhost:5455` | root | infini_rag_flow |
| MinIO API | `minio:9000` | `localhost:9000` | rag_flow | infini_rag_flow |
| MinIO Console | - | `localhost:9001` | rag_flow | infini_rag_flow |
| Redis | `redis:6379` | `localhost:6379` | - | infini_rag_flow |
| Elasticsearch | `es01:9200` | `localhost:1200` | elastic | infini_rag_flow |
| RAGFlow API | - | `localhost:9380` | - | - |
| RAGFlow Web | - | `localhost:80` | - | - |
| OnlyOffice | - | `localhost:8088` | - | JWT: secret |

---

## 数据库说明

### rag_flow（RAGFlow 核心数据库）

| 关键表 | 说明 |
|--------|------|
| `user` | RAGFlow 用户 |
| `tenant` / `user_tenant` | 租户与用户关联 |
| `knowledgebase` | 知识库配置 |
| `document` | 文档元数据 |
| `file` / `file2document` | 文件与文档关联 |
| `tenant_llm` | **LLM API Key 配置** |
| `dialog` / `conversation` | 对话应用与会话 |
| `task` | 文档解析任务 |

### medcloud_file（网盘服务数据库）

| 关键表 | 说明 |
|--------|------|
| `user` / `user_role` / `role` | 用户与权限 |
| `userfile` / `medcloud_file` | 用户文件与物理文件 |
| `knowledge_base` | 知识库（含 ragflow_dataset_id, ragflow_chat_id） |
| `kb_file_association` | 知识库-文件关联（含 ragflow_document_id） |
| `chat_session` / `chat_history` | 聊天会话与历史 |
| `file_metadata` | **医疗文件元数据**（患者/医生/诊断等） |
| `model_config` | **模型配置（含 API Key）** |
| `storage_quota` | 存储配额 |

---

## 注意事项

1. **备份时机**：建议在业务低峰期执行备份，避免数据不一致
2. **编码问题**：MySQL 备份使用 `--default-character-set=utf8mb4`，确保中文不乱码
3. **API Key 安全**：`tenant_llm` 和 `model_config` 表包含 API Key，备份文件需妥善保管
4. **ES 数据量**：Elasticsearch 中的向量嵌入数据可能随知识库增长而变大，注意备份时间和存储空间
5. **MinIO 数据量**：MinIO 中的文件数据可能很大，注意压缩和传输时间
6. **服务启动顺序**：MySQL → MinIO → Redis → Elasticsearch → RAGFlow → OnlyOffice → Spring Boot → Vue
7. **Docker 网络**：OnlyOffice 需加入 `docker_ragflow` 外部网络才能与 RAGFlow 通信
8. **Redis 数据**：为临时性数据，迁移后可由应用自动重建，备份为可选项
9. **定期备份**：建议设置定时任务定期执行 `backup_all.ps1`
10. **备份清理**：带时间戳的备份文件会持续累积，建议定期清理旧版本
