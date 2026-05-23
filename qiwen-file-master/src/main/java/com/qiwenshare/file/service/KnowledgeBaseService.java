package com.qiwenshare.file.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.domain.FileBean;
import com.qiwenshare.file.domain.KbFileAssociation;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.domain.UserFile;
import com.qiwenshare.file.mapper.FileMapper;
import com.qiwenshare.file.mapper.KbFileAssociationMapper;
import com.qiwenshare.file.mapper.KnowledgeBaseMapper;
import com.qiwenshare.file.mapper.UserFileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class KnowledgeBaseService extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> {

    @Resource
    private RAGFlowApiClient ragflowApiClient;

    @Resource
    private KbFileAssociationMapper kbFileAssociationMapper;

    @Resource
    private UserFileMapper userFileMapper;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private UnifiedStorageService unifiedStorageService;

    @Resource
    private SystemConfigService systemConfigService;

    public List<KnowledgeBase> listByUserId(String userId) {
        List<KnowledgeBase> userKbs = baseMapper.selectByUserId(userId);
        List<KnowledgeBase> publicKbs = baseMapper.selectPublicKnowledgeBases();

        for (KnowledgeBase publicKb : publicKbs) {
            boolean alreadyIncluded = false;
            for (KnowledgeBase userKb : userKbs) {
                if (userKb.getKbId().equals(publicKb.getKbId())) {
                    alreadyIncluded = true;
                    break;
                }
            }
            if (!alreadyIncluded) {
                userKbs.add(publicKb);
            }
        }

        return userKbs;
    }

    @Transactional
    public KnowledgeBase createKnowledgeBase(KnowledgeBase kb) {
        if (kb.getKbId() == null || kb.getKbId().isEmpty()) {
            kb.setKbId(UUID.randomUUID().toString().replace("-", ""));
        }
        kb.setStatus("ready");
        kb.setVisibility(kb.getVisibility() != null ? kb.getVisibility() : "private");
        kb.setParseMode(kb.getParseMode() != null ? kb.getParseMode() : "naive");
        kb.setCreateTime(DateUtil.getCurrentTime());
        kb.setUpdateTime(DateUtil.getCurrentTime());

        if (kb.getEmbeddingModel() == null || kb.getEmbeddingModel().isEmpty()) {
            String defaultEmbeddingModel = systemConfigService.getConfigValue("ragflow", "default_embedding_model");
            if (defaultEmbeddingModel == null || defaultEmbeddingModel.isEmpty()) {
                throw new RuntimeException("请管理员先在系统配置中设置默认嵌入模型");
            }
            kb.setEmbeddingModel(defaultEmbeddingModel);
        }

        if (kb.getChunkSize() == null || kb.getChunkSize() <= 0) {
            String defaultChunkSize = systemConfigService.getConfigValue("ragflow", "default_chunk_size");
            kb.setChunkSize(defaultChunkSize != null && !defaultChunkSize.isEmpty() ? Integer.parseInt(defaultChunkSize) : 512);
        }

        if (kb.getTopK() == null || kb.getTopK() <= 0) {
            String defaultTopK = systemConfigService.getConfigValue("ragflow", "default_top_k");
            kb.setTopK(defaultTopK != null && !defaultTopK.isEmpty() ? Integer.parseInt(defaultTopK) : 5);
        }

        if (kb.getPromptTemplate() == null || kb.getPromptTemplate().isEmpty()) {
            String defaultPromptTemplate = systemConfigService.getConfigValue("ragflow", "default_prompt_template");
            kb.setPromptTemplate(defaultPromptTemplate != null && !defaultPromptTemplate.isEmpty() ? defaultPromptTemplate : "你是基于Spring Boot+检索增强生成（RAG）技术的智能医疗网盘系统的AI助手。你的职责是基于检索到的医疗知识库内容，为医护人员和患者提供准确、专业的医疗信息咨询服务。\n\n请严格基于以下检索到的知识内容回答用户的问题。如果知识内容中没有相关信息，请如实告知用户，不要编造或推测医疗信息。\n\n检索到的知识内容：\n{knowledge}\n\n用户问题：{question}\n\n回答要求：\n1. 优先引用知识库中的原文内容\n2. 对于医学专业术语，请同时提供通俗解释\n3. 如果涉及用药、诊断等关键医疗信息，请提醒用户咨询专业医生\n4. 回答应当条理清晰，必要时使用编号列表");
        }

        if (kb.getLlmModel() == null || kb.getLlmModel().isEmpty()) {
            String defaultLlmModel = systemConfigService.getConfigValue("ragflow", "default_llm_model");
            if (defaultLlmModel != null && !defaultLlmModel.isEmpty()) {
                kb.setLlmModel(defaultLlmModel);
            }
        }

        Map<String, Object> parserConfig = buildParserConfig(kb);
        String ragflowDatasetId = ragflowApiClient.createKnowledgeBase(
            kb.getName(),
            kb.getEmbeddingModel(),
            kb.getParseMode(),
            parserConfig
        );
        
        if (ragflowDatasetId == null || ragflowDatasetId.isEmpty()) {
            throw new RuntimeException("创建RAGFlow知识库失败: 返回的datasetId为空");
        }
        
        kb.setRagflowDatasetId(ragflowDatasetId);
        
        try {
            String ragflowChatId = ragflowApiClient.createChatAssistant(
                kb.getName(),
                ragflowDatasetId,
                kb.getLlmModel(),
                kb.getPromptTemplate()
            );

            if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                kb.setRagflowChatId(ragflowChatId);
                log.info("创建RAGFlow Chat Assistant成功: kbId={}, chatId={}, assistantName={}", kb.getKbId(), ragflowChatId, kb.getName());
            } else {
                kb.setStatus("partial");
                log.warn("创建RAGFlow Chat Assistant返回空ID，知识库状态设为partial: kbId={}", kb.getKbId());
            }
        } catch (Exception e) {
            kb.setStatus("partial");
            log.warn("创建RAGFlow Chat Assistant失败，知识库状态设为partial: kbId={}, error={}", kb.getKbId(), e.getMessage());
        }
        
        save(kb);
        
        log.info("创建知识库成功: kbId={}, ragflowDatasetId={}, ragflowChatId={}, embeddingModel={}", 
            kb.getKbId(), ragflowDatasetId, kb.getRagflowChatId(), kb.getEmbeddingModel());
        
        return kb;
    }

    private Map<String, Object> buildParserConfig(KnowledgeBase kb) {
        Map<String, Object> parserConfig = new HashMap<>();
        if (kb.getChunkSize() != null && kb.getChunkSize() > 0) {
            parserConfig.put("chunk_token_num", kb.getChunkSize());
        }
        if (kb.getParserConfig() != null && !kb.getParserConfig().isEmpty()) {
            try {
                Map<String, Object> savedConfig = com.alibaba.fastjson2.JSON.parseObject(kb.getParserConfig(), Map.class);
                if (savedConfig != null) {
                    parserConfig.putAll(savedConfig);
                }
            } catch (Exception e) {
                log.warn("解析parser_config失败: kbId={}", kb.getKbId(), e);
            }
        }
        return parserConfig;
    }

    @Transactional
    public KnowledgeBase updateKnowledgeBase(String kbId, KnowledgeBase updates) {
        KnowledgeBase existing = getById(kbId);
        if (existing == null) {
            throw new RuntimeException("知识库不存在: " + kbId);
        }

        boolean needSyncToRagflow = false;
        Map<String, Object> ragflowUpdates = new HashMap<>();

        if (updates.getName() != null && !updates.getName().equals(existing.getName())) {
            existing.setName(updates.getName());
            ragflowUpdates.put("name", updates.getName());
            needSyncToRagflow = true;
        }
        if (updates.getDescription() != null) {
            existing.setDescription(updates.getDescription());
        }
        if (updates.getVisibility() != null && !updates.getVisibility().equals(existing.getVisibility())) {
            existing.setVisibility(updates.getVisibility());
        }
        if (updates.getParseMode() != null && !updates.getParseMode().equals(existing.getParseMode())) {
            existing.setParseMode(updates.getParseMode());
            ragflowUpdates.put("chunk_method", updates.getParseMode());
            needSyncToRagflow = true;
        }
        if (updates.getEmbeddingModel() != null && !updates.getEmbeddingModel().equals(existing.getEmbeddingModel())) {
            existing.setEmbeddingModel(updates.getEmbeddingModel());
            ragflowUpdates.put("embedding_model", updates.getEmbeddingModel());
            needSyncToRagflow = true;
        }
        if (updates.getLlmModel() != null) {
            existing.setLlmModel(updates.getLlmModel());
        }
        if (updates.getTopK() != null) {
            existing.setTopK(updates.getTopK());
        }
        if (updates.getChunkSize() != null && !updates.getChunkSize().equals(existing.getChunkSize())) {
            existing.setChunkSize(updates.getChunkSize());
            needSyncToRagflow = true;
        }
        if (updates.getPromptTemplate() != null && !updates.getPromptTemplate().equals(existing.getPromptTemplate())) {
            existing.setPromptTemplate(updates.getPromptTemplate());
        }
        if (updates.getParserConfig() != null && !updates.getParserConfig().equals(existing.getParserConfig())) {
            existing.setParserConfig(updates.getParserConfig());
            needSyncToRagflow = true;
        }

        if (needSyncToRagflow && existing.getRagflowDatasetId() != null) {
            Map<String, Object> parserConfig = buildParserConfig(existing);
            if (!parserConfig.isEmpty()) {
                ragflowUpdates.put("parser_config", parserConfig);
            }
            
            try {
                boolean success = ragflowApiClient.updateDataset(existing.getRagflowDatasetId(), ragflowUpdates);
                if (success) {
                    log.info("同步更新RAGFlow知识库成功: kbId={}, ragflowDatasetId={}", kbId, existing.getRagflowDatasetId());
                } else {
                    log.warn("同步更新RAGFlow知识库失败: kbId={}, ragflowDatasetId={}", kbId, existing.getRagflowDatasetId());
                }
            } catch (Exception e) {
                log.error("同步更新RAGFlow知识库异常: kbId={}", kbId, e);
            }
        }

        boolean needUpdateChatAssistant = false;
        Map<String, Object> chatUpdates = new HashMap<>();
        
        if (updates.getLlmModel() != null && !updates.getLlmModel().equals(existing.getLlmModel())) {
            Map<String, Object> llm = new HashMap<>();
            llm.put("model_name", updates.getLlmModel());
            llm.put("model_type", "chat");
            chatUpdates.put("llm", llm);
            needUpdateChatAssistant = true;
        }
        
        if (updates.getPromptTemplate() != null && !updates.getPromptTemplate().equals(existing.getPromptTemplate())) {
            Map<String, Object> prompt = new HashMap<>();
            String systemPrompt = updates.getPromptTemplate();
            if (systemPrompt == null || systemPrompt.isEmpty() || !systemPrompt.contains("{knowledge}")) {
                String defaultPromptTemplate = systemConfigService.getConfigValue("ragflow", "default_prompt_template");
                if (defaultPromptTemplate != null && !defaultPromptTemplate.isEmpty() && defaultPromptTemplate.contains("{knowledge}")) {
                    systemPrompt = defaultPromptTemplate;
                } else {
                    systemPrompt = "你是基于Spring Boot+检索增强生成（RAG）技术的智能医疗网盘系统的AI助手。你的职责是基于检索到的医疗知识库内容，为医护人员和患者提供准确、专业的医疗信息咨询服务。\n\n" +
                        "请严格基于以下检索到的知识内容回答用户的问题。如果知识内容中没有相关信息，请如实告知用户，不要编造或推测医疗信息。\n\n" +
                        "检索到的知识内容：\n{knowledge}\n\n用户问题：{question}\n\n回答要求：\n" +
                        "1. 优先引用知识库中的原文内容\n" +
                        "2. 对于医学专业术语，请同时提供通俗解释\n" +
                        "3. 如果涉及用药、诊断等关键医疗信息，请提醒用户咨询专业医生\n" +
                        "4. 回答应当条理清晰，必要时使用编号列表";
                }
            }
            prompt.put("system", systemPrompt);
            chatUpdates.put("prompt", prompt);
            needUpdateChatAssistant = true;
        }
        
        if (updates.getName() != null && !updates.getName().equals(existing.getName())) {
            chatUpdates.put("name", updates.getName());
            needUpdateChatAssistant = true;
        }

        if (updates.getChatConfig() != null && !updates.getChatConfig().equals(existing.getChatConfig())) {
            existing.setChatConfig(updates.getChatConfig());
            try {
                Map<String, Object> chatConfigMap = com.alibaba.fastjson2.JSON.parseObject(updates.getChatConfig(), Map.class);
                if (chatConfigMap != null) {
                    if (chatConfigMap.containsKey("top_n")) {
                        chatUpdates.put("top_n", chatConfigMap.get("top_n"));
                        needUpdateChatAssistant = true;
                    }
                    if (chatConfigMap.containsKey("top_k")) {
                        chatUpdates.put("top_k", chatConfigMap.get("top_k"));
                        needUpdateChatAssistant = true;
                    }
                    if (chatConfigMap.containsKey("similarity_threshold")) {
                        chatUpdates.put("similarity_threshold", chatConfigMap.get("similarity_threshold"));
                        needUpdateChatAssistant = true;
                    }
                    if (chatConfigMap.containsKey("vector_similarity_weight")) {
                        chatUpdates.put("vector_similarity_weight", chatConfigMap.get("vector_similarity_weight"));
                        needUpdateChatAssistant = true;
                    }
                    if (chatConfigMap.containsKey("description")) {
                        chatUpdates.put("description", chatConfigMap.get("description"));
                        needUpdateChatAssistant = true;
                    }
                    Map<String, Object> promptUpdates = null;
                    if (chatConfigMap.containsKey("opener")) {
                        if (promptUpdates == null) promptUpdates = new HashMap<>();
                        promptUpdates.put("prologue", chatConfigMap.get("opener"));
                    }
                    if (chatConfigMap.containsKey("empty_response")) {
                        if (promptUpdates == null) promptUpdates = new HashMap<>();
                        promptUpdates.put("empty_response", chatConfigMap.get("empty_response"));
                    }
                    if (promptUpdates != null) {
                        String effectiveSystemPrompt = existing.getPromptTemplate();
                        if (effectiveSystemPrompt == null || effectiveSystemPrompt.isEmpty() || !effectiveSystemPrompt.contains("{knowledge}")) {
                            effectiveSystemPrompt = ragflowApiClient.getChineseDefaultSystemPrompt();
                        }
                        promptUpdates.put("prompt", effectiveSystemPrompt);
                        Map<String, Object> existingPrompt = (Map<String, Object>) chatUpdates.get("prompt");
                        if (existingPrompt != null) {
                            existingPrompt.putAll(promptUpdates);
                        } else {
                            chatUpdates.put("prompt", promptUpdates);
                        }
                        needUpdateChatAssistant = true;
                    }
                }
            } catch (Exception e) {
                log.warn("解析chat_config失败，跳过检索参数同步: kbId={}", kbId, e);
            }
        }
        
        if (needUpdateChatAssistant && existing.getRagflowChatId() != null) {
            if (existing.getRagflowDatasetId() != null && !existing.getRagflowDatasetId().isEmpty()) {
                chatUpdates.put("dataset_ids", Collections.singletonList(existing.getRagflowDatasetId()));
            }
            try {
                boolean success = ragflowApiClient.updateChatAssistant(existing.getRagflowChatId(), chatUpdates);
                if (success) {
                    log.info("同步更新RAGFlow Chat Assistant成功: kbId={}, chatId={}", kbId, existing.getRagflowChatId());
                } else {
                    log.warn("同步更新RAGFlow Chat Assistant失败: kbId={}, chatId={}", kbId, existing.getRagflowChatId());
                }
            } catch (Exception e) {
                log.error("同步更新RAGFlow Chat Assistant异常: kbId={}", kbId, e);
            }
        }

        existing.setUpdateTime(DateUtil.getCurrentTime());
        updateById(existing);

        return existing;
    }

    @Transactional
    public void deleteKnowledgeBase(String kbId) {
        KnowledgeBase kb = getById(kbId);
        if (kb != null) {
            if (kb.getRagflowChatId() != null) {
                try {
                    boolean deleted = ragflowApiClient.deleteChatAssistant(kb.getRagflowChatId());
                    if (deleted) {
                        log.info("删除RAGFlow Chat Assistant成功: kbId={}, chatId={}", kbId, kb.getRagflowChatId());
                    } else {
                        log.warn("删除RAGFlow Chat Assistant返回失败: kbId={}, chatId={}", kbId, kb.getRagflowChatId());
                    }
                } catch (Exception e) {
                    log.error("删除RAGFlow Chat Assistant异常: {}", e.getMessage(), e);
                }
            }
            
            if (kb.getRagflowDatasetId() != null) {
                try {
                    boolean deleted = ragflowApiClient.deleteDataset(kb.getRagflowDatasetId());
                    if (deleted) {
                        log.info("删除RAGFlow知识库成功: kbId={}, ragflowDatasetId={}", kbId, kb.getRagflowDatasetId());
                    } else {
                        log.warn("删除RAGFlow知识库返回失败: kbId={}, ragflowDatasetId={}", kbId, kb.getRagflowDatasetId());
                    }
                } catch (Exception e) {
                    log.error("删除RAGFlow知识库异常: {}", e.getMessage(), e);
                }
            }
        }
        
        kbFileAssociationMapper.deleteByKbId(kbId);
        
        removeById(kbId);
    }

    @Transactional
    public void associateFiles(String kbId, List<String> userFileIds) {
        KnowledgeBase kb = getById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + kbId);
        }

        if (kb.getRagflowDatasetId() == null || kb.getRagflowDatasetId().isEmpty()) {
            log.warn("知识库未关联RAGFlow数据集，跳过同步: kbId={}", kbId);
            return;
        }

        for (String userFileId : userFileIds) {
            KbFileAssociation existing = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
            if (existing != null) {
                log.warn("文件已关联到知识库: userFileId={}, kbId={}", userFileId, kbId);
                continue;
            }

            KbFileAssociation association = new KbFileAssociation();
            association.setKbId(kbId);
            association.setUserFileId(userFileId);
            association.setStatus("pending");
            association.setCreateTime(DateUtil.getCurrentTime());
            association.setUpdateTime(DateUtil.getCurrentTime());
            kbFileAssociationMapper.insert(association);

            try {
                UserFile userFile = userFileMapper.selectById(userFileId);
                if (userFile == null) {
                    throw new RuntimeException("用户文件不存在: " + userFileId);
                }

                FileBean fileBean = fileMapper.selectById(userFile.getFileId());
                if (fileBean == null) {
                    throw new RuntimeException("物理文件不存在: " + userFile.getFileId());
                }

                String minioPath = fileBean.getFileUrl();
                String fileName = userFile.getFileName() + "." + userFile.getExtendName();
                long fileSize = fileBean.getFileSize();
                String fileType = userFile.getExtendName();
                String docId = UUID.randomUUID().toString().replace("-", "");

                Map<String, Object> metadata = new HashMap<>();
                metadata.put("user_file_id", userFileId);
                metadata.put("original_file_name", fileName);
                metadata.put("upload_time", userFile.getUploadTime());

                boolean syncSuccess = ragflowApiClient.syncDocument(
                    docId,
                    kb.getRagflowDatasetId(),
                    fileName,
                    minioPath,
                    fileSize,
                    fileType,
                    metadata
                );

                if (syncSuccess) {
                    association.setStatus("pending");
                    association.setEnabled(false);
                    association.setProgress(0);
                    association.setRagflowDocumentId(docId);
                    association.setSyncTime(DateUtil.getCurrentTime());
                    kbFileAssociationMapper.updateById(association);

                    log.info("文件同步成功，等待手动触发解析：userFileId={}, docId={}, minioPath={}", userFileId, docId, minioPath);
                } else {
                    throw new RuntimeException("RAGFlow同步返回失败");
                }
            } catch (Exception e) {
                log.error("文件同步失败: userFileId={}, kbId={}", userFileId, kbId, e);
                association.setStatus("failed");
                association.setErrorMessage(e.getMessage());
                association.setUpdateTime(DateUtil.getCurrentTime());
                kbFileAssociationMapper.updateById(association);
            }
        }

        kb.setUpdateTime(DateUtil.getCurrentTime());
        updateById(kb);
    }

    @Transactional
    public void removeFileAssociation(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association != null) {
            KnowledgeBase kb = getById(kbId);
            if (kb != null && association.getRagflowDocumentId() != null) {
                try {
                    ragflowApiClient.deleteSyncedDocument(association.getRagflowDocumentId());
                    log.info("从RAGFlow删除文档成功: docId={}", association.getRagflowDocumentId());
                } catch (Exception e) {
                    log.error("从RAGFlow删除文档失败: {}", e.getMessage(), e);
                }
            }

            UserFile userFile = userFileMapper.selectById(userFileId);
            Long fileSize = 0L;
            if (userFile != null && userFile.getFileId() != null) {
                FileBean fileBean = fileMapper.selectById(userFile.getFileId());
                if (fileBean != null) {
                    fileSize = fileBean.getFileSize();
                }
            }
            
            kbFileAssociationMapper.deleteById(association.getAssociationId());
        }
    }

    public List<KbFileAssociation> getFilesByKbId(String kbId) {
        List<KbFileAssociation> associations = kbFileAssociationMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<KbFileAssociation>()
                .eq(KbFileAssociation::getKbId, kbId)
        );

        // 填充文件名和文件大小
        for (KbFileAssociation assoc : associations) {
            UserFile userFile = userFileMapper.selectById(assoc.getUserFileId());
            if (userFile != null) {
                assoc.setFileName(userFile.getFileName());
                if (userFile.getFileId() != null) {
                    FileBean fileBean = fileMapper.selectById(userFile.getFileId());
                    if (fileBean != null) {
                        assoc.setFileSize(String.valueOf(fileBean.getFileSize()));
                    }
                }
            }
        }

        return associations;
    }

    public KbFileAssociation getFileStatus(String kbId, String userFileId) {
        return kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
    }

    public Map<String, Object> getFileDetail(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association == null) {
            return null;
        }

        KnowledgeBase kb = getById(kbId);
        UserFile userFile = userFileMapper.selectById(userFileId);
        
        Map<String, Object> detail = new HashMap<>();
        
        detail.put("associationId", association.getAssociationId());
        detail.put("kbId", kbId);
        detail.put("userFileId", userFileId);
        detail.put("status", association.getStatus());
        detail.put("enabled", association.getEnabled() != null ? association.getEnabled() : true);
        detail.put("progress", association.getProgress() != null ? association.getProgress() : 0);
        detail.put("chunkCount", association.getChunkCount());
        detail.put("indexedTime", association.getIndexedTime());
        detail.put("createTime", association.getCreateTime());
        detail.put("syncTime", association.getSyncTime());
        detail.put("errorMessage", association.getErrorMessage());
        detail.put("ragflowDocumentId", association.getRagflowDocumentId());
        
        if (userFile != null) {
            detail.put("fileName", userFile.getFileName());
            detail.put("extendName", userFile.getExtendName());
            if (userFile.getFileId() != null) {
                FileBean fileBean = fileMapper.selectById(userFile.getFileId());
                if (fileBean != null) {
                    detail.put("fileSize", fileBean.getFileSize());
                    detail.put("fileSizeFormat", formatFileSize(fileBean.getFileSize()));
                }
            }
        }
        
        if (kb != null) {
            Map<String, Object> parseConfig = new HashMap<>();
            parseConfig.put("parseMode", kb.getParseMode());
            parseConfig.put("chunkSize", kb.getChunkSize());
            parseConfig.put("promptTemplate", kb.getPromptTemplate());
            parseConfig.put("embeddingModel", kb.getEmbeddingModel());
            detail.put("parseConfig", parseConfig);
        }
        
        return detail;
    }

    private String formatFileSize(Long size) {
        if (size == null || size < 0) {
            return "未知";
        }
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }

    @Transactional
    public void enableFile(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association != null) {
            try {
                KnowledgeBase kb = getById(kbId);
                if (kb != null && kb.getRagflowDatasetId() != null && association.getRagflowDocumentId() != null) {
                    ragflowApiClient.enableDocument(kb.getRagflowDatasetId(), association.getRagflowDocumentId());
                }
            } catch (Exception e) {
                log.error("RAGFlow启用文档失败，继续更新本地状态: kbId={}, userFileId={}", kbId, userFileId, e);
            }
            association.setEnabled(true);
            association.setUpdateTime(DateUtil.getCurrentTime());
            kbFileAssociationMapper.updateById(association);
            log.info("启用文件成功: kbId={}, userFileId={}", kbId, userFileId);
        }
    }

    @Transactional
    public void disableFile(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association != null) {
            association.setEnabled(false);
            association.setUpdateTime(DateUtil.getCurrentTime());
            kbFileAssociationMapper.updateById(association);
            log.info("禁用文件成功: kbId={}, userFileId={}", kbId, userFileId);
        }
    }

    @Transactional
    public void parseFile(String kbId, String userFileId) {
        KnowledgeBase kb = getById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + kbId);
        }

        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association == null) {
            throw new RuntimeException("文件未关联到知识库");
        }

        if (kb.getRagflowDatasetId() == null || kb.getRagflowDatasetId().isEmpty()) {
            throw new RuntimeException("知识库未关联RAGFlow数据集");
        }

        association.setStatus("parsing");
        association.setProgress(0);
        association.setUpdateTime(DateUtil.getCurrentTime());
        kbFileAssociationMapper.updateById(association);

        try {
            if (association.getRagflowDocumentId() != null) {
                ragflowApiClient.runParsing(kb.getRagflowDatasetId(), association.getRagflowDocumentId());
                log.info("触发文件解析成功: kbId={}, userFileId={}, docId={}", kbId, userFileId, association.getRagflowDocumentId());
            } else {
                UserFile userFile = userFileMapper.selectById(userFileId);
                if (userFile == null) {
                    throw new RuntimeException("用户文件不存在: " + userFileId);
                }

                FileBean fileBean = fileMapper.selectById(userFile.getFileId());
                if (fileBean == null) {
                    throw new RuntimeException("物理文件不存在: " + userFile.getFileId());
                }

                String minioPath = fileBean.getFileUrl();
                String fileName = userFile.getFileName() + "." + userFile.getExtendName();
                long fileSize = fileBean.getFileSize();
                String fileType = userFile.getExtendName();
                String docId = UUID.randomUUID().toString().replace("-", "").replace("-", "");

                Map<String, Object> metadata = new HashMap<>();
                metadata.put("user_file_id", userFileId);
                metadata.put("original_file_name", fileName);
                metadata.put("upload_time", userFile.getUploadTime());

                boolean syncSuccess = ragflowApiClient.syncDocument(
                    docId,
                    kb.getRagflowDatasetId(),
                    fileName,
                    minioPath,
                    fileSize,
                    fileType,
                    metadata
                );

                if (syncSuccess) {
                    ragflowApiClient.runParsing(kb.getRagflowDatasetId(), docId);

                    association.setRagflowDocumentId(docId);
                    association.setSyncTime(DateUtil.getCurrentTime());
                    kbFileAssociationMapper.updateById(association);

                    log.info("文件同步并触发解析成功: userFileId={}, docId={}", userFileId, docId);
                }
            }
        } catch (Exception e) {
            log.error("触发文件解析失败: kbId={}, userFileId={}", kbId, userFileId, e);
            association.setStatus("failed");
            association.setErrorMessage(e.getMessage());
            association.setUpdateTime(DateUtil.getCurrentTime());
            kbFileAssociationMapper.updateById(association);
            throw new RuntimeException("触发解析失败: " + e.getMessage());
        }
    }

    @Transactional
    public int batchEnableFiles(String kbId, List<String> fileIds) {
        int successCount = 0;
        for (String fileId : fileIds) {
            try {
                enableFile(kbId, fileId);
                successCount++;
            } catch (Exception e) {
                log.warn("批量启用文件失败: kbId={}, fileId={}", kbId, fileId, e);
            }
        }
        return successCount;
    }

    @Transactional
    public int batchDisableFiles(String kbId, List<String> fileIds) {
        int successCount = 0;
        for (String fileId : fileIds) {
            try {
                disableFile(kbId, fileId);
                successCount++;
            } catch (Exception e) {
                log.warn("批量禁用文件失败: kbId={}, fileId={}", kbId, fileId, e);
            }
        }
        return successCount;
    }

    @Transactional
    public int batchParseFiles(String kbId, List<String> fileIds) {
        int successCount = 0;
        for (String fileId : fileIds) {
            try {
                parseFile(kbId, fileId);
                successCount++;
            } catch (Exception e) {
                log.warn("批量解析文件失败: kbId={}, fileId={}", kbId, fileId, e);
            }
        }
        return successCount;
    }

    @Transactional
    public int batchRemoveFileAssociations(String kbId, List<String> fileIds) {
        int successCount = 0;
        for (String fileId : fileIds) {
            try {
                removeFileAssociation(kbId, fileId);
                successCount++;
            } catch (Exception e) {
                log.warn("批量移除文件关联失败: kbId={}, fileId={}", kbId, fileId, e);
            }
        }
        return successCount;
    }

    public Map<String, Object> getDocumentParsingProgress(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association == null) {
            return null;
        }

        KnowledgeBase kb = getById(kbId);
        if (kb == null || kb.getRagflowDatasetId() == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", association.getStatus());
            result.put("progress", association.getProgress() != null ? association.getProgress() : 0);
            result.put("chunkCount", association.getChunkCount());
            result.put("errorMessage", association.getErrorMessage());
            return result;
        }

        try {
            JSONObject docInfo = ragflowApiClient.getDocumentInfo(kb.getRagflowDatasetId(), association.getRagflowDocumentId());
            if (docInfo != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("status", convertRagflowStatus(docInfo.getString("run")));
                result.put("progress", docInfo.getDouble("progress") != null ? (int)(docInfo.getDouble("progress") * 100) : 0);
                result.put("chunkCount", docInfo.getInteger("chunk_count"));
                result.put("tokenCount", docInfo.getInteger("token_count"));
                result.put("progressMsg", docInfo.getString("progress_msg"));
                result.put("processDuration", docInfo.getDouble("process_duration"));
                result.put("processBeginAt", docInfo.getString("process_begin_at"));

                String newStatus = convertRagflowStatus(docInfo.getString("run"));
                if (!newStatus.equals(association.getStatus())) {
                    association.setStatus(newStatus);
                    association.setProgress((int)(docInfo.getDouble("progress") * 100));
                    association.setChunkCount(docInfo.getInteger("chunk_count"));
                    association.setUpdateTime(DateUtil.getCurrentTime());
                    kbFileAssociationMapper.updateById(association);

                    if ("indexed".equals(newStatus) && (kb.getRagflowChatId() == null || kb.getRagflowChatId().isEmpty())) {
                        tryAutoCreateChatAssistant(kb);
                    }
                }

                return result;
            }
        } catch (Exception e) {
            log.error("获取RAGFlow文档解析进度失败: kbId={}, userFileId={}", kbId, userFileId, e);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("status", association.getStatus());
        result.put("progress", association.getProgress() != null ? association.getProgress() : 0);
        result.put("chunkCount", association.getChunkCount());
        result.put("errorMessage", association.getErrorMessage());
        return result;
    }

    private String convertRagflowStatus(String run) {
        if (run == null) return "pending";
        switch (run) {
            case "0":
            case "UNSTART":
                return "pending";
            case "1":
            case "RUNNING":
                return "parsing";
            case "2":
            case "CANCEL":
                return "cancelled";
            case "3":
            case "DONE":
                return "indexed";
            case "4":
            case "FAIL":
                return "failed";
            default:
                return "pending";
        }
    }

    public List<Map<String, Object>> getDocumentChunks(String kbId, String userFileId, int page, int pageSize) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association == null || association.getRagflowDocumentId() == null) {
            return Collections.emptyList();
        }

        KnowledgeBase kb = getById(kbId);
        if (kb == null || kb.getRagflowDatasetId() == null) {
            return Collections.emptyList();
        }

        try {
            JSONObject response = ragflowApiClient.getDocumentChunks(kb.getRagflowDatasetId(), association.getRagflowDocumentId(), page, pageSize);
            if (response != null) {
                JSONObject data = response.getJSONObject("data");
                if (data != null) {
                    JSONArray chunks = data.getJSONArray("chunks");
                    List<Map<String, Object>> result = new ArrayList<>();
                    if (chunks != null) {
                        for (int i = 0; i < chunks.size(); i++) {
                            JSONObject chunk = chunks.getJSONObject(i);
                            Map<String, Object> chunkMap = new HashMap<>();
                            chunkMap.put("id", chunk.getString("id"));
                            chunkMap.put("content", chunk.getString("content"));
                            chunkMap.put("documentId", chunk.getString("document_id"));
                            chunkMap.put("documentName", chunk.getString("docnm_kwd"));
                            chunkMap.put("available", chunk.getBoolean("available"));
                            chunkMap.put("positions", chunk.getJSONArray("positions"));
                            result.add(chunkMap);
                        }
                    }
                    return result;
                }
            }
        } catch (Exception e) {
            log.error("获取RAGFlow文档分块失败: kbId={}, userFileId={}", kbId, userFileId, e);
        }
        return Collections.emptyList();
    }

    public int getDocumentChunkCount(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association == null) {
            return 0;
        }
        return association.getChunkCount() != null ? association.getChunkCount() : 0;
    }

    public boolean triggerRagflowParsing(String kbId, String userFileId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association == null) {
            return false;
        }

        KnowledgeBase kb = getById(kbId);
        if (kb == null || kb.getRagflowDatasetId() == null) {
            return false;
        }

        if (association.getRagflowDocumentId() == null) {
            return false;
        }

        try {
            JSONObject result = ragflowApiClient.parseDocuments(kb.getRagflowDatasetId(), Collections.singletonList(association.getRagflowDocumentId()));
            if (result != null) {
                association.setStatus("parsing");
                association.setProgress(0);
                association.setUpdateTime(DateUtil.getCurrentTime());
                kbFileAssociationMapper.updateById(association);
                log.info("触发RAGFlow解析成功: kbId={}, userFileId={}", kbId, userFileId);
                return true;
            }
        } catch (Exception e) {
            log.error("触发RAGFlow解析失败: kbId={}, userFileId={}", kbId, userFileId, e);
        }
        return false;
    }

    @Transactional
    public void enableKnowledgeBase(String kbId) {
        KnowledgeBase kb = getById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + kbId);
        }
        kb.setStatus("ready");
        kb.setUpdateTime(DateUtil.getCurrentTime());
        updateById(kb);
        log.info("启用知识库成功: kbId={}", kbId);
    }

    @Transactional
    public void disableKnowledgeBase(String kbId) {
        KnowledgeBase kb = getById(kbId);
        if (kb == null) {
            throw new RuntimeException("知识库不存在: " + kbId);
        }
        kb.setStatus("disabled");
        kb.setUpdateTime(DateUtil.getCurrentTime());
        updateById(kb);
        log.info("禁用知识库成功: kbId={}", kbId);
    }

    @Transactional
    public int batchEnableKnowledgeBases(List<String> kbIds) {
        int successCount = 0;
        for (String kbId : kbIds) {
            try {
                enableKnowledgeBase(kbId);
                successCount++;
            } catch (Exception e) {
                log.warn("批量启用知识库失败: kbId={}", kbId, e);
            }
        }
        return successCount;
    }

    @Transactional
    public int batchDisableKnowledgeBases(List<String> kbIds) {
        int successCount = 0;
        for (String kbId : kbIds) {
            try {
                disableKnowledgeBase(kbId);
                successCount++;
            } catch (Exception e) {
                log.warn("批量禁用知识库失败: kbId={}", kbId, e);
            }
        }
        return successCount;
    }
    
    private void tryAutoCreateChatAssistant(KnowledgeBase kb) {
        if (kb.getRagflowDatasetId() == null || kb.getRagflowDatasetId().isEmpty()) {
            log.warn("知识库未关联RAGFlow数据集，无法自动创建Chat Assistant: kbId={}", kb.getKbId());
            return;
        }

        try {
            String ragflowChatId = ragflowApiClient.createChatAssistant(
                kb.getName(),
                kb.getRagflowDatasetId(),
                kb.getLlmModel(),
                kb.getPromptTemplate()
            );

            if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                kb.setRagflowChatId(ragflowChatId);
                kb.setStatus("ready");
                kb.setUpdateTime(DateUtil.getCurrentTime());
                updateById(kb);
                log.info("文件解析完成后自动创建Chat Assistant成功: kbId={}, chatId={}, assistantName={}", kb.getKbId(), ragflowChatId, kb.getName());
            } else {
                log.warn("文件解析完成后自动创建Chat Assistant返回空ID: kbId={}", kb.getKbId());
            }
        } catch (RuntimeException e) {
            // If creation failed due to model issue, retry without specifying model
            if (e.getMessage() != null && e.getMessage().contains("doesn't exist")) {
                log.warn("自动创建Assistant因模型问题失败，尝试使用默认模型: kbId={}, error={}", kb.getKbId(), e.getMessage());
                try {
                    String ragflowChatId = ragflowApiClient.createChatAssistant(
                        kb.getName(),
                        kb.getRagflowDatasetId(),
                        null,
                        kb.getPromptTemplate()
                    );
                    if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
                        kb.setRagflowChatId(ragflowChatId);
                        kb.setStatus("ready");
                        kb.setUpdateTime(DateUtil.getCurrentTime());
                        updateById(kb);
                        log.info("使用默认模型自动创建Chat Assistant成功: kbId={}, chatId={}", kb.getKbId(), ragflowChatId);
                    }
                } catch (Exception retryEx) {
                    log.warn("使用默认模型自动创建Chat Assistant也失败，不影响解析流程: kbId={}, error={}", kb.getKbId(), retryEx.getMessage());
                }
            } else {
                log.warn("文件解析完成后自动创建Chat Assistant失败，不影响解析流程: kbId={}, error={}", kb.getKbId(), e.getMessage());
            }
        } catch (Exception e) {
            log.warn("文件解析完成后自动创建Chat Assistant失败，不影响解析流程: kbId={}, error={}", kb.getKbId(), e.getMessage());
        }
    }

    public String createChatAssistantForExistingKb(KnowledgeBase kb) {
        if (kb.getRagflowDatasetId() == null || kb.getRagflowDatasetId().isEmpty()) {
            throw new RuntimeException("知识库未关联RAGFlow数据集");
        }

        if (kb.getRagflowChatId() != null && !kb.getRagflowChatId().isEmpty()) {
            ragflowApiClient.deleteChatAssistant(kb.getRagflowChatId());
            log.info("删除旧Assistant: chatId={}", kb.getRagflowChatId());
        }
        
        String ragflowChatId = ragflowApiClient.createChatAssistant(
            kb.getName(),
            kb.getRagflowDatasetId(),
            kb.getLlmModel(),
            kb.getPromptTemplate()
        );

        if (ragflowChatId != null && !ragflowChatId.isEmpty()) {
            log.info("为现有知识库创建Chat Assistant成功: kbId={}, chatId={}, assistantName={}", kb.getKbId(), ragflowChatId, kb.getName());
        } else {
            log.warn("为现有知识库创建Chat Assistant失败: kbId={}", kb.getKbId());
        }
        
        return ragflowChatId;
    }
}
