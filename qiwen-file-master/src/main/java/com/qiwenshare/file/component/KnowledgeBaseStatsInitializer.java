package com.qiwenshare.file.component;

import com.qiwenshare.file.service.KnowledgeBaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class KnowledgeBaseStatsInitializer {

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @EventListener(ApplicationReadyEvent.class)
    public void syncKnowledgeBaseStats() {
        log.info("开始同步知识库统计数据...");
        try {
            knowledgeBaseService.syncAllKnowledgeBaseStats();
            log.info("知识库统计数据同步完成");
        } catch (Exception e) {
            log.error("知识库统计数据同步失败", e);
        }
    }
}
