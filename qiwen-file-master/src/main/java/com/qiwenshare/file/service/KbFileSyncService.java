package com.qiwenshare.file.service;

import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.file.client.RAGFlowApiClient;
import com.qiwenshare.file.domain.FileBean;
import com.qiwenshare.file.domain.KbFileAssociation;
import com.qiwenshare.file.domain.UserFile;
import com.qiwenshare.file.mapper.FileMapper;
import com.qiwenshare.file.mapper.KbFileAssociationMapper;
import com.qiwenshare.file.mapper.UserFileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;

@Slf4j
@Service
public class KbFileSyncService {

    @Resource
    private UnifiedStorageService unifiedStorageService;

    @Resource
    private RAGFlowApiClient ragflowApiClient;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private UserFileMapper userFileMapper;

    @Resource
    private KbFileAssociationMapper kbFileAssociationMapper;

    public String syncToKnowledgeBase(String userFileId, String kbId) {
        UserFile userFile = userFileMapper.selectById(userFileId);
        if (userFile == null) {
            throw new RuntimeException("文件不存在: userFileId=" + userFileId);
        }

        FileBean fileBean = fileMapper.selectById(userFile.getFileId());
        if (fileBean == null) {
            throw new RuntimeException("文件记录不存在: fileId=" + userFile.getFileId());
        }

        String fileUrl = fileBean.getFileUrl();
        String fileName = userFile.getFileName() + "." + userFile.getExtendName();

        try {
            InputStream inputStream = unifiedStorageService.downloadFile(fileUrl);

            String documentId = ragflowApiClient.uploadDocument(kbId, fileName, inputStream);

            ragflowApiClient.runParsing(kbId, documentId);

            updateSyncStatus(userFileId, kbId, documentId, "synced");

            log.info("文件同步到知识库成功: userFileId={}, kbId={}, documentId={}", userFileId, kbId, documentId);
            return documentId;

        } catch (Exception e) {
            log.error("同步文件到知识库失败: userFileId={}, kbId={}", userFileId, kbId, e);
            updateSyncStatus(userFileId, kbId, null, "failed");
            throw new RuntimeException("同步失败: " + e.getMessage(), e);
        }
    }

    private void updateSyncStatus(String userFileId, String kbId, String documentId, String status) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        
        if (association == null) {
            association = new KbFileAssociation();
            association.setKbId(kbId);
            association.setUserFileId(userFileId);
            association.setRagflowDocumentId(documentId);
            association.setStatus(status);
            association.setSyncTime(DateUtil.getCurrentTime());
            association.setCreateTime(DateUtil.getCurrentTime());
            kbFileAssociationMapper.insert(association);
        } else {
            association.setRagflowDocumentId(documentId);
            association.setStatus(status);
            association.setSyncTime(DateUtil.getCurrentTime());
            kbFileAssociationMapper.updateById(association);
        }
    }

    public void removeFromKnowledgeBase(String userFileId, String kbId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        
        if (association != null && association.getRagflowDocumentId() != null) {
            try {
                ragflowApiClient.deleteDocument(kbId, association.getRagflowDocumentId());
                association.setStatus("removed");
                association.setSyncTime(DateUtil.getCurrentTime());
                kbFileAssociationMapper.updateById(association);
                log.info("从知识库移除文件成功: userFileId={}, kbId={}", userFileId, kbId);
            } catch (Exception e) {
                log.error("从知识库移除文件失败: userFileId={}, kbId={}", userFileId, kbId, e);
            }
        }
    }

    public String getSyncStatus(String userFileId, String kbId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        return association != null ? association.getStatus() : "not_synced";
    }
}
