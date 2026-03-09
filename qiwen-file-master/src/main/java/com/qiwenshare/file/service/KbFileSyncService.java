package com.qiwenshare.file.service;

import com.qiwenshare.file.domain.KbFileAssociation;
import com.qiwenshare.file.mapper.KbFileAssociationMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class KbFileSyncService {

    @Resource
    private KbFileAssociationMapper kbFileAssociationMapper;

    public KbFileAssociation getAssociation(String kbId, String userFileId) {
        return kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
    }

    public void updateAssociationStatus(String kbId, String userFileId, String status, String ragflowDocumentId) {
        KbFileAssociation association = kbFileAssociationMapper.selectByKbIdAndUserFileId(kbId, userFileId);
        if (association != null) {
            association.setStatus(status);
            association.setRagflowDocumentId(ragflowDocumentId);
            kbFileAssociationMapper.updateById(association);
        }
    }
}
