package com.qiwenshare.file.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.qiwenshare.file.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;

import java.io.InputStream;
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

    private final RestTemplate restTemplate = new RestTemplate();
    private final StringRedisTemplate redisTemplate;

    public RAGFlowApiClient(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String getRagflowUrl() {
        String url = systemConfigService.getConfigValue("ragflow", "url");
        return (url != null && !url.isEmpty()) ? url : DEFAULT_RAGFLOW_URL;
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

    public JSONObject syncDocumentsBatch(String kbId, List<Map<String, Object>> documents) {
        String url = getRagflowUrl() + "/api/v1/document/sync/batch";

        Map<String, Object> body = new HashMap<>();
        body.put("kb_id", kbId);
        body.put("documents", documents);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return JSON.parseObject(response.getBody());
            }
        } catch (Exception e) {
            log.error("批量同步文档到RAGFlow异常: kbId={}", kbId, e);
        }
        return null;
    }

    public boolean updateSyncedDocument(String docId, String name, Map<String, Object> metadata) {
        String url = getRagflowUrl() + "/api/v1/document/sync/" + docId;

        Map<String, Object> body = new HashMap<>();
        if (name != null) {
            body.put("name", name);
        }
        if (metadata != null) {
            body.put("metadata", metadata);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("更新同步文档成功: docId={}", docId);
                    return true;
                }
            }
            log.error("更新同步文档失败: docId={}, response={}", docId, response.getBody());
            return false;
        } catch (Exception e) {
            log.error("更新同步文档异常: docId={}", docId, e);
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

    public JSONObject getSyncStatus(String docId) {
        String url = getRagflowUrl() + "/api/v1/document/sync/status/" + docId;

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    return jsonResponse.getJSONObject("data");
                }
            }
        } catch (Exception e) {
            log.error("获取同步状态异常: docId={}", docId, e);
        }
        return null;
    }

    public String generateSummary(String docId, String minioPath, String fileType, int maxLength) {
        String url = getRagflowUrl() + "/api/v1/summary";

        String ragflowPath = convertToRagflowPath(minioPath);
        String minioUrl = "minio://" + getMinioBucket() + "/" + ragflowPath;

        Map<String, Object> body = new HashMap<>();
        body.put("doc_id", docId);
        body.put("file_url", minioUrl);
        body.put("file_type", fileType);
        body.put("max_length", maxLength);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    if (data != null) {
                        return data.getString("summary");
                    }
                }
            }
        } catch (Exception e) {
            log.error("生成摘要异常: docId={}", docId, e);
        }
        return null;
    }

    public JSONObject generateNamingSuggestion(String originalName, String fileType, Map<String, Object> metadata, String summary) {
        String url = getRagflowUrl() + "/api/v1/naming_suggest";

        Map<String, Object> body = new HashMap<>();
        body.put("original_name", originalName);
        body.put("file_type", fileType);
        body.put("metadata", metadata != null ? metadata : Collections.emptyMap());
        if (summary != null) {
            body.put("summary", summary);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    return jsonResponse.getJSONObject("data");
                }
            }
        } catch (Exception e) {
            log.error("生成命名建议异常: originalName={}", originalName, e);
        }
        return null;
    }

    public String uploadDocument(String kbId, String fileName, InputStream inputStream) {
        String url = getRagflowUrl() + "/api/v1/document/upload";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("kb_id", kbId);
        body.add("file", new InputStreamResource(inputStream) {
            @Override
            public String getFilename() {
                return fileName;
            }
        });

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray data = jsonResponse.getJSONArray("data");
                    if (data != null && !data.isEmpty()) {
                        String documentId = data.getJSONObject(0).getString("id");
                        log.info("上传文档到RAGFlow成功: kbId={}, documentId={}", kbId, documentId);
                        return documentId;
                    }
                }
            }
            
            log.error("上传文档到RAGFlow失败: kbId={}, response={}", kbId, response.getBody());
            throw new RuntimeException("上传文档到RAGFlow失败: " + response.getBody());
            
        } catch (Exception e) {
            log.error("上传文档到RAGFlow异常: kbId={}", kbId, e);
            throw new RuntimeException("上传文档到RAGFlow异常: " + e.getMessage(), e);
        }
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

    public void deleteDocument(String kbId, String documentId) {
        String url = getRagflowUrl() + "/api/v1/document/delete";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("doc_ids", Collections.singletonList(documentId));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            log.info("从RAGFlow删除文档: kbId={}, documentId={}, response={}", kbId, documentId, response.getBody());
        } catch (Exception e) {
            log.error("从RAGFlow删除文档异常: kbId={}, documentId={}", kbId, documentId, e);
        }
    }

    public JSONObject getDocumentStatus(String kbId, String documentId) {
        String url = getRagflowUrl() + "/api/v1/document/list?kb_id=" + kbId;

        HttpHeaders headers = new HttpHeaders();
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray data = jsonResponse.getJSONArray("data");
                    if (data != null) {
                        for (int i = 0; i < data.size(); i++) {
                            JSONObject doc = data.getJSONObject(i);
                            if (documentId.equals(doc.getString("id"))) {
                                return doc;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取RAGFlow文档状态异常: kbId={}, documentId={}", kbId, documentId, e);
        }
        return null;
    }

    public String createKnowledgeBase(String name) {
        return createKnowledgeBase(name, null, null, null);
    }

    public String createKnowledgeBase(String name, String embeddingModel, String chunkMethod, Map<String, Object> parserConfig) {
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

    public JSONArray listDatasets(int page, int pageSize) {
        String url = getRagflowUrl() + "/api/v1/datasets?page=" + page + "&page_size=" + pageSize;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    return jsonResponse.getJSONArray("data");
                }
            }
            log.error("获取RAGFlow知识库列表失败: response={}", response.getBody());
            return null;
        } catch (Exception e) {
            log.error("获取RAGFlow知识库列表异常", e);
            return null;
        }
    }

    public JSONObject getDataset(String datasetId) {
        String url = getRagflowUrl() + "/api/v1/datasets?id=" + datasetId;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray data = jsonResponse.getJSONArray("data");
                    if (data != null && !data.isEmpty()) {
                        return data.getJSONObject(0);
                    }
                }
            }
            log.error("获取RAGFlow知识库详情失败: datasetId={}, response={}", datasetId, response.getBody());
            return null;
        } catch (Exception e) {
            log.error("获取RAGFlow知识库详情异常: datasetId={}", datasetId, e);
            return null;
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

    public void chat(String kbId, String question, Consumer<String> chunkConsumer) {
        String url = getRagflowUrl() + "/api/v1/chat/completion";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("kb_id", kbId);
        body.put("question", question);
        body.put("stream", true);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String responseBody = response.getBody();
                String[] lines = responseBody.split("\n");
                for (String line : lines) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);
                        if (!"[DONE]".equals(data)) {
                            JSONObject chunk = JSON.parseObject(data);
                            if (chunk.containsKey("answer")) {
                                String answer = chunk.getString("answer");
                                chunkConsumer.accept(answer);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("RAGFlow聊天请求异常: kbId={}, question={}", kbId, question, e);
            throw new RuntimeException("RAGFlow聊天请求异常: " + e.getMessage(), e);
        }
    }

    public String chatSync(String kbId, String question) {
        StringBuilder result = new StringBuilder();
        chat(kbId, question, result::append);
        return result.toString();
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
    
    public void refreshRootFolderCache() {
        try {
            redisTemplate.delete(REDIS_KEY_ROOT_FOLDER_ID);
            log.info("RAGFlow根目录Redis缓存已清除");
        } catch (Exception e) {
            log.warn("清除Redis缓存失败: {}", e.getMessage());
        }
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

    public JSONObject uploadFileToRagflow(String parentId, InputStream inputStream, String fileName) {
        String url = getRagflowUrl() + "/api/v1/file/upload";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        String ragflowApiKey = getRagflowApiKey();
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }
        
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("parent_id", parentId);
        body.add("file", new InputStreamResource(inputStream) {
            @Override
            public String getFilename() {
                return fileName;
            }
        });
        
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONArray data = jsonResponse.getJSONArray("data");
                    if (data != null && !data.isEmpty()) {
                        log.info("上传文件到RAGFlow成功: fileName={}, parentId={}", fileName, parentId);
                        return data.getJSONObject(0);
                    }
                }
            }
            log.error("上传文件到RAGFlow失败: fileName={}, response={}", fileName, response.getBody());
        } catch (Exception e) {
            log.error("上传文件到RAGFlow异常: fileName={}, parentId={}", fileName, parentId, e);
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

    public JSONObject getMyLlmList() {
        String url = getRagflowUrl() + "/api/v1/llm/my_llms";
        
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("获取我的RAGFlow模型列表成功");
                    return jsonResponse;
                }
            }
            log.error("获取我的RAGFlow模型列表失败: response={}", response.getBody());
        } catch (Exception e) {
            log.error("获取我的RAGFlow模型列表异常", e);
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

    public boolean stopParsing(String datasetId, List<String> documentIds) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/chunks";

        Map<String, Object> body = new HashMap<>();
        body.put("document_ids", documentIds);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("停止RAGFlow文档解析成功: datasetId={}, docIds={}", datasetId, documentIds);
                    return true;
                }
            }
            log.error("停止RAGFlow文档解析失败: datasetId={}, response={}", datasetId, response.getBody());
        } catch (Exception e) {
            log.error("停止RAGFlow文档解析异常: datasetId={}", datasetId, e);
        }
        return false;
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

    public JSONObject listDocumentsWithStatus(String datasetId, int page, int pageSize, String runStatus) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/documents?page=" + page + "&page_size=" + pageSize;
        if (runStatus != null && !runStatus.isEmpty()) {
            url += "&run=" + runStatus;
        }

        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    return jsonResponse;
                }
            }
            log.error("获取RAGFlow文档列表失败: datasetId={}, response={}", datasetId, response.getBody());
        } catch (Exception e) {
            log.error("获取RAGFlow文档列表异常: datasetId={}", datasetId, e);
        }
        return null;
    }

    public boolean setDocumentEnabled(String datasetId, String documentId, boolean enabled) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/documents/" + documentId;

        Map<String, Object> body = new HashMap<>();
        body.put("enabled", enabled ? 1 : 0);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("设置RAGFlow文档启用状态成功: datasetId={}, documentId={}, enabled={}", datasetId, documentId, enabled);
                    return true;
                }
            }
            log.error("设置RAGFlow文档启用状态失败: datasetId={}, documentId={}, response={}", datasetId, documentId, response.getBody());
        } catch (Exception e) {
            log.error("设置RAGFlow文档启用状态异常: datasetId={}, documentId={}", datasetId, documentId, e);
        }
        return false;
    }

    public boolean deleteDocuments(String datasetId, List<String> documentIds) {
        String url = getRagflowUrl() + "/api/v1/datasets/" + datasetId + "/documents";

        Map<String, Object> body = new HashMap<>();
        body.put("ids", documentIds);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, createHeaders());

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    log.info("删除RAGFlow文档成功: datasetId={}, docIds={}", datasetId, documentIds);
                    return true;
                }
            }
            log.error("删除RAGFlow文档失败: datasetId={}, response={}", datasetId, response.getBody());
        } catch (Exception e) {
            log.error("删除RAGFlow文档异常: datasetId={}", datasetId, e);
        }
        return false;
    }
}
