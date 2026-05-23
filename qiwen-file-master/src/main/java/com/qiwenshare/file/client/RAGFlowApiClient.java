package com.qiwenshare.file.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.qiwenshare.file.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Slf4j
@Component
public class RAGFlowApiClient {

    private static final String REDIS_KEY_ROOT_FOLDER_ID = "ragflow:root_folder_id";
    private static final long CACHE_EXPIRE_HOURS = 24;

    private static final String DEFAULT_RAGFLOW_URL = "http://localhost:9380";
    private static final String DEFAULT_RAGFLOW_API_KEY = "";
    private static final String DEFAULT_MINIO_BUCKET = "medcloud-files";
    private static final String DEFAULT_PREFIX_PATH = "files";

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private com.qiwenshare.file.service.ModelConfigService modelConfigService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final StringRedisTemplate redisTemplate;

    public RAGFlowApiClient(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String getRagflowUrl() {
        String url = systemConfigService.getConfigValue("ragflow", "url");
        return (url != null && !url.isEmpty()) ? url : DEFAULT_RAGFLOW_URL;
    }

    private Object toNumber(Object value) {
        if (value instanceof Number) return value;
        if (value instanceof String) {
            try {
                String s = (String) value;
                if (s.contains(".") || s.contains("e") || s.contains("E")) {
                    return Double.parseDouble(s);
                }
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                return value;
            }
        }
        return value;
    }

    private String getRagflowApiKey() {
        String apiKey = systemConfigService.getConfigValue("ragflow", "api_key");
        return (apiKey != null && !apiKey.isEmpty()) ? apiKey : DEFAULT_RAGFLOW_API_KEY;
    }

    private String getMinioBucket() {
        String bucket = systemConfigService.getConfigValue("storage", "minio_bucket");
        return (bucket != null && !bucket.isEmpty()) ? bucket : DEFAULT_MINIO_BUCKET;
    }

    private String getPrefixPath() {
        String prefix = systemConfigService.getConfigValue("storage", "prefix_path");
        return (prefix != null && !prefix.isEmpty()) ? prefix : DEFAULT_PREFIX_PATH;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }
        return headers;
    }

    private String convertToRagflowPath(String minioPath) {
        String prefixPath = getPrefixPath();
        if (prefixPath != null && !prefixPath.isEmpty() && minioPath.startsWith(prefixPath + "/")) {
            return minioPath.substring(prefixPath.length() + 1);
        }
        return minioPath;
    }

    public boolean syncDocument(String docId, String kbId, String name, String minioPath, long size, String fileType, Map<String, Object> metadata) {
        String url = getRagflowUrl() + "/api/v1/document/sync";

        String ragflowPath = convertToRagflowPath(minioPath);
        String minioUrl = "minio://" + getMinioBucket() + "/" + ragflowPath;

        log.info("同步文档路径转换: 原始路径={}, RAGFlow路径={}", minioPath, minioUrl);

        Map<String, Object> body = new HashMap<>();
        body.put("doc_id", docId);
        body.put("kb_id", kbId);
        body.put("name", name);
        body.put("url", minioUrl);
        body.put("size", size);
        body.put("type", fileType);
        body.put("metadata", metadata != null ? metadata : Collections.emptyMap());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("同步文档到RAGFlow成功: docId={}, kbId={}", docId, kbId);
                    return true;
                }
            }
            log.error("同步文档到RAGFlow失败: docId={}, kbId={}, response={}", docId, kbId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("同步文档到RAGFlow异常: docId={}, kbId={}", docId, kbId, e);
            return false;
        }
    }



    public boolean deleteSyncedDocument(String docId) {
        String url = getRagflowUrl() + "/api/v1/document/sync/" + docId;

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("删除同步文档成功: docId={}", docId);
                    return true;
                }
            }
            log.error("删除同步文档失败: docId={}, response={}", docId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("删除同步文档异常: docId={}", docId, e);
            return false;
        }
    }

    private static final Set<String> SUMMARY_SUPPORTED_EXTENSIONS = new HashSet<>(Arrays.asList(
        "pdf", "doc", "docx", "txt", "md", "rtf", "odt",
        "xls", "xlsx", "csv", "ppt", "pptx",
        "html", "htm", "xml", "json"
    ));

    public boolean isSummarySupported(String fileExtension) {
        if (fileExtension == null) return false;
        return SUMMARY_SUPPORTED_EXTENSIONS.contains(fileExtension.toLowerCase());
    }

    public java.util.Set<String> getSummarySupportedExtensions() {
        return SUMMARY_SUPPORTED_EXTENSIONS;
    }

    public String generateSummary(String docId, String fileTextContent, String fileType, int maxLength) {
        String fileExtension = fileType;
        if (fileExtension == null || fileExtension.isEmpty()) {
            log.warn("文件类型为空，无法生成摘要");
            return null;
        }
        if (!isSummarySupported(fileExtension)) {
            log.warn("不支持的摘要生成文件类型: {}", fileExtension);
            return null;
        }

        if (fileTextContent == null || fileTextContent.trim().isEmpty()) {
            log.warn("文件文本内容为空，无法生成摘要: docId={}", docId);
            return null;
        }

        com.qiwenshare.file.domain.ModelConfig llmConfig = modelConfigService.getDefaultByModelType("llm");
        if (llmConfig == null) {
            String defaultModel = systemConfigService.getConfigValue("ragflow", "default_llm_model");
            if (defaultModel != null && !defaultModel.isEmpty()) {
                log.info("使用系统配置的默认LLM模型: {}", defaultModel);
            } else {
                log.error("未配置LLM模型，无法生成摘要");
                return null;
            }
        }

        int maxContentChars = 8000;
        String truncatedContent;
        if (fileTextContent.length() > maxContentChars) {
            truncatedContent = fileTextContent.substring(0, maxContentChars) + "\n\n[...文件内容过长，已截取前" + maxContentChars + "字符...]";
        } else {
            truncatedContent = fileTextContent;
        }

        String prompt = "请对以下文档内容生成一份结构化摘要。\n\n" +
            "要求：\n" +
            "1. 摘要长度不超过" + maxLength + "字\n" +
            "2. 突出文档的核心内容和关键信息\n" +
            "3. 如果是医疗相关文档，请重点提取：患者信息、诊断结果、治疗方案、用药信息等关键医疗要素\n" +
            "4. 语言简洁专业，使用条目式结构\n" +
            "5. 在摘要末尾必须附加以下免责声明：\n" +
            "\"⚠️ 免责声明：本摘要由AI自动生成，仅供参考，不能用于实际的医疗诊断、治疗决策或其他医疗用途。如有健康问题，请务必咨询专业医疗人员。\"\n\n" +
            "文档内容如下：\n---\n" + truncatedContent + "\n---\n\n请直接输出摘要内容。";

        try {
            String response = callLlm(llmConfig, prompt, maxLength + 200);
            if (response != null && !response.isEmpty()) {
                log.info("LLM生成摘要成功: docId={}, length={}", docId, response.length());
                return response;
            }
        } catch (Exception e) {
            log.error("LLM生成摘要异常: docId={}", docId, e);
        }
        return null;
    }

    public JSONObject generateNamingSuggestion(String originalName, String fileType, Map<String, Object> metadata, String summary) {
        com.qiwenshare.file.domain.ModelConfig llmConfig = modelConfigService.getDefaultByModelType("llm");
        if (llmConfig == null) {
            String defaultModel = systemConfigService.getConfigValue("ragflow", "default_llm_model");
            if (defaultModel == null || defaultModel.isEmpty()) {
                log.error("未配置LLM模型，无法生成命名建议");
                return buildFallbackNamingResult(originalName);
            }
        }

        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("请为以下文件推荐一个简洁、专业、有意义的中文文件名。\n\n");
        promptBuilder.append("原始文件名：").append(originalName != null ? originalName : "").append("\n");
        if (fileType != null && !fileType.isEmpty()) {
            promptBuilder.append("文件类型：").append(fileType).append("\n");
        }
        if (metadata != null && !metadata.isEmpty()) {
            promptBuilder.append("文件元数据：\n");
            for (Map.Entry<String, Object> entry : metadata.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().toString().isEmpty()) {
                    promptBuilder.append("  - ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
                }
            }
        }
        if (summary != null && !summary.isEmpty()) {
            promptBuilder.append("文件摘要：").append(summary.length() > 300 ? summary.substring(0, 300) + "..." : summary).append("\n");
        }
        promptBuilder.append("\n要求：\n");
        promptBuilder.append("1. 文件名应简洁、专业、能体现文件内容\n");
        promptBuilder.append("2. 保留原始文件扩展名\n");
        promptBuilder.append("3. 如果有医疗元数据（如患者姓名、科室、诊断等），优先体现在文件名中\n");
        promptBuilder.append("4. 请生成3-4个不同的候选文件名，风格各异（如：简洁型、详细型、结构化型等）\n");
        promptBuilder.append("5. 请以JSON格式返回：{\"suggested_name\": \"推荐文件名\", \"alternative_names\": [\"备选1\", \"备选2\", \"备选3\"]}\n");
        promptBuilder.append("6. 只返回JSON，不要添加其他说明文字\n");

        try {
            String response = callLlm(llmConfig, promptBuilder.toString(), 500);
            if (response != null && !response.isEmpty()) {
                String jsonStr = response.trim();
                if (jsonStr.startsWith("```json")) {
                    jsonStr = jsonStr.substring(7);
                }
                if (jsonStr.startsWith("```")) {
                    jsonStr = jsonStr.substring(3);
                }
                if (jsonStr.endsWith("```")) {
                    jsonStr = jsonStr.substring(0, jsonStr.length() - 3);
                }
                jsonStr = jsonStr.trim();
                JSONObject result = JSON.parseObject(jsonStr);
                if (result != null && result.containsKey("suggested_name")) {
                    log.info("LLM生成命名建议成功: originalName={}", originalName);
                    return result;
                }
            }
        } catch (Exception e) {
            log.error("LLM生成命名建议异常: originalName={}", originalName, e);
        }
        return buildFallbackNamingResult(originalName);
    }

    private JSONObject buildFallbackNamingResult(String originalName) {
        JSONObject result = new JSONObject();
        if (originalName != null && !originalName.isEmpty()) {
            String ext = "";
            String nameWithoutExt = originalName;
            if (originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
                nameWithoutExt = originalName.substring(0, originalName.lastIndexOf("."));
            }
            result.put("suggested_name", nameWithoutExt + "_重命名" + ext);
            result.put("alternative_names", Collections.singletonList(nameWithoutExt + "_新文件" + ext));
        } else {
            result.put("suggested_name", "未命名文件");
            result.put("alternative_names", Collections.emptyList());
        }
        return result;
    }

    @Value("${deployment.host:localhost}")
    private String deploymentHost;

    private String callLlm(com.qiwenshare.file.domain.ModelConfig llmConfig, String prompt, int maxTokens) {
        if (llmConfig != null) {
            String provider = llmConfig.getProvider();
            String modelName = llmConfig.getModelName();
            String apiUrl = llmConfig.getApiUrl();
            String apiKey = llmConfig.getApiKey();

            if ("ollama".equalsIgnoreCase(provider)) {
                return callOllama(apiUrl, modelName, prompt, maxTokens);
            } else {
                return callChatCompletion(apiUrl, apiKey, modelName, prompt, maxTokens);
            }
        }

        String defaultModel = systemConfigService.getConfigValue("ragflow", "default_llm_model");
        if (defaultModel != null && !defaultModel.isEmpty()) {
            if (defaultModel.contains("@Ollama") || defaultModel.contains("@ollama")) {
                String actualModelName = defaultModel.split("@")[0];
                String ollamaUrl = systemConfigService.getConfigValue("ollama", "api_url");
                if (ollamaUrl == null || ollamaUrl.isEmpty()) {
                    ollamaUrl = "http://" + deploymentHost + ":11434";
                }
                return callOllama(ollamaUrl, actualModelName, prompt, maxTokens);
            }
            String ragflowUrl = getRagflowUrl();
            String ragflowApiKey = getRagflowApiKey();
            return callChatCompletion(ragflowUrl, ragflowApiKey, defaultModel, prompt, maxTokens);
        }

        log.error("无可用的LLM模型配置");
        return null;
    }

    private String callOllama(String ollamaUrl, String modelName, String prompt, int maxTokens) {
        if (ollamaUrl == null || ollamaUrl.isEmpty()) {
            ollamaUrl = "http://" + deploymentHost + ":11434";
        }
        String url = ollamaUrl.replaceAll("/+$", "") + "/api/generate";

        Map<String, Object> body = new HashMap<>();
        body.put("model", modelName);
        body.put("prompt", prompt);
        body.put("stream", false);
        Map<String, Object> options = new HashMap<>();
        options.put("num_predict", maxTokens);
        body.put("options", options);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                boolean done = jsonResponse.getBooleanValue("done");
                if (done) {
                    return jsonResponse.getString("response");
                }
            }
        } catch (Exception e) {
            log.error("Ollama调用失败: url={}, model={}", url, modelName, e);
        }
        return null;
    }

    private String callChatCompletion(String apiUrl, String apiKey, String modelName, String prompt, int maxTokens) {
        String url;
        if (apiUrl == null || apiUrl.isEmpty()) {
            url = "https://api.openai.com/v1/chat/completions";
        } else {
            url = apiUrl.replaceAll("/+$", "");
            if (!url.endsWith("/chat/completions")) {
                if (url.endsWith("/v1")) {
                    url += "/chat/completions";
                } else if (url.endsWith("/v1/")) {
                    url += "chat/completions";
                } else {
                    url += "/v1/chat/completions";
                }
            }
        }

        String actualModelName = modelName;
        int atIndex = actualModelName.indexOf('@');
        if (atIndex > 0) {
            actualModelName = actualModelName.substring(0, atIndex);
        }

        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是智能医疗网盘系统的AI助手，请用中文回答。");

        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", actualModelName);
        body.put("messages", Arrays.asList(systemMessage, userMessage));
        body.put("max_tokens", maxTokens);
        body.put("temperature", 0.3);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.setBearerAuth(apiKey);
        }
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject firstChoice = choices.getJSONObject(0);
                    if (firstChoice != null && firstChoice.containsKey("message")) {
                        return firstChoice.getJSONObject("message").getString("content");
                    }
                }
            }
        } catch (Exception e) {
            log.error("ChatCompletion调用失败: url={}, model={}", url, actualModelName, e);
        }
        return null;
    }

    public void runParsing(String kbId, String documentId) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + kbId + "/chunks";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("document_ids", Collections.singletonList(documentId));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            log.info("触发RAGFlow文档解析: kbId={}, documentId={}, response={}", kbId, documentId, response.getBody());
        } catch (Exception e) {
            log.error("触发RAGFlow文档解析异常: kbId={}, documentId={}", kbId, documentId, e);
        }
    }

    public String createKnowledgeBase(String name) {
        return createKnowledgeBase(name, null, null, null);
    }

    public String createKnowledgeBase(String name, String embeddingModel, String chunkMethod, Map<String, Object> parserConfig) {
        return createKnowledgeBase(name, embeddingModel, chunkMethod, parserConfig, null);
    }

    public String createKnowledgeBase(String name, String embeddingModel, String chunkMethod, Map<String, Object> parserConfig, String language) {
        String url = getRagflowUrl() + "/api/v1/datasets";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        if (embeddingModel != null && !embeddingModel.isEmpty()) {
            body.put("embedding_model", embeddingModel);
        }
        if (chunkMethod != null && !chunkMethod.isEmpty()) {
            body.put("chunk_method", chunkMethod);
        }
        if (parserConfig != null && !parserConfig.isEmpty()) {
            body.put("parser_config", parserConfig);
        }
        if (language != null && !language.isEmpty()) {
            body.put("language", language);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    String kbId = data.getString("id");
                    log.info("创建RAGFlow知识库成功: name={}, kbId={}", name, kbId);
                    return kbId;
                }
            }
            log.error("创建RAGFlow知识库失败: name={}, response={}", name, response.getBody());
            throw new RuntimeException("创建RAGFlow知识库失败: " + response.getBody());
        } catch (Exception e) {
            log.error("创建RAGFlow知识库异常: name={}", name, e);
            throw new RuntimeException("创建RAGFlow知识库异常: " + e.getMessage(), e);
        }
    }

    public boolean updateDataset(String datasetId, Map<String, Object> updates) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(updates, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("更新RAGFlow知识库成功: datasetId={}, updates={}", datasetId, updates.keySet());
                    return true;
                }
            }
            log.error("更新RAGFlow知识库失败: datasetId={}, response={}", datasetId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("更新RAGFlow知识库异常: datasetId={}", datasetId, e);
            return false;
        }
    }

    public boolean deleteDataset(String datasetId) {
        String url = getRagflowUrl() + "/api/v1/datasets";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("ids", Collections.singletonList(datasetId));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("删除RAGFlow知识库成功: datasetId={}", datasetId);
                    return true;
                }
            }
            log.error("删除RAGFlow知识库失败: datasetId={}, response={}", datasetId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("删除RAGFlow知识库异常: datasetId={}", datasetId, e);
            return false;
        }
    }

    public String createChatAssistant(String name, String datasetId) {
        return createChatAssistant(name, datasetId, null, null, null);
    }

    public String createChatAssistant(String name, String datasetId, String llmModel, String promptTemplate) {
        return createChatAssistant(name, datasetId, llmModel, promptTemplate, null);
    }

    public String createChatAssistant(String name, String datasetId, String llmModel, String promptTemplate, Map<String, Object> chatParams) {
        String url = getRagflowUrl() + "/api/v1/chats";

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("dataset_ids", Collections.singletonList(datasetId));

        String defaultDescription = systemConfigService.getConfigValue("ragflow", "default_assistant_description");
        body.put("description", defaultDescription != null && !defaultDescription.isEmpty() ?
            defaultDescription : "基于智能医疗网盘系统的AI助手，专注于" + name + "领域的知识问答");
        
        // Only pass llm parameter if the model is available in RAGFlow's tenant_llm table
        // Otherwise, let RAGFlow use the tenant's default LLM model
        if (llmModel != null && !llmModel.isEmpty()) {
            if (isModelAvailableInRagflow(llmModel, "chat")) {
                Map<String, Object> llm = new HashMap<>();
                llm.put("model_name", llmModel);
                llm.put("model_type", "chat");
                body.put("llm", llm);
                log.info("使用指定模型创建Assistant: {}", llmModel);
            } else {
                log.warn("模型 {} 在RAGFlow中不可用，将使用RAGFlow默认模型创建Assistant", llmModel);
            }
        }
        
        Map<String, Object> prompt = new HashMap<>();
        String systemPrompt = promptTemplate;
        if (systemPrompt == null || systemPrompt.isEmpty() || !systemPrompt.contains("{knowledge}")) {
            systemPrompt = getChineseDefaultSystemPrompt();
            log.info("使用中文默认system prompt");
        }
        prompt.put("prompt", systemPrompt);

        String defaultOpener = systemConfigService.getConfigValue("ragflow", "default_opener");
        prompt.put("prologue", defaultOpener != null && !defaultOpener.isEmpty() ?
            defaultOpener : "您好！我是" + name + "的AI助手，有什么可以帮您的吗？");

        String defaultEmptyResponse = systemConfigService.getConfigValue("ragflow", "default_empty_response");
        prompt.put("empty_response", defaultEmptyResponse != null && !defaultEmptyResponse.isEmpty() ?
            defaultEmptyResponse : "抱歉，在知识库中未找到与您问题相关的内容。请尝试换一种方式提问。");

        prompt.put("quote", true);
        prompt.put("tts", false);
        prompt.put("refine_multiturn", true);

        body.put("prompt", prompt);
        
        double defaultSimilarityThreshold = 0.1;
        String similarityThresholdStr = systemConfigService.getConfigValue("ragflow", "default_similarity_threshold");
        if (similarityThresholdStr != null && !similarityThresholdStr.isEmpty()) {
            try { defaultSimilarityThreshold = Double.parseDouble(similarityThresholdStr); } catch (Exception e) { /* ignore */ }
        }

        double defaultVectorWeight = 0.3;
        String vectorWeightStr = systemConfigService.getConfigValue("ragflow", "default_vector_similarity_weight");
        if (vectorWeightStr != null && !vectorWeightStr.isEmpty()) {
            try { defaultVectorWeight = Double.parseDouble(vectorWeightStr); } catch (Exception e) { /* ignore */ }
        }

        int defaultTopN = 6;
        String topNStr = systemConfigService.getConfigValue("ragflow", "default_top_n");
        if (topNStr != null && !topNStr.isEmpty()) {
            try { defaultTopN = Integer.parseInt(topNStr); } catch (Exception e) { /* ignore */ }
        }

        int defaultTopK = 1024;
        String topKStr = systemConfigService.getConfigValue("ragflow", "default_top_k");
        if (topKStr != null && !topKStr.isEmpty()) {
            try { defaultTopK = Integer.parseInt(topKStr); } catch (Exception e) { /* ignore */ }
        }

        body.put("top_n", chatParams != null && chatParams.containsKey("top_n") ? chatParams.get("top_n") : defaultTopN);
        body.put("top_k", chatParams != null && chatParams.containsKey("top_k") ? chatParams.get("top_k") : defaultTopK);
        body.put("similarity_threshold", chatParams != null && chatParams.containsKey("similarity_threshold") ? chatParams.get("similarity_threshold") : defaultSimilarityThreshold);
        body.put("vector_similarity_weight", chatParams != null && chatParams.containsKey("vector_similarity_weight") ? chatParams.get("vector_similarity_weight") : defaultVectorWeight);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    String chatId = data.getString("id");
                    log.info("创建RAGFlow Chat Assistant成功: name={}, chatId={}, datasetId={}", name, chatId, datasetId);
                    return chatId;
                } else {
                    String message = jsonResponse.getString("message");
                    log.error("创建RAGFlow Chat Assistant失败: name={}, datasetId={}, code={}, message={}", 
                        name, datasetId, jsonResponse.getInteger("code"), message);
                    throw new RuntimeException("创建RAGFlow Chat Assistant失败: " + message);
                }
            }
            log.error("创建RAGFlow Chat Assistant失败: name={}, datasetId={}, response={}", name, datasetId, response.getBody());
            throw new RuntimeException("创建RAGFlow Chat Assistant失败: " + response.getBody());
        } catch (Exception e) {
            log.error("创建RAGFlow Chat Assistant异常: name={}, datasetId={}", name, datasetId, e);
            throw new RuntimeException("创建RAGFlow Chat Assistant异常: " + e.getMessage(), e);
        }
    }

    /**
     * Check if a model is available in RAGFlow's tenant_llm table.
     * Model name format: "modelName@FactoryName" (e.g., "qwen3-vl:235b-cloud@Ollama")
     * Uses RAGFlow's /api/v1/model/list endpoint to verify availability.
     */
    private boolean isModelAvailableInRagflow(String llmModel, String modelType) {
        try {
            String url = getRagflowUrl() + "/api/v1/model/list?model_type=" + modelType;
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    if (data != null) {
                        // data is a map of factory -> [model_list]
                        for (String factoryKey : data.keySet()) {
                            com.alibaba.fastjson2.JSONArray models = data.getJSONArray(factoryKey);
                            if (models != null) {
                                for (int i = 0; i < models.size(); i++) {
                                    JSONObject model = models.getJSONObject(i);
                                    String modelName = model.getString("llm_name");
                                    String factory = model.getString("fid");
                                    boolean available = model.getBooleanValue("available");
                                    if (available && llmModel.equals(modelName + "@" + factory)) {
                                        log.info("模型 {} 在RAGFlow中可用", llmModel);
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                    log.info("模型 {} 在RAGFlow中不可用", llmModel);
                    return false;
                }
            }
            log.warn("查询RAGFlow模型列表失败，假定模型不可用: {}", llmModel);
            return false;
        } catch (Exception e) {
            log.warn("查询RAGFlow模型列表异常，假定模型不可用: {}", llmModel, e);
            return false;
        }
    }
    
    public String getChineseDefaultSystemPrompt() {
        String defaultPrompt = systemConfigService.getConfigValue("ragflow", "default_prompt_template");
        if (defaultPrompt != null && !defaultPrompt.isEmpty() && defaultPrompt.contains("{knowledge}")) {
            return defaultPrompt;
        }
        return "你是基于Spring Boot+检索增强生成（RAG）技术的智能医疗网盘系统的AI助手。你的职责是基于检索到的医疗知识库内容，为医护人员和患者提供准确、专业的医疗信息咨询服务。\n\n" +
            "请严格基于以下检索到的知识内容回答用户的问题。如果知识内容中没有相关信息，请如实告知用户，不要编造或推测医疗信息。\n\n" +
            "检索到的知识内容：\n{knowledge}\n\n用户问题：{question}\n\n回答要求：\n" +
            "1. 优先引用知识库中的原文内容\n" +
            "2. 对于医学专业术语，请同时提供通俗解释\n" +
            "3. 如果涉及用药、诊断等关键医疗信息，请提醒用户咨询专业医生\n" +
            "4. 回答应当条理清晰，必要时使用编号列表";
    }

    public boolean updateChatAssistant(String chatId, Map<String, Object> updates) {
        String url = getRagflowUrl() + "/api/v1/chats/" + chatId;

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(updates, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("更新RAGFlow Chat Assistant成功: chatId={}", chatId);
                    return true;
                }
            }
            log.error("更新RAGFlow Chat Assistant失败: chatId={}, response={}", chatId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("更新RAGFlow Chat Assistant异常: chatId={}", chatId, e);
            return false;
        }
    }

    public boolean deleteChatAssistant(String chatId) {
        String url = getRagflowUrl() + "/api/v1/chats";

        Map<String, Object> body = new HashMap<>();
        body.put("ids", Collections.singletonList(chatId));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("删除RAGFlow Chat Assistant成功: chatId={}", chatId);
                    return true;
                }
            }
            log.error("删除RAGFlow Chat Assistant失败: chatId={}, response={}", chatId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("删除RAGFlow Chat Assistant异常: chatId={}", chatId, e);
            return false;
        }
    }

    public JSONArray listChatAssistants() {
        String url = getRagflowUrl() + "/api/v1/chats";

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray data = jsonResponse.getJSONArray("data");
                    log.info("获取RAGFlow Chat Assistant列表成功: count={}", data != null ? data.size() : 0);
                    return data;
                }
            }
            log.error("获取RAGFlow Chat Assistant列表失败: response={}", response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow Chat Assistant列表异常", e);
        }
        return null;
    }

    public JSONObject getChatAssistant(String chatId) {
        String url = getRagflowUrl() + "/api/v1/chats?id=" + chatId;

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray data = jsonResponse.getJSONArray("data");
                    if (data != null && !data.isEmpty()) {
                        log.info("获取RAGFlow Chat Assistant详情成功: chatId={}", chatId);
                        return data.getJSONObject(0);
                    }
                }
            }
            log.error("获取RAGFlow Chat Assistant详情失败: chatId={}, response={}", chatId, response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow Chat Assistant详情异常: chatId={}", chatId, e);
        }
        return null;
    }

    public String createRagflowSession(String chatId) {
        String url = getRagflowUrl() + "/api/v1/chats/" + chatId + "/sessions";

        Map<String, Object> body = new HashMap<>();
        body.put("name", "New session");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    String sessionId = data.getString("id");
                    log.info("创建RAGFlow Session成功: chatId={}, sessionId={}", chatId, sessionId);
                    return sessionId;
                } else {
                    log.error("创建RAGFlow Session失败: chatId={}, response={}", chatId, response.getBody());
                    throw new RuntimeException("创建RAGFlow Session失败: " + jsonResponse.getString("message"));
                }
            }
            log.error("创建RAGFlow Session失败: chatId={}, response={}", chatId, response.getBody());
            throw new RuntimeException("创建RAGFlow Session失败: " + response.getBody());
        } catch (Exception e) {
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            log.error("创建RAGFlow Session异常: chatId={}", chatId, e);
            throw new RuntimeException("创建RAGFlow Session异常: " + e.getMessage(), e);
        }
    }

    public boolean deleteRagflowSession(String chatId, List<String> sessionIds) {
        String url = getRagflowUrl() + "/api/v1/chats/" + chatId + "/sessions";

        Map<String, Object> body = new HashMap<>();
        body.put("ids", sessionIds);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("删除RAGFlow Session成功: chatId={}, sessionIds={}", chatId, sessionIds);
                    return true;
                }
            }
            log.error("删除RAGFlow Session失败: chatId={}, sessionIds={}, response={}", chatId, sessionIds, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("删除RAGFlow Session异常: chatId={}, sessionIds={}", chatId, sessionIds, e);
            return false;
        }
    }

    public void chatCompletionsStream(String chatId, String question, String ragflowSessionId,
                                       Consumer<String> onAnswer, Consumer<String> onSources,
                                       Consumer<String> onError, Runnable onComplete) {
        chatCompletionsStream(chatId, question, ragflowSessionId, null, onAnswer, onSources, onError, onComplete);
    }

    public void chatCompletionsStream(String chatId, String question, String ragflowSessionId,
                                       Map<String, Object> inferenceParams,
                                       Consumer<String> onAnswer, Consumer<String> onSources,
                                       Consumer<String> onError, Runnable onComplete) {
        String url = getRagflowUrl() + "/api/v1/chats/" + chatId + "/completions";

        Map<String, Object> body = new HashMap<>();
        body.put("question", question);
        body.put("content", question);
        body.put("stream", true);
        if (ragflowSessionId != null && !ragflowSessionId.isEmpty()) {
            body.put("session_id", ragflowSessionId);
        }

        if (inferenceParams != null && !inferenceParams.isEmpty()) {
            if (inferenceParams.containsKey("temperature")) {
                body.put("temperature", toNumber(inferenceParams.get("temperature")));
            }
            if (inferenceParams.containsKey("top_p")) {
                body.put("top_p", toNumber(inferenceParams.get("top_p")));
            }
            if (inferenceParams.containsKey("max_tokens")) {
                body.put("max_tokens", toNumber(inferenceParams.get("max_tokens")));
            }
            if (inferenceParams.containsKey("top_n")) {
                body.put("top_n", toNumber(inferenceParams.get("top_n")));
            }
            if (inferenceParams.containsKey("top_k")) {
                body.put("top_k", toNumber(inferenceParams.get("top_k")));
            }
            if (inferenceParams.containsKey("similarity_threshold")) {
                body.put("similarity_threshold", toNumber(inferenceParams.get("similarity_threshold")));
            }
            if (inferenceParams.containsKey("vector_similarity_weight")) {
                body.put("vector_similarity_weight", toNumber(inferenceParams.get("vector_similarity_weight")));
            }
        }

        try {
            restTemplate.execute(url, HttpMethod.POST, request -> {
                request.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                String apiKey = getRagflowApiKey();
                if (apiKey != null && !apiKey.isEmpty()) {
                    request.getHeaders().setBearerAuth(apiKey);
                }
                request.getBody().write(JSON.toJSONBytes(body));
            }, response -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
                    String line;
                    String lastAnswer = "";
                    while ((line = reader.readLine()) != null) {
                        if (!line.startsWith("data:")) {
                            continue;
                        }
                        String data = line.substring(5).trim();
                        if (data.isEmpty()) {
                            continue;
                        }
                        try {
                            JSONObject json = JSON.parseObject(data);

                            if (json.containsKey("code")) {
                                int code = json.getIntValue("code");
                                if (code != 0) {
                                    String message = json.getString("message");
                                    String errorMsg = message != null ? message : "Unknown error";
                                    log.error("RAGFlow completions返回错误: code={}, message={}", code, errorMsg);
                                    onError.accept(errorMsg);
                                    break;
                                }
                            }

                            if (json.containsKey("data")) {
                                Object dataObj = json.get("data");
                                if (dataObj instanceof Boolean && (Boolean) dataObj) {
                                    break;
                                }
                                if (dataObj instanceof JSONObject) {
                                    JSONObject dataJson = (JSONObject) dataObj;
                                    String answer = dataJson.getString("answer");
                                    if (answer != null && !answer.isEmpty()) {
                                        String incremental = answer.startsWith(lastAnswer)
                                                ? answer.substring(lastAnswer.length())
                                                : answer;
                                        lastAnswer = answer;
                                        if (!incremental.isEmpty()) {
                                            onAnswer.accept(incremental);
                                        }
                                    }
                                    if (dataJson.containsKey("reference")) {
                                        JSONObject reference = dataJson.getJSONObject("reference");
                                        if (reference != null && !reference.isEmpty()
                                                && reference.containsKey("chunks")) {
                                            JSONArray chunks = reference.getJSONArray("chunks");
                                            if (chunks != null && !chunks.isEmpty()) {
                                                onSources.accept(reference.toJSONString());
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            log.warn("解析SSE数据失败: {}", data, e);
                        }
                    }
                    onComplete.run();
                }
                return null;
            });
        } catch (Exception e) {
            log.error("RAGFlow聊天请求异常: chatId={}, question={}", chatId, question, e);
            onError.accept(e.getMessage());
        }
    }

    public void chat(String chatId, String question, Integer topK, String model, Consumer<String> chunkConsumer, Consumer<List<Map<String, Object>>> sourcesConsumer) {
        String url = getRagflowUrl() + "/api/v1/chats_openai/" + chatId + "/chat/completions";

        Map<String, Object> body = new HashMap<>();
        body.put("messages", Collections.singletonList(
            new HashMap<String, Object>() {{
                put("role", "user");
                put("content", question);
            }}
        ));
        body.put("stream", true);
        
        if (topK != null && topK > 0) {
            body.put("top_k", topK);
        }
        
        if (model != null && !model.isEmpty()) {
            body.put("model", model);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String responseBody = response.getBody();
                String[] lines = responseBody.split("\n");
                List<Map<String, Object>> sources = new ArrayList<>();
                
                for (String line : lines) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);
                        if (!"[DONE]".equals(data)) {
                            try {
                                JSONObject chunk = JSON.parseObject(data);
                                
                                if (chunk.containsKey("choices")) {
                                    JSONArray choices = chunk.getJSONArray("choices");
                                    if (choices != null && !choices.isEmpty()) {
                                        JSONObject choice = choices.getJSONObject(0);
                                        JSONObject delta = choice.getJSONObject("delta");
                                        if (delta != null && delta.containsKey("content")) {
                                            String content = delta.getString("content");
                                            if (content != null && !content.isEmpty()) {
                                                chunkConsumer.accept(content);
                                            }
                                        }
                                    }
                                }
                                
                                if (chunk.containsKey("reference")) {
                                    JSONObject reference = chunk.getJSONObject("reference");
                                    if (reference != null && reference.containsKey("chunks")) {
                                        JSONArray chunks = reference.getJSONArray("chunks");
                                        if (chunks != null) {
                                            for (int i = 0; i < chunks.size(); i++) {
                                                JSONObject chunkItem = chunks.getJSONObject(i);
                                                Map<String, Object> source = new HashMap<>();
                                                source.put("content", chunkItem.getString("content"));
                                                source.put("documentId", chunkItem.getString("document_id"));
                                                source.put("documentName", chunkItem.getString("document_keyword"));
                                                source.put("similarity", chunkItem.getDouble("similarity"));
                                                sources.add(source);
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                log.warn("解析SSE数据失败: {}", data, e);
                            }
                        }
                    }
                }
                
                if (!sources.isEmpty() && sourcesConsumer != null) {
                    sourcesConsumer.accept(sources);
                }
            }
        } catch (Exception e) {
            log.error("RAGFlow聊天请求异常: chatId={}, question={}", chatId, question, e);
            throw new RuntimeException("RAGFlow聊天请求异常: " + e.getMessage(), e);
        }
    }

    public String createRagflowFolder(String name, String parentId) {
        String url = getRagflowUrl() + "/api/v1/file/create";
        
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parent_id", parentId);
        body.put("type", "folder");
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    String folderId = jsonResponse.getJSONObject("data").getString("id");
                    log.info("创建RAGFlow文件夹成功: name={}, folderId={}", name, folderId);
                    return folderId;
                }
            }
            log.error("创建RAGFlow文件夹失败: name={}, response={}", name, response.getBody());
        } catch (Exception e) {
            log.error("创建RAGFlow文件夹异常: name={}, parentId={}", name, parentId, e);
        }
        return null;
    }

    public JSONObject getRagflowRootFolder() {
        String url = getRagflowUrl() + "/api/v1/file/root_folder";
        
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    if (data != null) {
                        return data.getJSONObject("root_folder");
                    }
                }
            }
            log.error("获取RAGFlow根文件夹失败: response={}", response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow根文件夹异常", e);
        }
        return null;
    }

    public String getRagflowRootFolderId() {
        try {
            String cachedId = redisTemplate.opsForValue().get(REDIS_KEY_ROOT_FOLDER_ID);
            if (cachedId != null && !cachedId.isEmpty()) {
                log.debug("从Redis缓存获取RAGFlow根目录ID: {}", cachedId);
                return cachedId;
            }
        } catch (Exception e) {
            log.warn("读取Redis缓存失败，将从API获取: {}", e.getMessage());
        }
        
        JSONObject rootFolder = getRagflowRootFolder();
        if (rootFolder != null) {
            String id = rootFolder.getString("id");
            if (id != null && !id.isEmpty()) {
                try {
                    redisTemplate.opsForValue().set(REDIS_KEY_ROOT_FOLDER_ID, id, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
                    log.info("RAGFlow根目录ID已缓存到Redis: {}", id);
                } catch (Exception e) {
                    log.warn("写入Redis缓存失败: {}", e.getMessage());
                }
                return id;
            }
        }
        
        log.error("无法获取RAGFlow根目录ID，请检查RAGFlow服务是否正常运行");
        return null;
    }
    
    public String findRagflowFolder(String name, String parentId) {
        String url = getRagflowUrl() + "/api/v1/file/list?parent_id=" + parentId;
        
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray files = jsonResponse.getJSONObject("data").getJSONArray("files");
                    if (files != null) {
                        for (int i = 0; i < files.size(); i++) {
                            JSONObject file = files.getJSONObject(i);
                            if (name.equals(file.getString("name")) && "folder".equals(file.getString("type"))) {
                                log.info("在RAGFlow中找到已存在的文件夹: name={}, id={}", name, file.getString("id"));
                                return file.getString("id");
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("查找RAGFlow文件夹失败: name={}, parentId={}", name, parentId, e);
        }
        return null;
    }

    public String createRagflowFileRecord(String name, String location, String parentId, String tenantId, Long fileSize, String fileType) {
        String url = getRagflowUrl() + "/api/v1/file/create_record";
        
        String ragflowLocation = location;
        if (location != null && location.startsWith("files/")) {
            ragflowLocation = location.substring(6);
        }
        
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("location", ragflowLocation);
        body.put("parent_id", parentId);
        body.put("size", fileSize);
        body.put("file_type", fileType);
        body.put("source_type", "");
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    String fileId = data.getString("id");
                    log.info("通过API创建RAGFlow文件记录成功: id={}, name={}, location={}", fileId, name, ragflowLocation);
                    return fileId;
                }
            }
            log.error("通过API创建RAGFlow文件记录失败: name={}, response={}", name, response.getBody());
        } catch (Exception e) {
            log.error("通过API创建RAGFlow文件记录异常: name={}, location={}", name, ragflowLocation, e);
        }
        return null;
    }

    public JSONObject getLlmList(String modelType) {
        String url = getRagflowUrl() + "/api/v1/model/list";
        if (modelType != null && !modelType.isEmpty()) {
            url += "?model_type=" + modelType;
        }
        
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("获取RAGFlow模型列表成功: modelType={}", modelType);
                    return jsonResponse;
                }
            }
            log.error("获取RAGFlow模型列表失败: modelType={}, response={}", modelType, response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow模型列表异常: modelType={}", modelType, e);
        }
        return null;
    }

    public List<String> getAvailableModelsFromOllama(String ollamaUrl) {
        if (ollamaUrl == null || ollamaUrl.isEmpty()) {
            ollamaUrl = "http://" + deploymentHost + ":11434";
        }
        String url = ollamaUrl.replaceAll("/+$", "") + "/api/tags";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                JSONArray models = jsonResponse.getJSONArray("models");
                List<String> modelNames = new ArrayList<>();
                if (models != null) {
                    for (int i = 0; i < models.size(); i++) {
                        JSONObject model = models.getJSONObject(i);
                        String name = model.getString("name");
                        if (name != null && !name.isEmpty()) {
                            modelNames.add(name);
                        }
                    }
                }
                log.info("获取Ollama模型列表成功: url={}, models={}", ollamaUrl, modelNames);
                return modelNames;
            }
            log.error("获取Ollama模型列表失败: url={}, response={}", ollamaUrl, response.getBody());
        } catch (Exception e) {
            log.error("获取Ollama模型列表异常: url={}", ollamaUrl, e);
        }
        return Collections.emptyList();
    }

    public Map<String, Object> testOllamaConnection(String ollamaUrl, String modelName) {
        Map<String, Object> result = new HashMap<>();
        if (ollamaUrl == null || ollamaUrl.isEmpty()) {
            ollamaUrl = "http://" + deploymentHost + ":11434";
        }
        String url = ollamaUrl.replaceAll("/+$", "") + "/api/generate";

        Map<String, Object> body = new HashMap<>();
        body.put("model", modelName);
        body.put("prompt", "hello");
        body.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        long startTime = System.currentTimeMillis();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            long responseTime = System.currentTimeMillis() - startTime;
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                boolean done = jsonResponse.getBooleanValue("done");
                if (done) {
                    result.put("success", true);
                    result.put("message", "Ollama连接成功");
                    result.put("responseTime", responseTime);
                    result.put("model", modelName);
                    String responseText = jsonResponse.getString("response");
                    result.put("responsePreview", responseText != null && responseText.length() > 100
                            ? responseText.substring(0, 100) + "..." : responseText);
                    log.info("Ollama连接测试成功: url={}, model={}, responseTime={}ms", ollamaUrl, modelName, responseTime);
                } else {
                    result.put("success", false);
                    result.put("message", "Ollama返回异常: done=false");
                    result.put("responseTime", responseTime);
                }
            } else {
                result.put("success", false);
                result.put("message", "Ollama返回HTTP状态: " + response.getStatusCode());
                result.put("responseTime", System.currentTimeMillis() - startTime);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Ollama连接失败: " + e.getMessage());
            result.put("responseTime", System.currentTimeMillis() - startTime);
            log.error("Ollama连接测试异常: url={}, model={}", ollamaUrl, modelName, e);
        }
        return result;
    }

    public Map<String, Object> testChatCompletionConnection(String apiUrl, String apiKey, String modelName) {
        Map<String, Object> result = new HashMap<>();
        String url;
        if (apiUrl == null || apiUrl.isEmpty()) {
            url = "https://api.openai.com/v1/chat/completions";
        } else {
            url = apiUrl.replaceAll("/+$", "");
            if (!url.endsWith("/chat/completions")) {
                if (url.endsWith("/v1")) {
                    url += "/chat/completions";
                } else if (url.endsWith("/v1/")) {
                    url += "chat/completions";
                } else {
                    url += "/v1/chat/completions";
                }
            }
        }

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", "hello");

        Map<String, Object> body = new HashMap<>();
        body.put("model", modelName);
        body.put("messages", Collections.singletonList(message));
        body.put("max_tokens", 10);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.setBearerAuth(apiKey);
        }
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        long startTime = System.currentTimeMillis();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            long responseTime = System.currentTimeMillis() - startTime;
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    result.put("success", true);
                    result.put("message", "连接测试成功");
                    result.put("responseTime", responseTime);
                    result.put("model", modelName);
                    JSONObject firstChoice = choices.getJSONObject(0);
                    if (firstChoice != null && firstChoice.containsKey("message")) {
                        String content = firstChoice.getJSONObject("message").getString("content");
                        result.put("responsePreview", content != null && content.length() > 100
                                ? content.substring(0, 100) + "..." : content);
                    }
                    log.info("Chat Completion连接测试成功: url={}, model={}, responseTime={}ms", url, modelName, responseTime);
                } else {
                    result.put("success", false);
                    result.put("message", "API返回数据格式异常: 缺少choices");
                    result.put("responseTime", responseTime);
                }
            } else {
                result.put("success", false);
                result.put("message", "API返回HTTP状态: " + response.getStatusCode());
                result.put("responseTime", System.currentTimeMillis() - startTime);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "连接失败: " + e.getMessage());
            result.put("responseTime", System.currentTimeMillis() - startTime);
            log.error("Chat Completion连接测试异常: url={}, model={}", url, modelName, e);
        }
        return result;
    }

    public Map<String, Object> testRagflowConnection() {
        Map<String, Object> result = new HashMap<>();
        String url = getRagflowUrl();
        String apiKey = getRagflowApiKey();

        long startTime = System.currentTimeMillis();
        try {
            String testUrl = url.replaceAll("/+$", "") + "/api/v1/datasets";
            HttpHeaders headers = new HttpHeaders();
            if (apiKey != null && !apiKey.isEmpty()) {
                headers.set("Authorization", "Bearer " + apiKey);
            }
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(testUrl, HttpMethod.GET, entity, String.class);
            long responseTime = System.currentTimeMillis() - startTime;

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                int code = jsonResponse.getIntValue("code");
                if (code == 0) {
                    result.put("success", true);
                    result.put("message", "RAGFlow连接成功");
                    result.put("responseTime", responseTime);
                    result.put("url", url);
                    JSONArray data = jsonResponse.getJSONArray("data");
                    result.put("datasetCount", data != null ? data.size() : 0);
                } else {
                    result.put("success", false);
                    result.put("message", "RAGFlow返回错误: " + jsonResponse.getString("message"));
                    result.put("responseTime", responseTime);
                }
            } else {
                result.put("success", false);
                result.put("message", "RAGFlow返回HTTP状态: " + response.getStatusCode());
                result.put("responseTime", responseTime);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "RAGFlow连接失败: " + e.getMessage());
            result.put("responseTime", System.currentTimeMillis() - startTime);
            log.error("RAGFlow连接测试异常: url={}", url, e);
        }
        return result;
    }

    public JSONObject getLlmFactories() {
        String url = getRagflowUrl() + "/api/v1/llm/factories";

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("获取RAGFlow LLM工厂列表成功");
                    return jsonResponse;
                }
            }
            log.warn("获取RAGFlow LLM工厂列表失败: response={}", response.getBody());
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            log.info("RAGFlow版本不支持LLM工厂列表接口(/api/v1/llm/factories)，将使用备用模型列表");
        } catch (Exception e) {
            log.warn("获取RAGFlow LLM工厂列表异常: {}", e.getMessage());
        }
        return null;
    }

    public JSONArray getChunkMethods() {
        JSONArray methods = new JSONArray();
        
        String[][] chunkMethodData = {
            {"naive", "General", "通用解析", "适用于大多数文档类型，自动识别文档结构"},
            {"qa", "QA", "问答对解析", "适用于 FAQ 文档，自动提取问答对"},
            {"table", "Table", "表格解析", "适用于表格数据，保持表格结构"},
            {"paper", "Paper", "论文解析", "支持学术论文结构，识别摘要、参考文献等"},
            {"book", "Book", "书籍解析", "支持目录识别，适合长篇文档"},
            {"laws", "Laws", "法律文档解析", "法律文书解析，识别条款结构"},
            {"presentation", "Presentation", "演示文稿解析", "PPT/PPTX 文档解析"},
            {"picture", "Picture", "图片 OCR", "图片文字识别，支持扫描件"},
            {"resume", "Resume", "简历解析", "简历文档解析，提取关键信息"},
            {"manual", "Manual", "手动解析", "手动选择分块方式"},
            {"one", "One", "整体解析", "整个文档作为一个块"},
            {"knowledge-graph", "Knowledge Graph", "知识图谱", "构建知识图谱"},
            {"email", "Email", "邮件解析", "邮件文档解析"},
            {"tag", "Tag", "标签解析", "标签集解析"},
            {"audio", "Audio", "音频转写", "音频文件转文字"}
        };
        
        for (String[] data : chunkMethodData) {
            JSONObject method = new JSONObject();
            method.put("value", data[0]);
            method.put("name", data[1]);
            method.put("label", data[2]);
            method.put("description", data[3]);
            methods.add(method);
        }
        
        return methods;
    }

    public JSONObject parseDocuments(String datasetId, List<String> documentIds) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/chunks";

        Map<String, Object> body = new HashMap<>();
        body.put("document_ids", documentIds);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("触发RAGFlow文档解析成功: datasetId={}, docIds={}", datasetId, documentIds);
                    return jsonResponse;
                }
            }
            log.error("触发RAGFlow文档解析失败: datasetId={}, response={}", datasetId, response.getBody());
        } catch (Exception e) {
            log.error("触发RAGFlow文档解析异常: datasetId={}", datasetId, e);
        }
        return null;
    }

    public JSONObject getDocumentChunks(String datasetId, String documentId, int page, int pageSize) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/documents/" + documentId + 
                     "/chunks?page=" + page + "&page_size=" + pageSize;

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("获取RAGFlow文档分块成功: datasetId={}, documentId={}", datasetId, documentId);
                    return jsonResponse;
                }
            }
            log.error("获取RAGFlow文档分块失败: datasetId={}, documentId={}, response={}", datasetId, documentId, response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow文档分块异常: datasetId={}, documentId={}", datasetId, documentId, e);
        }
        return null;
    }

    public JSONObject getDocumentInfo(String datasetId, String documentId) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/documents?id=" + documentId;

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    if (data != null) {
                        JSONArray docs = data.getJSONArray("docs");
                        if (docs != null && !docs.isEmpty()) {
                            return docs.getJSONObject(0);
                        }
                    }
                }
            }
            log.error("获取RAGFlow文档信息失败: datasetId={}, documentId={}, response={}", datasetId, documentId, response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow文档信息异常: datasetId={}, documentId={}", datasetId, documentId, e);
        }
        return null;
    }

    public boolean enableDocument(String datasetId, String documentId) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/documents";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("document_ids", Collections.singletonList(documentId));
        body.put("status", "1");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("RAGFlow启用文档成功: datasetId={}, documentId={}", datasetId, documentId);
                    return true;
                }
            }
            log.error("RAGFlow启用文档失败: datasetId={}, documentId={}, response={}", datasetId, documentId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("RAGFlow启用文档异常: datasetId={}, documentId={}", datasetId, documentId, e);
            return false;
        }
    }

}
