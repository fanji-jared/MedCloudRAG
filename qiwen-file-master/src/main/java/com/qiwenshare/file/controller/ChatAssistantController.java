package com.qiwenshare.file.controller;

import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.domain.KnowledgeBase;
import com.qiwenshare.file.service.KnowledgeBaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/chat-assistant")
@Tag(name = "chat-assistant", description = "Chat Assistant管理接口")
public class ChatAssistantController {

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @PostMapping("/sync-existing")
    @Operation(summary = "为现有知识库创建Chat Assistant")
    public RestResult<Map<String, Object>> syncExistingChatAssistants() {
        try {
            List<KnowledgeBase> knowledgeBases = knowledgeBaseService.list();
            int successCount = 0;
            int failCount = 0;
            
            for (KnowledgeBase kb : knowledgeBases) {
                if (kb.getRagflowChatId() == null || kb.getRagflowChatId().isEmpty()) {
                    if (kb.getRagflowDatasetId() != null && !kb.getRagflowDatasetId().isEmpty()) {
                        try {
                            String chatId = knowledgeBaseService.createChatAssistantForExistingKb(kb);
                            if (chatId != null && !chatId.isEmpty()) {
                                kb.setRagflowChatId(chatId);
                                knowledgeBaseService.updateById(kb);
                                successCount++;
                                log.info("为知识库创建Chat Assistant成功: kbId={}, chatId={}", kb.getKbId(), chatId);
                            } else {
                                failCount++;
                                log.error("为知识库创建Chat Assistant失败: kbId={}", kb.getKbId());
                            }
                        } catch (Exception e) {
                            failCount++;
                            log.error("为知识库创建Chat Assistant异常: kbId={}", kb.getKbId(), e);
                        }
                    }
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("total", knowledgeBases.size());
            result.put("success", successCount);
            result.put("fail", failCount);
            
            return RestResult.success().data(result);
        } catch (Exception e) {
            log.error("同步Chat Assistant失败", e);
            return RestResult.fail().message("同步失败: " + e.getMessage());
        }
    }
}
