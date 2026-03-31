#
#  Copyright 2024 The InfiniFlow Authors. All Rights Reserved.
#
#  Licensed under the Apache License, Version 2.0 (the "License");
#  you may not use this file except in compliance with the License.
#  You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
#  Unless required by applicable law or agreed to in writing, software
#  distributed under the License is distributed on an "AS IS" BASIS,
#  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
#  See the License for the specific language governing permissions and
#  limitations under the License.
#
import asyncio
import logging
import re
from datetime import datetime
from pathlib import Path

from quart import request

from api.db.services.llm_service import LLMBundle
from api.db.services.user_service import TenantService
from api.utils.api_utils import get_error_data_result, get_result, token_required, get_request_json
from common.constants import RetCode, LLMType
from common import settings


SUMMARY_PROMPT = """请对以下文档内容进行摘要，要求：
1. 摘要长度不超过{max_length}字
2. 概括文档的主要内容、关键信息
3. 如果是医疗文档，请包含患者信息、诊断结果、治疗方案等关键信息
4. 如果无法解析文档内容，请返回"无法解析"

文档内容：
{content}

请生成摘要："""

NAMING_PROMPT = """你是一个医疗文件命名助手。请根据以下信息生成一个规范的文件名。

原始文件名：{original_name}
医疗元数据：
- 患者姓名：{patient_name}
- 患者ID：{patient_id}
- 科室：{department}
- 诊断信息：{diagnosis_info}
- 文件类别：{file_category}
- 就诊日期：{visit_date}
文件摘要：{summary}

命名规则：
1. 格式：患者姓名_患者ID_科室_文件类别_日期.后缀
2. 如果缺少某些信息，可以省略对应部分
3. 保持原文件后缀不变
4. 文件名应简洁明了，便于识别

请生成建议的文件名（只需返回文件名，无需其他说明）："""


def parse_minio_url(url):
    if not url or not url.startswith("minio://"):
        return None, None
    
    url = url.replace("minio://", "")
    parts = url.split("/", 1)
    if len(parts) != 2:
        return None, None
    
    return parts[0], parts[1]


async def fetch_file_content_from_minio(bucket, path):
    try:
        from minio import Minio
        from io import BytesIO
        
        minio_host = settings.MINIO.get('host', 'minio:9000')
        minio_user = settings.MINIO.get('user', 'rag_flow')
        minio_password = settings.MINIO.get('password', 'infini_rag_flow')
        default_bucket = settings.MINIO.get('bucket', None)
        prefix_path = settings.MINIO.get('prefix_path', None)
        
        client = Minio(
            endpoint=minio_host,
            access_key=minio_user,
            secret_key=minio_password,
            secure=False
        )
        
        actual_bucket = default_bucket if default_bucket else bucket
        
        if prefix_path and path.startswith(prefix_path + "/"):
            path = path[len(prefix_path) + 1:]
        
        if actual_bucket and path.startswith(actual_bucket + "/"):
            path = path[len(actual_bucket) + 1:]
        
        if prefix_path and not path.startswith(prefix_path + "/"):
            path = prefix_path + "/" + path
        
        logging.info(f"Direct MinIO access: bucket={actual_bucket}, path={path}, prefix_path={prefix_path}")
        
        response = client.get_object(actual_bucket, path)
        content = response.read()
        return content
    except Exception as e:
        logging.exception(f"Failed to fetch file from MinIO: {e}")
        return None


async def extract_text_from_file(content, file_type):
    if not content:
        return None
    
    try:
        if file_type.lower() in ['txt', 'md', 'text']:
            if isinstance(content, bytes):
                return content.decode('utf-8', errors='ignore')
            return content
        
        if file_type.lower() == 'pdf':
            from io import BytesIO
            try:
                import fitz
                doc = fitz.open(stream=BytesIO(content), filetype="pdf")
                text = ""
                for page in doc:
                    text += page.get_text()
                doc.close()
                return text if text.strip() else None
            except ImportError:
                logging.warning("PyMuPDF not installed, cannot extract PDF text")
                return None
        
        if file_type.lower() in ['docx', 'doc']:
            from io import BytesIO
            try:
                from docx import Document
                doc = Document(BytesIO(content))
                text = "\n".join([para.text for para in doc.paragraphs])
                return text if text.strip() else None
            except ImportError:
                logging.warning("python-docx not installed, cannot extract DOCX text")
                return None
        
        return None
    except Exception as e:
        logging.exception(f"Failed to extract text from file: {e}")
        return None


@manager.route("/summary", methods=["POST"])  # noqa: F821
@token_required
async def generate_summary(tenant_id):
    """
    Generate document summary using LLM.
    """
    try:
        req = await get_request_json()
        
        file_url = req.get('file_url')
        file_type = req.get('file_type', 'pdf')
        max_length = req.get('max_length', 500)
        doc_id = req.get('doc_id')
        
        if not file_url:
            return get_error_data_result(message="Missing required field: file_url", code=RetCode.ARGUMENT_ERROR)
        
        bucket, path = parse_minio_url(file_url)
        if not bucket or not path:
            return get_error_data_result(message="Invalid MinIO URL format", code=RetCode.ARGUMENT_ERROR)
        
        content = await fetch_file_content_from_minio(bucket, path)
        if not content:
            return get_result(data={
                "doc_id": doc_id,
                "summary": None,
                "message": "Failed to fetch file content from MinIO"
            })
        
        text_content = await extract_text_from_file(content, file_type)
        
        if not text_content or not text_content.strip():
            return get_result(data={
                "doc_id": doc_id,
                "summary": None,
                "message": "Could not extract text from file"
            })
        
        if len(text_content) > 10000:
            text_content = text_content[:10000] + "..."
        
        e, tenant = TenantService.get_by_id(tenant_id)
        if not e:
            return get_error_data_result(message="Tenant not found", code=RetCode.DATA_ERROR)
        
        llm = None
        llm_error = None
        
        if tenant.llm_id and tenant.llm_id.strip():
            try:
                llm = LLMBundle(tenant_id, LLMType.CHAT, tenant.llm_id)
            except Exception as e:
                llm_error = str(e)
                logging.warning(f"LLM initialization failed for tenant {tenant_id}: {e}")
        else:
            llm_error = "No chat model configured"
            logging.warning(f"No chat model configured for tenant {tenant_id}")
        
        if llm is None:
            fallback_summary = text_content[:max_length] if len(text_content) > max_length else text_content
            return get_result(data={
                "doc_id": doc_id,
                "summary": f"[自动摘要] {fallback_summary}",
                "generate_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                "message": f"LLM not available: {llm_error}"
            })
        
        prompt = SUMMARY_PROMPT.format(max_length=max_length, content=text_content)
        
        try:
            summary = await llm.async_chat("", [{"role": "user", "content": prompt}], {})
        except Exception as e:
            logging.exception(f"LLM chat error: {e}")
            fallback_summary = text_content[:max_length] if len(text_content) > max_length else text_content
            return get_result(data={
                "doc_id": doc_id,
                "summary": f"[自动摘要] {fallback_summary}",
                "generate_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                "message": f"LLM error: {str(e)}"
            })
        
        return get_result(data={
            "doc_id": doc_id,
            "summary": summary,
            "generate_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        })
        
    except Exception as e:
        logging.exception(f"Generate summary error: {e}")
        return get_error_data_result(message=str(e), code=RetCode.SERVER_ERROR)


@manager.route("/naming_suggest", methods=["POST"])  # noqa: F821
@token_required
async def generate_naming_suggestion(tenant_id):
    """
    Generate intelligent file naming suggestion using LLM.
    ---
    tags:
      - AI Assist
    security:
      - ApiKeyAuth: []
    parameters:
      - in: body
        name: body
        required: true
        schema:
          type: object
          properties:
            original_name:
              type: string
              description: Original file name (with extension)
            file_type:
              type: string
              description: File type
            metadata:
              type: object
              description: Medical metadata
            summary:
              type: string
              description: File summary (optional)
    responses:
      200:
        description: Naming suggestion generated successfully.
    """
    try:
        req = await get_request_json()
        
        original_name = req.get('original_name')
        if not original_name:
            return get_error_data_result(message="Missing required field: original_name", code=RetCode.ARGUMENT_ERROR)
        
        file_type = req.get('file_type', '')
        metadata = req.get('metadata', {})
        summary = req.get('summary', '')
        
        suffix = Path(original_name).suffix if '.' in original_name else ''
        
        e, tenant = TenantService.get_by_id(tenant_id)
        if not e:
            return get_error_data_result(message="Tenant not found", code=RetCode.DATA_ERROR)
        
        llm = LLMBundle(tenant_id, LLMType.CHAT, tenant.llm_id)
        
        prompt = NAMING_PROMPT.format(
            original_name=original_name,
            patient_name=metadata.get('patient_name', '未知'),
            patient_id=metadata.get('patient_id', '未知'),
            department=metadata.get('department', '未知'),
            diagnosis_info=metadata.get('diagnosis_info', '未知'),
            file_category=metadata.get('file_category', '未知'),
            visit_date=metadata.get('visit_date', '未知'),
            summary=summary if summary else '无摘要信息'
        )
        
        try:
            suggested_name = await llm.async_chat("", [{"role": "user", "content": prompt}], {})
        except Exception as e:
            logging.exception(f"LLM chat error: {e}")
            base_name = f"{metadata.get('patient_name', '未知')}_{metadata.get('file_category', '文档')}_{metadata.get('visit_date', datetime.now().strftime('%Y%m%d'))}"
            suggested_name = base_name + suffix
        
        suggested_name = suggested_name.strip()
        if suggested_name.startswith('"') and suggested_name.endswith('"'):
            suggested_name = suggested_name[1:-1]
        if suggested_name.startswith("'") and suggested_name.endswith("'"):
            suggested_name = suggested_name[1:-1]
        
        if suffix and not suggested_name.endswith(suffix):
            suggested_name = suggested_name.rsplit('.', 1)[0] + suffix if '.' in suggested_name else suggested_name + suffix
        
        invalid_chars = r'[<>:"/\\|?*]'
        suggested_name = re.sub(invalid_chars, '_', suggested_name)
        
        alternative_names = []
        if metadata.get('patient_name') and metadata.get('diagnosis_info'):
            alt1 = f"{metadata.get('patient_name')}_{metadata.get('diagnosis_info')}_{metadata.get('file_category', '文档')}_{metadata.get('visit_date', datetime.now().strftime('%Y%m%d'))}{suffix}"
            alternative_names.append(re.sub(invalid_chars, '_', alt1))
        
        if metadata.get('department') and metadata.get('patient_name'):
            alt2 = f"{metadata.get('department')}_{metadata.get('patient_name')}_{metadata.get('file_category', '文档')}_{metadata.get('visit_date', datetime.now().strftime('%Y%m%d'))}{suffix}"
            alternative_names.append(re.sub(invalid_chars, '_', alt2))
        
        return get_result(data={
            "suggested_name": suggested_name,
            "alternative_names": alternative_names[:2]
        })
        
    except Exception as e:
        logging.exception(f"Generate naming suggestion error: {e}")
        return get_error_data_result(message=str(e), code=RetCode.SERVER_ERROR)
