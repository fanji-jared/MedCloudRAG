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


import os
import logging
from quart import request
from common.constants import RetCode, LLMType, StatusEnum
from api.db.services.llm_service import LLMService
from api.db.services.tenant_llm_service import TenantLLMService
from api.db.db_models import TenantLLM
from api.utils.api_utils import get_json_result, get_error_data_result, server_error_response, token_required, get_request_json


@manager.route("/model/list", methods=["GET"])  # noqa: F821
@token_required
def list_llm(tenant_id):
    """
    List all available LLM models.
    ---
    tags:
      - LLM
    security:
      - ApiKeyAuth: []
    parameters:
      - in: header
        name: Authorization
        type: string
        required: true
        description: Bearer token for authentication.
      - in: query
        name: model_type
        type: string
        required: false
        description: Filter by model type (embedding, chat, rerank, image2text, etc.)
    responses:
      200:
        description: Successful operation.
        schema:
          type: object
          properties:
            code:
              type: integer
              example: 0
            data:
              type: object
              description: Dictionary of LLM factories and their models.
    """
    self_deployed = ["FastEmbed", "Ollama", "Xinference", "LocalAI", "LM-Studio", "GPUStack"]
    weighted = []
    model_type = request.args.get("model_type")
    try:
        TenantLLMService.ensure_mineru_from_env(tenant_id)
        objs = TenantLLMService.query(tenant_id=tenant_id)
        facts = set([o.to_dict()["llm_factory"] for o in objs if o.api_key and o.status == StatusEnum.VALID.value])
        status = {(o.llm_name + "@" + o.llm_factory) for o in objs if o.status == StatusEnum.VALID.value}
        llms = LLMService.get_all()
        llms = [m.to_dict() for m in llms if m.status == StatusEnum.VALID.value and m.fid not in weighted and (m.fid == 'Builtin' or (m.llm_name + "@" + m.fid) in status)]
        for m in llms:
            m["available"] = m["fid"] in facts or m["llm_name"].lower() == "flag-embedding" or m["fid"] in self_deployed
            if "tei-" in os.getenv("COMPOSE_PROFILES", "") and m["model_type"] == LLMType.EMBEDDING and m["fid"] == "Builtin" and m["llm_name"] == os.getenv("TEI_MODEL", ""):
                m["available"] = True

        llm_set = set([m["llm_name"] + "@" + m["fid"] for m in llms])
        for o in objs:
            if o.llm_name + "@" + o.llm_factory in llm_set:
                continue
            llms.append({"llm_name": o.llm_name, "model_type": o.model_type, "fid": o.llm_factory, "available": True, "status": StatusEnum.VALID.value})

        res = {}
        for m in llms:
            if model_type and m["model_type"].find(model_type) < 0:
                continue
            if m["fid"] not in res:
                res[m["fid"]] = []
            res[m["fid"]].append(m)

        return get_json_result(data=res)
    except Exception as e:
        return server_error_response(e)


@manager.route("/model/factories", methods=["GET"])  # noqa: F821
@token_required
def list_factories(tenant_id):
    """
    List all available LLM factories (providers).
    ---
    tags:
      - LLM
    security:
      - ApiKeyAuth: []
    parameters:
      - in: header
        name: Authorization
        type: string
        required: true
        description: Bearer token for authentication.
    responses:
      200:
        description: Successful operation.
        schema:
          type: object
          properties:
            code:
              type: integer
              example: 0
            data:
              type: array
              description: List of LLM factory names.
    """
    try:
        objs = TenantLLMService.query(tenant_id=tenant_id)
        facts = set([o.to_dict()["llm_factory"] for o in objs if o.api_key and o.status == StatusEnum.VALID.value])
        
        llms = LLMService.get_all()
        factories = set()
        for m in llms:
            if m.status == StatusEnum.VALID.value:
                factories.add(m.fid)
        
        return get_json_result(data=list(factories))
    except Exception as e:
        return server_error_response(e)


@manager.route("/model/add", methods=["POST"])  # noqa: F821
@token_required
async def add_llm(tenant_id):
    """
    Register an LLM model for the tenant.
    This allows external systems (e.g., SpringBoot) to ensure a model
    is available in RAGFlow's tenant_llm table before creating chat assistants.
    ---
    tags:
      - LLM
    security:
      - ApiKeyAuth: []
    parameters:
      - in: body
        name: body
        required: true
        schema:
          type: object
          properties:
            llm_factory:
              type: string
              description: LLM factory/provider name (e.g., "Ollama", "OpenAI")
            llm_name:
              type: string
              description: Model name (e.g., "qwen3-vl:235b-cloud")
            model_type:
              type: string
              description: Model type (e.g., "chat", "embedding", "rerank")
              default: "chat"
            api_key:
              type: string
              description: API key for the model (optional for local providers)
            api_base:
              type: string
              description: API base URL (optional)
            max_tokens:
              type: integer
              description: Maximum tokens (optional)
    responses:
      200:
        description: Model registered successfully.
    """
    try:
        req = await get_request_json()

        llm_factory = req.get("llm_factory")
        llm_name = req.get("llm_name")
        model_type = req.get("model_type", "chat")
        api_key = req.get("api_key", "x")
        api_base = req.get("api_base", "")
        max_tokens = req.get("max_tokens", 8192)

        if not llm_factory or not llm_name:
            return get_error_data_result(
                message="`llm_factory` and `llm_name` are required",
                code=RetCode.ARGUMENT_ERROR
            )

        # Check if model already exists for this tenant
        existing = TenantLLMService.query(
            tenant_id=tenant_id,
            llm_name=llm_name,
            llm_factory=llm_factory,
            model_type=model_type
        )
        if existing:
            # Update existing record
            TenantLLMService.filter_update(
                [TenantLLM.tenant_id == tenant_id, TenantLLM.llm_factory == llm_factory, TenantLLM.llm_name == llm_name],
                {"api_key": api_key, "api_base": api_base, "max_tokens": max_tokens, "status": StatusEnum.VALID.value}
            )
            logging.info(f"Updated existing LLM model: {llm_name}@{llm_factory} for tenant {tenant_id}")
        else:
            # Create new record
            TenantLLMService.save(
                tenant_id=tenant_id,
                llm_factory=llm_factory,
                llm_name=llm_name,
                model_type=model_type,
                api_key=api_key,
                api_base=api_base,
                max_tokens=max_tokens,
            )
            logging.info(f"Registered new LLM model: {llm_name}@{llm_factory} for tenant {tenant_id}")

        return get_json_result(data=True)

    except Exception as e:
        logging.exception(f"Failed to register LLM model: {e}")
        return server_error_response(e)
