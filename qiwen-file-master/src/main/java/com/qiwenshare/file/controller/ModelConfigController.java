package com.qiwenshare.file.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.domain.ModelConfig;
import com.qiwenshare.file.service.ModelConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/model")
@Tag(name = "modelConfig", description = "模型配置接口")
public class ModelConfigController {

    @Resource
    private ModelConfigService modelConfigService;

    @Resource
    private RAGFlowApiClient ragFlowApiClient;

    @GetMapping("/config")
    @Operation(summary = "获取模型配置")
    public RestResult<Map<String, Object>> getConfig() {
        Map<String, Object> result = new HashMap<>();

        ModelConfig llmConfig = modelConfigService.getDefaultByModelType("llm");
        Map<String, Object> llm = new HashMap<>();
        if (llmConfig != null) {
            llm.put("provider", llmConfig.getProvider());
            llm.put("model", llmConfig.getModelName());
            llm.put("temperature", 0.7);
            llm.put("topK", 5);
            llm.put("topP", 0.9);
            llm.put("maxTokens", 4096);
        } else {
            llm.put("provider", "openai");
            llm.put("model", "gpt-4");
            llm.put("temperature", 0.7);
            llm.put("topK", 5);
            llm.put("topP", 0.9);
            llm.put("maxTokens", 4096);
        }
        result.put("llm", llm);

        ModelConfig embeddingConfig = modelConfigService.getDefaultByModelType("embedding");
        Map<String, Object> embedding = new HashMap<>();
        if (embeddingConfig != null) {
            embedding.put("provider", embeddingConfig.getProvider());
            embedding.put("model", embeddingConfig.getModelName());
            embedding.put("chunkSize", 512);
            embedding.put("chunkOverlap", 50);
        } else {
            embedding.put("provider", "openai");
            embedding.put("model", "text-embedding-ada-002");
            embedding.put("chunkSize", 512);
            embedding.put("chunkOverlap", 50);
        }
        result.put("embedding", embedding);

        return RestResult.success().data(result);
    }

    @PostMapping("/llm")
    @Operation(summary = "保存LLM配置")
    public RestResult<Void> saveLlmConfig(@RequestBody Map<String, Object> request) {
        ModelConfig config = modelConfigService.getDefaultByModelType("llm");
        if (config == null) {
            config = new ModelConfig();
            config.setModelType("llm");
            config.setIsDefault(true);
            config.setStatus("active");
            config.setCreateTime(DateUtil.getCurrentTime());
        }

        config.setProvider((String) request.get("provider"));
        config.setModelName((String) request.get("model"));
        config.setApiKey((String) request.get("apiKey"));
        config.setApiUrl((String) request.get("apiUrl"));
        config.setUpdateTime(DateUtil.getCurrentTime());

        if (config.getConfigId() == null) {
            modelConfigService.save(config);
        } else {
            modelConfigService.updateById(config);
        }

        return RestResult.success();
    }

    @PostMapping("/embedding")
    @Operation(summary = "保存嵌入模型配置")
    public RestResult<Void> saveEmbeddingConfig(@RequestBody Map<String, Object> request) {
        ModelConfig config = modelConfigService.getDefaultByModelType("embedding");
        if (config == null) {
            config = new ModelConfig();
            config.setModelType("embedding");
            config.setIsDefault(true);
            config.setStatus("active");
            config.setCreateTime(DateUtil.getCurrentTime());
        }

        config.setProvider((String) request.get("provider"));
        config.setModelName((String) request.get("model"));
        config.setApiKey((String) request.get("apiKey"));
        config.setApiUrl((String) request.get("apiUrl"));
        config.setUpdateTime(DateUtil.getCurrentTime());

        if (config.getConfigId() == null) {
            modelConfigService.save(config);
        } else {
            modelConfigService.updateById(config);
        }

        return RestResult.success();
    }

    @PostMapping("/test")
    @Operation(summary = "测试模型连接")
    public RestResult<Map<String, Object>> testModel(@RequestBody Map<String, String> request) {
        String provider = request.get("provider");
        String modelName = request.get("modelName");
        String apiUrl = request.get("apiUrl");
        String apiKey = request.get("apiKey");

        if (provider == null || provider.isEmpty()) {
            return RestResult.fail().message("缺少provider参数");
        }
        if (modelName == null || modelName.isEmpty()) {
            return RestResult.fail().message("缺少modelName参数");
        }

        Map<String, Object> testResult;

        if ("ollama".equalsIgnoreCase(provider)) {
            testResult = ragFlowApiClient.testOllamaConnection(apiUrl, modelName);
        } else {
            testResult = ragFlowApiClient.testChatCompletionConnection(apiUrl, apiKey, modelName);
        }

        return RestResult.success().data(testResult);
    }

    @GetMapping("/available")
    @Operation(summary = "获取可用模型列表")
    public RestResult<Map<String, Object>> getAvailableModels(
            @RequestParam(value = "provider", required = false) String provider,
            @RequestParam(value = "apiUrl", required = false) String apiUrl) {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> llmModels = new ArrayList<>();
        List<Map<String, Object>> embeddingModels = new ArrayList<>();

        if ("ollama".equalsIgnoreCase(provider)) {
            List<String> ollamaModels = ragFlowApiClient.getAvailableModelsFromOllama(apiUrl);
            Map<String, Object> ollamaLlm = new HashMap<>();
            ollamaLlm.put("provider", "ollama");
            ollamaLlm.put("models", ollamaModels);
            llmModels.add(ollamaLlm);

            Map<String, Object> ollamaEmbedding = new HashMap<>();
            ollamaEmbedding.put("provider", "ollama");
            ollamaEmbedding.put("models", ollamaModels);
            embeddingModels.add(ollamaEmbedding);
        } else {
            JSONObject factoriesResponse = ragFlowApiClient.getLlmFactories();
            if (factoriesResponse != null) {
                JSONObject data = factoriesResponse.getJSONObject("data");
                if (data != null) {
                    for (String factoryName : data.keySet()) {
                        JSONObject factory = data.getJSONObject(factoryName);
                        if (factory != null) {
                            Map<String, Object> factoryEntry = new HashMap<>();
                            factoryEntry.put("provider", factoryName);
                            factoryEntry.put("label", factory.getString("name") != null ? factory.getString("name") : factoryName);
                            JSONArray models = factory.getJSONArray("models");
                            if (models != null) {
                                List<String> modelNames = new ArrayList<>();
                                for (int i = 0; i < models.size(); i++) {
                                    Object item = models.get(i);
                                    if (item instanceof String) {
                                        modelNames.add((String) item);
                                    } else if (item instanceof JSONObject) {
                                        String name = ((JSONObject) item).getString("name");
                                        if (name != null) {
                                            modelNames.add(name);
                                        }
                                    }
                                }
                                factoryEntry.put("models", modelNames);
                            } else {
                                factoryEntry.put("models", Collections.emptyList());
                            }
                            String modelType = factory.getString("model_type");
                            if ("embedding".equalsIgnoreCase(modelType)) {
                                embeddingModels.add(factoryEntry);
                            } else {
                                llmModels.add(factoryEntry);
                            }
                        }
                    }
                }
            }

            if (llmModels.isEmpty()) {
                llmModels.addAll(getFallbackLlmModels());
            }
            if (embeddingModels.isEmpty()) {
                embeddingModels.addAll(getFallbackEmbeddingModels());
            }

            ModelConfig ollamaConfig = modelConfigService.listByProvider("ollama").stream().findFirst().orElse(null);
            String ollamaUrl = ollamaConfig != null ? ollamaConfig.getApiUrl() : null;
            List<String> ollamaModels = ragFlowApiClient.getAvailableModelsFromOllama(ollamaUrl);
            if (!ollamaModels.isEmpty()) {
                Map<String, Object> ollamaLlm = new HashMap<>();
                ollamaLlm.put("provider", "ollama");
                ollamaLlm.put("label", "Ollama (本地)");
                ollamaLlm.put("models", ollamaModels);
                llmModels.add(ollamaLlm);

                Map<String, Object> ollamaEmbedding = new HashMap<>();
                ollamaEmbedding.put("provider", "ollama");
                ollamaEmbedding.put("label", "Ollama (本地)");
                ollamaEmbedding.put("models", ollamaModels);
                embeddingModels.add(ollamaEmbedding);
            }
        }

        result.put("llm", llmModels);
        result.put("embedding", embeddingModels);

        return RestResult.success().data(result);
    }

    private List<Map<String, Object>> getFallbackLlmModels() {
        List<Map<String, Object>> fallback = new ArrayList<>();

        Map<String, Object> openai = new HashMap<>();
        openai.put("provider", "openai");
        openai.put("label", "OpenAI");
        openai.put("models", Arrays.asList("gpt-4", "gpt-4-turbo", "gpt-3.5-turbo"));
        fallback.add(openai);

        Map<String, Object> zhipu = new HashMap<>();
        zhipu.put("provider", "zhipu");
        zhipu.put("label", "智谱 AI");
        zhipu.put("models", Arrays.asList("glm-4", "glm-3-turbo"));
        fallback.add(zhipu);

        Map<String, Object> aliyun = new HashMap<>();
        aliyun.put("provider", "aliyun");
        aliyun.put("label", "阿里通义");
        aliyun.put("models", Arrays.asList("qwen-max", "qwen-plus", "qwen-turbo"));
        fallback.add(aliyun);

        return fallback;
    }

    private List<Map<String, Object>> getFallbackEmbeddingModels() {
        List<Map<String, Object>> fallback = new ArrayList<>();

        Map<String, Object> openai = new HashMap<>();
        openai.put("provider", "openai");
        openai.put("label", "OpenAI");
        openai.put("models", Arrays.asList("text-embedding-ada-002", "text-embedding-3-small", "text-embedding-3-large"));
        fallback.add(openai);

        return fallback;
    }
}
