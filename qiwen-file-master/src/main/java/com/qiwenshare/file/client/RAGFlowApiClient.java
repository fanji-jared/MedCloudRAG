package com.qiwenshare.file.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
@Component
public class RAGFlowApiClient {

    @Value("${ragflow.api.url}")
    private String ragflowUrl;

    @Value("${ragflow.api.key}")
    private String ragflowApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String uploadDocument(String kbId, String fileName, InputStream inputStream) {
        String url = ragflowUrl + "/v1/document/upload";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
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
        String url = ragflowUrl + "/v1/document/run";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("doc_ids", Collections.singletonList(documentId));
        body.put("run", 1);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            log.info("触发RAGFlow文档解析: kbId={}, documentId={}, response={}", kbId, documentId, response.getBody());
        } catch (Exception e) {
            log.error("触发RAGFlow文档解析异常: kbId={}, documentId={}", kbId, documentId, e);
        }
    }

    public void deleteDocument(String kbId, String documentId) {
        String url = ragflowUrl + "/v1/document/delete";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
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
        String url = ragflowUrl + "/v1/document/list?kb_id=" + kbId;

        HttpHeaders headers = new HttpHeaders();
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
        String url = ragflowUrl + "/v1/kb/create";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (ragflowApiKey != null && !ragflowApiKey.isEmpty()) {
            headers.setBearerAuth(ragflowApiKey);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                if (jsonResponse.getInteger("code") == 0) {
                    JSONObject data = jsonResponse.getJSONObject("data");
                    String kbId = data.getString("kb_id");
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

    public void chat(String kbId, String question, Consumer<String> chunkConsumer) {
        String url = ragflowUrl + "/v1/chat/completion";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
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
}
