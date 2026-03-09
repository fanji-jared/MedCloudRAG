package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.file.domain.FileSummary;
import com.qiwenshare.file.mapper.FileSummaryMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class FileSummaryService extends ServiceImpl<FileSummaryMapper, FileSummary> {

    @Resource
    private FileSummaryMapper fileSummaryMapper;

    public FileSummary getByUserFileId(String userFileId) {
        return fileSummaryMapper.selectByUserFileId(userFileId);
    }
}
