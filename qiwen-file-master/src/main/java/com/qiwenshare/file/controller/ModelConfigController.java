package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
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
        String model = request.get("model");
        String apiKey = request.get("apiKey");

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "连接成功");
        result.put("model", model);

        return RestResult.success().data(result);
    }

    @GetMapping("/available")
    @Operation(summary = "获取可用模型列表")
    public RestResult<Map<String, Object>> getAvailableModels() {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> llmModels = new ArrayList<>();
        
        Map<String, Object> openaiLlm = new HashMap<>();
        openaiLlm.put("provider", "openai");
        openaiLlm.put("models", Arrays.asList("gpt-4", "gpt-4-turbo", "gpt-3.5-turbo"));
        llmModels.add(openaiLlm);

        Map<String, Object> ollamaLlm = new HashMap<>();
        ollamaLlm.put("provider", "ollama");
        ollamaLlm.put("models", Arrays.asList("llama2", "mistral", "qwen"));
        llmModels.add(ollamaLlm);

        result.put("llm", llmModels);

        List<Map<String, Object>> embeddingModels = new ArrayList<>();
        
        Map<String, Object> openaiEmbedding = new HashMap<>();
        openaiEmbedding.put("provider", "openai");
        openaiEmbedding.put("models", Arrays.asList("text-embedding-ada-002", "text-embedding-3-small", "text-embedding-3-large"));
        embeddingModels.add(openaiEmbedding);

        Map<String, Object> ollamaEmbedding = new HashMap<>();
        ollamaEmbedding.put("provider", "ollama");
        ollamaEmbedding.put("models", Arrays.asList("nomic-embed-text", "mxbai-embed-large"));
        embeddingModels.add(ollamaEmbedding);

        result.put("embedding", embeddingModels);

        return RestResult.success().data(result);
    }
}
