package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.file.domain.FileMetadata;
import com.qiwenshare.file.mapper.FileMetadataMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FileMetadataService extends ServiceImpl<FileMetadataMapper, FileMetadata> {

    @Resource
    private FileMetadataMapper fileMetadataMapper;

    public FileMetadata getByUserFileId(String userFileId) {
        return fileMetadataMapper.selectByUserFileId(userFileId);
    }

    public List<FileMetadata> listByPatientId(String patientId) {
        return fileMetadataMapper.selectByPatientId(patientId);
    }

    public List<FileMetadata> listByDoctorId(String doctorId) {
        return fileMetadataMapper.selectByDoctorId(doctorId);
    }

    public List<FileMetadata> listByUserId(String userId) {
        return fileMetadataMapper.selectByUserId(userId);
    }
}
