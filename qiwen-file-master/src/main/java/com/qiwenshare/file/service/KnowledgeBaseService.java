package com.qiwenshare.file.service;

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

    public List<KnowledgeBase> listByUserId(String userId) {
        return baseMapper.selectByUserId(userId);
    }

    @Transactional
    public KnowledgeBase createKnowledgeBase(KnowledgeBase kb) {
        if (kb.getKbId() == null || kb.getKbId().isEmpty()) {
            kb.setKbId(UUID.randomUUID().toString().replace("-", ""));
        }
        kb.setStatus("ready");
        kb.setFileCount(0);
        kb.setDocumentCount(0);
        kb.setTotalSize(0L);
        kb.setVisibility(kb.getVisibility() != null ? kb.getVisibility() : "private");
        kb.setParseMode(kb.getParseMode() != null ? kb.getParseMode() : "naive");
        kb.setCreateTime(DateUtil.getCurrentTime());
        kb.setUpdateTime(DateUtil.getCurrentTime());

        save(kb);

        boolean ragflowSuccess = false;
        try {
            Map<String, Object> parserConfig = buildParserConfig(kb);
            String ragflowDatasetId = ragflowApiClient.createKnowledgeBase(
                kb.getName(),
                kb.getEmbeddingModel(),
                kb.getParseMode(),
                parserConfig
            );
            if (ragflowDatasetId != null && !ragflowDatasetId.isEmpty()) {
                kb.setRagflowDatasetId(ragflowDatasetId);
                ragflowSuccess = true;
                log.info("创建知识库成功: kbId={}, ragflowDatasetId={}", kb.getKbId(), ragflowDatasetId);
            }
        } catch (Exception e) {
            log.warn("创建RAGFlow知识库失败，知识库将仅保存到本地: {}", e.getMessage());
        }

        if (!ragflowSuccess) {
            kb.setStatus("local_only");
            log.info("知识库仅保存到本地: kbId={}", kb.getKbId());
        }
        updateById(kb);

        return kb;
    }

    private Map<String, Object> buildParserConfig(KnowledgeBase kb) {
        Map<String, Object> parserConfig = new HashMap<>();
        if (kb.getChunkSize() != null && kb.getChunkSize() > 0) {
            parserConfig.put("chunk_token_num", kb.getChunkSize());
        }
        if (kb.getChunkOverlap() != null && kb.getChunkOverlap() > 0) {
            parserConfig.put("overlapped_percent", kb.getChunkOverlap());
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
        if (updates.getChunkOverlap() != null && !updates.getChunkOverlap().equals(existing.getChunkOverlap())) {
            existing.setChunkOverlap(updates.getChunkOverlap());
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

        existing.setUpdateTime(DateUtil.getCurrentTime());
        updateById(existing);

        return existing;
    }

    @Transactional
    public void deleteKnowledgeBase(String kbId) {
        KnowledgeBase kb = getById(kbId);
        if (kb != null && kb.getRagflowDatasetId() != null) {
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
                    ragflowApiClient.runParsing(kb.getRagflowDatasetId(), docId);

                    association.setStatus("indexed");
                    association.setRagflowDocumentId(docId);
                    association.setIndexedTime(DateUtil.getCurrentTime());
                    association.setSyncTime(DateUtil.getCurrentTime());
                    kbFileAssociationMapper.updateById(association);

                    baseMapper.updateFileCount(kbId, 1);
                    baseMapper.updateTotalSize(kbId, fileSize);
                    log.info("文件同步成功：userFileId={}, docId={}, minioPath={}", userFileId, docId, minioPath);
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
            baseMapper.updateFileCount(kbId, -1);
            if (fileSize > 0) {
                baseMapper.updateTotalSize(kbId, -fileSize);
            }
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

    public void syncAllKnowledgeBaseStats() {
        List<KnowledgeBase> allKb = list();
        for (KnowledgeBase kb : allKb) {
            try {
                syncKnowledgeBaseStats(kb.getKbId());
            } catch (Exception e) {
                log.error("同步知识库统计失败：kbId={}", kb.getKbId(), e);
            }
        }
        log.info("同步所有知识库统计完成");
    }

    @Transactional
    public void syncKnowledgeBaseStats(String kbId) {
        List<KbFileAssociation> associations = kbFileAssociationMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<KbFileAssociation>()
                .eq(KbFileAssociation::getKbId, kbId)
                .eq(KbFileAssociation::getStatus, "indexed")
        );

        int fileCount = associations.size();
        long totalSize = 0L;

        for (KbFileAssociation assoc : associations) {
            UserFile userFile = userFileMapper.selectById(assoc.getUserFileId());
            if (userFile != null && userFile.getFileId() != null) {
                FileBean fileBean = fileMapper.selectById(userFile.getFileId());
                if (fileBean != null) {
                    totalSize += fileBean.getFileSize();
                }
            }
        }

        KnowledgeBase kb = getById(kbId);
        if (kb != null) {
            kb.setFileCount(fileCount);
            kb.setTotalSize(totalSize);
            updateById(kb);
            log.info("同步知识库统计：kbId={}, fileCount={}, totalSize={}", kbId, fileCount, totalSize);
        }
    }
}
