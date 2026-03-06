# RAGFlow 项目 GitHub Copilot 使用指南

本文件为 RAGFlow 项目提供上下文、构建说明和编码标准。
结构遵循 GitHub Copilot 的 [自定义指南](https://docs.github.com/en/copilot/concepts/prompting/response-customization)。

## 1. 项目概览
RAGFlow 是一个基于深度文档理解的开源 RAG（检索增强生成）引擎。它是一个全栈应用，具有 Python 后端和 React/TypeScript 前端。

- **后端**：Python 3.10+ (Flask/Quart)
- **前端**：TypeScript、React、UmiJS
- **架构**：基于 Docker 的微服务架构
  - `api/`：后端 API 服务器
  - `rag/`：核心 RAG 逻辑（索引、检索）
  - `deepdoc/`：文档解析和 OCR
  - `web/`：前端应用

## 2. 目录结构
- `api/`：后端 API 服务器（Flask/Quart）
  - `apps/`：API 蓝图（知识库、聊天等）
  - `db/`：数据库模型和服务
- `rag/`：核心 RAG 逻辑
  - `llm/`：LLM、嵌入和重排模型抽象
- `deepdoc/`：文档解析和 OCR 模块
- `agent/`：智能代理推理组件
- `web/`：前端应用（React + UmiJS）
- `docker/`：Docker 部署配置
- `sdk/`：Python SDK
- `test/`：后端测试

## 3. 构建说明

### 后端（Python）
项目使用 **uv** 进行依赖管理。

1. **环境设置**：
   ```bash
   uv sync --python 3.12 --all-extras
   uv run download_deps.py
   ```

2. **运行服务器**：
   - **前置条件**：启动依赖服务（MySQL、ES/Infinity、Redis、MinIO）
     ```bash
     docker compose -f docker/docker-compose-base.yml up -d
     ```
   - **启动服务**：
     ```bash
     source .venv/bin/activate
     export PYTHONPATH=$(pwd)
     bash docker/launch_backend_service.sh
     ```

### 前端（TypeScript/React）
位于 `web/` 目录。

1. **安装依赖**：
   ```bash
   cd web
   npm install
   ```

2. **运行开发服务器**：
   ```bash
   npm run dev
   ```
   默认运行在 8000 端口。

### Docker 部署
使用 Docker 运行完整栈：
```bash
cd docker
docker compose -f docker-compose.yml up -d
```

## 4. 测试说明

### 后端测试
- **运行所有测试**：
  ```bash
  uv run pytest
  ```
- **运行特定测试**：
  ```bash
  uv run pytest test/test_api.py
  ```

### 前端测试
- **运行测试**：
  ```bash
  cd web
  npm run test
  ```

## 5. 编码标准与指南
- **Python 格式化**：使用 `ruff` 进行检查和格式化。
  ```bash
  ruff check
  ruff format
  ```
- **前端 Lint**：
  ```bash
  cd web
  npm run lint
  ```
- **预提交钩子**：确保已安装预提交钩子。
  ```bash
  pre-commit install
  pre-commit run --all-files
  ```
