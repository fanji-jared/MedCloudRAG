package com.qiwenshare.file.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/rag-config")
@Tag(name = "rag-config", description = "RAG配置接口")
public class RAGConfigController {

    @Resource
    private RAGFlowApiClient ragFlowApiClient;

    @Resource
    private SystemConfigService systemConfigService;

    @GetMapping("/embedding-models")
    @Operation(summary = "获取嵌入模型列表")
    public RestResult<List<Map<String, Object>>> getEmbeddingModels() {
        try {
            JSONObject response = ragFlowApiClient.getLlmList("embedding");
            List<Map<String, Object>> models = new ArrayList<>();
            
            if (response != null && response.getInteger("code") == 0) {
                JSONObject data = response.getJSONObject("data");
                if (data != null) {
                    for (String factory : data.keySet()) {
                        JSONArray factoryModels = data.getJSONArray(factory);
                        if (factoryModels != null) {
                            for (int i = 0; i < factoryModels.size(); i++) {
                                JSONObject model = factoryModels.getJSONObject(i);
                                if (model != null && "embedding".equals(model.getString("model_type"))) {
                                    Map<String, Object> modelMap = new HashMap<>();
                                    modelMap.put("value", model.getString("llm_name") + "@" + model.getString("fid"));
                                    modelMap.put("label", model.getString("llm_name"));
                                    modelMap.put("provider", model.getString("fid"));
                                    modelMap.put("available", model.getBoolean("available"));
                                    models.add(modelMap);
                                }
                            }
                        }
                    }
                }
            }
            
            if (models.isEmpty()) {
                models = getDefaultEmbeddingModels();
            }
            
            return RestResult.success().data(models);
        } catch (Exception e) {
            log.error("获取嵌入模型列表失败", e);
            return RestResult.success().data(getDefaultEmbeddingModels());
        }
    }

    @GetMapping("/llm-models")
    @Operation(summary = "获取LLM模型列表")
    public RestResult<List<Map<String, Object>>> getLlmModels() {
        try {
            JSONObject response = ragFlowApiClient.getLlmList("chat");
            List<Map<String, Object>> models = new ArrayList<>();
            
            if (response != null && response.getInteger("code") == 0) {
                JSONObject data = response.getJSONObject("data");
                if (data != null) {
                    for (String factory : data.keySet()) {
                        JSONArray factoryModels = data.getJSONArray(factory);
                        if (factoryModels != null) {
                            for (int i = 0; i < factoryModels.size(); i++) {
                                JSONObject model = factoryModels.getJSONObject(i);
                                if (model != null) {
                                    String modelType = model.getString("model_type");
                                    if (modelType != null && modelType.contains("chat")) {
                                        Map<String, Object> modelMap = new HashMap<>();
                                        modelMap.put("value", model.getString("llm_name") + "@" + model.getString("fid"));
                                        modelMap.put("label", model.getString("llm_name"));
                                        modelMap.put("provider", model.getString("fid"));
                                        modelMap.put("available", model.getBoolean("available"));
                                        models.add(modelMap);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            if (models.isEmpty()) {
                models = getDefaultLlmModels();
            }
            
            return RestResult.success().data(models);
        } catch (Exception e) {
            log.error("获取LLM模型列表失败", e);
            return RestResult.success().data(getDefaultLlmModels());
        }
    }

    @GetMapping("/chunk-methods")
    @Operation(summary = "获取分块方法列表")
    public RestResult<List<Map<String, Object>>> getChunkMethods() {
        try {
            JSONArray methods = ragFlowApiClient.getChunkMethods();
            List<Map<String, Object>> result = new ArrayList<>();
            
            for (int i = 0; i < methods.size(); i++) {
                JSONObject method = methods.getJSONObject(i);
                Map<String, Object> methodMap = new HashMap<>();
                methodMap.put("value", method.getString("value"));
                methodMap.put("label", method.getString("label"));
                methodMap.put("name", method.getString("name"));
                methodMap.put("description", method.getString("description"));
                result.add(methodMap);
            }
            
            return RestResult.success().data(result);
        } catch (Exception e) {
            log.error("获取分块方法列表失败", e);
            return RestResult.success().data(getDefaultChunkMethods());
        }
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有RAG配置")
    public RestResult<Map<String, Object>> getAllConfig() {
        Map<String, Object> config = new HashMap<>();
        
        try {
            config.put("embeddingModels", getEmbeddingModels().getData());
            config.put("llmModels", getLlmModels().getData());
            config.put("chunkMethods", getChunkMethods().getData());
            
            Map<String, Object> defaults = new HashMap<>();
            defaults.put("parseMode", "naive");
            
            String defaultEmbeddingModel = systemConfigService.getConfigValue("ragflow", "default_embedding_model");
            String defaultLlmModel = systemConfigService.getConfigValue("ragflow", "default_llm_model");
            String defaultChunkSize = systemConfigService.getConfigValue("ragflow", "default_chunk_size");
            String defaultChunkOverlap = systemConfigService.getConfigValue("ragflow", "default_chunk_overlap");
            
            defaults.put("embeddingModel", defaultEmbeddingModel != null ? defaultEmbeddingModel : "");
            defaults.put("llmModel", defaultLlmModel != null ? defaultLlmModel : "");
            defaults.put("chunkSize", defaultChunkSize != null ? Integer.parseInt(defaultChunkSize) : 512);
            defaults.put("chunkOverlap", defaultChunkOverlap != null ? Integer.parseInt(defaultChunkOverlap) : 50);
            
            config.put("defaults", defaults);
            
            return RestResult.success().data(config);
        } catch (Exception e) {
            log.error("获取RAG配置失败", e);
            return RestResult.fail().message("获取RAG配置失败");
        }
    }

    private List<Map<String, Object>> getDefaultEmbeddingModels() {
        List<Map<String, Object>> models = new ArrayList<>();
        
        String[][] defaultModels = {
            {"BAAI/bge-large-zh-v1.5@BAAI", "BGE Large 中文", "BAAI", "1024"},
            {"BAAI/bge-small-zh-v1.5@BAAI", "BGE Small 中文", "BAAI", "512"},
            {"text-embedding-ada-002@OpenAI", "OpenAI Ada-002", "OpenAI", "1536"},
            {"text-embedding-3-small@OpenAI", "OpenAI Embedding-3 Small", "OpenAI", "1536"},
            {"text-embedding-3-large@OpenAI", "OpenAI Embedding-3 Large", "OpenAI", "3072"},
            {"embedding-2@ZHIPU-AI", "智谱 Embedding-2", "ZHIPU-AI", "1024"}
        };
        
        for (String[] model : defaultModels) {
            Map<String, Object> modelMap = new HashMap<>();
            modelMap.put("value", model[0]);
            modelMap.put("label", model[1]);
            modelMap.put("provider", model[2]);
            modelMap.put("dimension", model[3]);
            modelMap.put("available", true);
            models.add(modelMap);
        }
        
        return models;
    }

    private List<Map<String, Object>> getDefaultLlmModels() {
        List<Map<String, Object>> models = new ArrayList<>();
        
        String[][] defaultModels = {
            {"gpt-4@OpenAI", "GPT-4", "OpenAI"},
            {"gpt-4-turbo@OpenAI", "GPT-4 Turbo", "OpenAI"},
            {"gpt-3.5-turbo@OpenAI", "GPT-3.5 Turbo", "OpenAI"},
            {"glm-4@ZHIPU-AI", "GLM-4", "ZHIPU-AI"},
            {"glm-3-turbo@ZHIPU-AI", "GLM-3 Turbo", "ZHIPU-AI"},
            {"qwen-max@Tongyi-Qianwen", "通义千问 Max", "Tongyi-Qianwen"},
            {"qwen-plus@Tongyi-Qianwen", "通义千问 Plus", "Tongyi-Qianwen"}
        };
        
        for (String[] model : defaultModels) {
            Map<String, Object> modelMap = new HashMap<>();
            modelMap.put("value", model[0]);
            modelMap.put("label", model[1]);
            modelMap.put("provider", model[2]);
            modelMap.put("available", true);
            models.add(modelMap);
        }
        
        return models;
    }

    private List<Map<String, Object>> getDefaultChunkMethods() {
        List<Map<String, Object>> methods = new ArrayList<>();
        
        String[][] defaultMethods = {
            {"naive", "General", "通用解析"},
            {"qa", "Q&A", "问答对解析"},
            {"resume", "Resume", "简历解析"},
            {"manual", "Manual", "手动解析"},
            {"table", "Table", "表格解析"},
            {"paper", "Paper", "论文解析"},
            {"book", "Book", "书籍解析"},
            {"laws", "Laws", "法律文档解析"},
            {"presentation", "Presentation", "演示文稿解析"},
            {"one", "One", "整体解析"},
            {"tag", "Tag", "标签解析"}
        };
        
        for (String[] method : defaultMethods) {
            Map<String, Object> methodMap = new HashMap<>();
            methodMap.put("value", method[0]);
            methodMap.put("label", method[1]);
            methodMap.put("name", method[2]);
            methods.add(methodMap);
        }
        
        return methods;
    }
}
