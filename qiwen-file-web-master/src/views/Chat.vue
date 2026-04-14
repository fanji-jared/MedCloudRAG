<template>
  <div class="chat-page">
    <div class="chat-layout">
      <div class="session-sidebar">
        <SessionList
          :sessions="sessions"
          :current-session-id="currentSessionId"
          @create="createSession"
          @select="selectSession"
          @delete="deleteSession"
          @rename="renameSession"
          @export="exportSession"
          @pin="pinSession"
        />
      </div>
      
      <div class="chat-main">
        <div class="chat-header">
          <div class="header-left">
            <h2>智能医疗问答</h2>
            <el-select
              v-model="selectedKB"
              placeholder="选择知识库"
              size="small"
              class="kb-select"
            >
              <el-option
                v-for="kb in knowledgeBaseList"
                :key="kb.id"
                :label="kb.name"
                :value="kb.id"
              ></el-option>
            </el-select>
            <el-button
              v-if="canAdjustParams"
              :icon="paramPanelExpanded ? 'el-icon-arrow-up' : 'el-icon-s-tools'"
              size="small"
              circle
              @click="paramPanelExpanded = !paramPanelExpanded"
              :type="paramPanelExpanded ? 'primary' : 'default'"
              title="推理参数配置"
            ></el-button>
          </div>
          <div class="header-right">
            <el-button
              type="text"
              icon="el-icon-setting"
              @click="goToModelConfig"
            >模型配置</el-button>
          </div>
        </div>

        <div v-if="canAdjustParams && paramPanelExpanded" class="param-panel">
          <div class="param-panel-content">
            <div class="param-item">
              <div class="param-label">
                <span>Temperature</span>
                <span class="param-value">{{ inferenceParams.temperature }}</span>
              </div>
              <el-slider
                v-model="inferenceParams.temperature"
                :min="0"
                :max="2"
                :step="0.1"
                :show-tooltip="false"
                style="width: 100%"
              ></el-slider>
            </div>
            <div class="param-item">
              <div class="param-label">
                <span>Top-P</span>
                <span class="param-value">{{ inferenceParams.top_p }}</span>
              </div>
              <el-slider
                v-model="inferenceParams.top_p"
                :min="0"
                :max="1"
                :step="0.05"
                :show-tooltip="false"
                style="width: 100%"
              ></el-slider>
            </div>
            <div class="param-item">
              <div class="param-label">
                <span>Max Tokens</span>
              </div>
              <el-input-number
                v-model="inferenceParams.max_tokens"
                :min="1"
                :max="4096"
                :step="1"
                size="small"
                style="width: 160px"
              ></el-input-number>
            </div>
            <el-button size="mini" type="text" @click="resetParams" style="align-self: flex-end;">恢复默认</el-button>
          </div>
        </div>
        
        <div class="chat-content">
          <MessageList
            :messages="currentMessages"
            :is-streaming="isStreaming"
            :streaming-content="streamingContent"
            @source-click="handleSourceClick"
            @regenerate="handleRegenerate"
            @feedback="handleFeedback"
          />
        </div>
        
        <div class="chat-input-area">
          <div class="input-wrapper">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="输入您的问题，按 Enter 发送，Shift + Enter 换行..."
              @keydown.enter.native="handleKeyDown"
              :disabled="isStreaming"
            ></el-input>
            <div class="input-actions">
              <div class="quick-actions">
                <el-tag
                  v-for="q in quickQuestions"
                  :key="q"
                  size="small"
                  class="quick-tag"
                  @click="selectQuickQuestion(q)"
                >{{ q }}</el-tag>
              </div>
              <el-button
                type="primary"
                :loading="isStreaming"
                :disabled="!inputMessage.trim() || !selectedKB"
                @click="sendMessage"
              >
                <i v-if="!isStreaming" class="el-icon-s-promotion"></i>
                {{ isStreaming ? '生成中...' : '发送' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog
      title="引用来源"
      :visible.sync="sourceDialogVisible"
      width="600px"
    >
      <div v-if="selectedSource" class="source-detail">
        <h4>{{ selectedSource.fileName }}</h4>
        <p class="source-relevance">相关度: {{ (selectedSource.relevance * 100).toFixed(0) }}%</p>
        <el-divider></el-divider>
        <div class="source-content">
          {{ selectedSource.content || '暂无内容预览' }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import chatApi from '@/request/chat'
import knowledgeApi from '@/request/knowledge'
import SessionList from '@/components/chat/SessionList.vue'
import MessageList from '@/components/chat/MessageList.vue'

import { mapGetters } from 'vuex'

export default {
  name: 'Chat',
  components: {
    SessionList,
    MessageList
  },
  data() {
    return {
      sessions: [],
      currentSessionId: '',
      messages: {},
      inputMessage: '',
      selectedKB: '',
      knowledgeBaseList: [],
      isStreaming: false,
      streamingContent: '',
      sourceDialogVisible: false,
      selectedSource: null,
      canAdjustParams: false,
      paramPanelExpanded: false,
      inferenceParams: {
        temperature: 0.7,
        top_p: 0.9,
        max_tokens: 2048
      },
      defaultInferenceParams: {
        temperature: 0.7,
        top_p: 0.9,
        max_tokens: 2048
      },
      quickQuestions: [
        '高血压如何诊断？',
        '糖尿病饮食建议',
        '心律不齐原因'
      ]
    }
  },
  computed: {
    ...mapGetters(['userInfo']),
    currentMessages() {
      return this.messages[this.currentSessionId] || []
    }
  },
  methods: {
    async loadAdjustableParams() {
      try {
        const res = await chatApi.getAdjustableParams()
        if (res.success || res.code === 0 || res.code === 200) {
          const data = res.data
          this.canAdjustParams = data.canAdjust === true
          if (data.params && data.params.length > 0) {
            for (const param of data.params) {
              if (param.key === 'temperature' && param.default !== undefined) {
                this.inferenceParams.temperature = param.default
                this.defaultInferenceParams.temperature = param.default
              } else if (param.key === 'top_p' && param.default !== undefined) {
                this.inferenceParams.top_p = param.default
                this.defaultInferenceParams.top_p = param.default
              } else if (param.key === 'max_tokens' && param.default !== undefined) {
                this.inferenceParams.max_tokens = param.default
                this.defaultInferenceParams.max_tokens = param.default
              }
            }
          }
        }
      } catch (e) {
        console.error('加载可调参数失败:', e)
        this.canAdjustParams = false
      }
    },
    resetParams() {
      this.inferenceParams = { ...this.defaultInferenceParams }
    },
    async loadData() {
      try {
        const [kbRes, sessionRes] = await Promise.all([
          knowledgeApi.getKbList({ currentPage: 1, pageCount: 100 }),
          chatApi.getSessions({})
        ])
        
        if (kbRes.success || kbRes.code === 0 || kbRes.code === 200) {
          this.knowledgeBaseList = (kbRes.data.list || []).map(kb => ({
            ...kb,
            id: kb.kbId
          }))
          if (this.knowledgeBaseList.length > 0) {
            this.selectedKB = this.knowledgeBaseList[0].id
          }
        }
        
        if (sessionRes.success || sessionRes.code === 0 || sessionRes.code === 200) {
          this.sessions = (sessionRes.data.list || []).map(s => ({
            ...s,
            id: s.sessionId,
            kbId: s.kbId
          }))
          if (this.sessions.length > 0) {
            this.currentSessionId = this.sessions[0].id
            await this.loadSessionMessages(this.currentSessionId)
          }
        }
      } catch (e) {
        console.error('加载数据失败:', e)
      }
    },
    
    async loadSessionMessages(sessionId) {
      try {
        const res = await chatApi.getChatHistory({ sessionId: sessionId, currentPage: 1, pageCount: 100 })
        if (res.success || res.code === 0 || res.code === 200) {
          const messages = []
          const historyList = res.data.list || []
          for (const chat of historyList) {
            messages.push({
              id: `q_${chat.chatId}`,
              role: 'user',
              content: chat.question,
              timestamp: chat.createTime
            })
            messages.push({
              id: `a_${chat.chatId}`,
              role: 'assistant',
              content: chat.answer,
              sources: chat.sources,
              timestamp: chat.createTime,
              feedback: chat.helpful ? 'like' : null
            })
          }
          this.$set(this.messages, sessionId, messages)
        }
      } catch (e) {
        console.error('加载消息失败:', e)
      }
    },
    
    async createSession() {
      const newSession = {
        title: '新对话',
        kbId: this.selectedKB
      }
      
      try {
        const res = await chatApi.createSession(newSession)
        if (res.success || res.code === 0 || res.code === 200) {
          const session = {
            ...res.data,
            id: res.data.sessionId,
            kbId: res.data.kbId
          }
          this.sessions.unshift(session)
          this.currentSessionId = session.id
          this.$set(this.messages, session.id, [])
        }
      } catch (e) {
        this.$message.error('创建对话失败')
      }
    },
    
    selectSession(session) {
      this.currentSessionId = session.id
      this.selectedKB = session.kbId
      if (!this.messages[session.id]) {
        this.loadSessionMessages(session.id)
      }
    },
    
    async deleteSession(session) {
      try {
        await chatApi.deleteSession(session.id)
        this.sessions = this.sessions.filter(s => s.id !== session.id)
        this.$delete(this.messages, session.id)
        
        if (this.currentSessionId === session.id && this.sessions.length > 0) {
          this.currentSessionId = this.sessions[0].id
        }
        this.$message.success('对话已删除')
      } catch (e) {
        this.$message.error('删除失败')
      }
    },
    
    async renameSession({ session, newTitle }) {
      try {
        await chatApi.updateSessionTitle(session.id, { title: newTitle })
        session.title = newTitle
        session.updateTime = new Date().toISOString()
        this.$message.success('重命名成功')
      } catch (e) {
        this.$message.error('重命名失败')
      }
    },
    
    async pinSession(session) {
      try {
        await chatApi.updateSessionPinned(session.id, { pinned: !session.pinned })
        session.pinned = !session.pinned
        session.updateTime = new Date().toISOString()
        this.$message.success(session.pinned ? '已置顶' : '已取消置顶')
      } catch (e) {
        this.$message.error('操作失败')
      }
    },
    
    exportSession(session) {
      const messages = this.messages[session.id] || []
      const content = messages.map(m => 
        `${m.role === 'user' ? '用户' : 'AI'}: ${m.content}`
      ).join('\n\n')
      
      const blob = new Blob([content], { type: 'text/plain' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${session.title}.txt`
      a.click()
      URL.revokeObjectURL(url)
    },
    
    handleKeyDown(e) {
      if (e.shiftKey) return
      e.preventDefault()
      this.sendMessage()
    },
    
    selectQuickQuestion(q) {
      this.inputMessage = q
    },
    
    async sendMessage() {
      if (!this.inputMessage.trim() || this.isStreaming) return
      if (!this.selectedKB) {
        this.$message.warning('请先选择知识库')
        return
      }
      
      if (!this.currentSessionId) {
        await this.createSession()
        if (!this.currentSessionId) return
      }
      
      const userMessage = {
        id: `msg_${Date.now()}`,
        role: 'user',
        content: this.inputMessage.trim(),
        timestamp: new Date().toISOString()
      }
      
      this.currentMessages.push(userMessage)
      const questionText = this.inputMessage.trim()
      this.inputMessage = ''
      
      this.isStreaming = true
      this.streamingContent = ''
      
      const aiMessage = {
        id: `msg_${Date.now()}`,
        role: 'assistant',
        content: '',
        sources: [],
        timestamp: new Date().toISOString(),
        feedback: null
      }
      
      this.currentMessages.push(aiMessage)
      
      try {
        const streamParams = {
          sessionId: this.currentSessionId,
          question: questionText,
          kbId: this.selectedKB
        }
        if (this.canAdjustParams) {
          streamParams.inferenceParams = {
            temperature: this.inferenceParams.temperature,
            top_p: this.inferenceParams.top_p,
            max_tokens: this.inferenceParams.max_tokens
          }
        }
        await chatApi.chatStream(
          streamParams,
          (chunk) => {
            aiMessage.content += chunk
            this.streamingContent = aiMessage.content
          },
          (sessionId) => {
            console.log('SSE连接已建立:', sessionId)
          },
          (error) => {
            console.error('SSE错误:', error)
            this.$message.error('问答失败: ' + error)
          },
          (chatId) => {
            console.log('问答完成:', chatId)
            aiMessage.id = `msg_${chatId}`
            this.isStreaming = false
            this.streamingContent = ''
            
            const session = this.sessions.find(s => s.id === this.currentSessionId)
            if (session) {
              session.updateTime = new Date().toISOString()
              if (session.title === '新对话' && questionText) {
                session.title = questionText.slice(0, 20) + (questionText.length > 20 ? '...' : '')
              }
            }
          }
        )
      } catch (e) {
        console.error('发送消息失败:', e)
        this.$message.error('发送失败，请重试')
        this.isStreaming = false
        this.streamingContent = ''
      }
    },
    
    handleSourceClick(source) {
      this.selectedSource = source
      this.sourceDialogVisible = true
    },
    
    async handleRegenerate(message) {
      const index = this.currentMessages.findIndex(m => m.id === message.id)
      if (index > 0) {
        const userMessage = this.currentMessages[index - 1]
        if (userMessage.role === 'user') {
          this.currentMessages.splice(index)
          this.inputMessage = userMessage.content
          await this.sendMessage()
        }
      }
    },
    
    handleFeedback({ message, type }) {
      message.feedback = type
      this.$message.success(type === 'like' ? '感谢您的反馈' : '我们会持续改进')
    },
    
    goToModelConfig() {
      this.$router.push('/model-config')
    }
  },
  mounted() {
    this.loadData()
    this.loadAdjustableParams()
    
    const kbId = this.$route.query.kbId
    if (kbId) {
      this.selectedKB = kbId
    }
  }
}
</script>

<style scoped lang="stylus">
.chat-page {
  height: 100vh;
  display: flex;
  background-color: #f5f7fa;
}

.chat-layout {
  display: flex;
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
}

.session-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #fff;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    h2 {
      margin: 0;
      font-size: 18px;
      color: #303133;
    }
    
    .kb-select {
      width: 200px;
    }
  }
}

.param-panel {
  padding: 12px 20px;
  border-bottom: 1px solid #e4e7ed;
  background-color: #f9fafc;
  
  .param-panel-content {
    display: flex;
    align-items: flex-start;
    gap: 24px;
    flex-wrap: wrap;
  }
  
  .param-item {
    flex: 1;
    min-width: 180px;
    max-width: 280px;
    
    .param-label {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 4px;
      font-size: 13px;
      color: #606266;
      
      .param-value {
        font-weight: 500;
        color: #409eff;
        font-size: 12px;
      }
    }
  }
}

.chat-content {
  flex: 1;
  overflow: hidden;
}

.chat-input-area {
  border-top: 1px solid #e4e7ed;
  padding: 16px 20px;
  background-color: #fafafa;
  
  .input-wrapper {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .input-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .quick-actions {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
      
      .quick-tag {
        cursor: pointer;
        
        &:hover {
          background-color: #ecf5ff;
          color: #409eff;
        }
      }
    }
  }
}

.source-detail {
  h4 {
    margin: 0 0 8px;
    font-size: 16px;
    color: #303133;
  }
  
  .source-relevance {
    font-size: 13px;
    color: #909399;
    margin: 0;
  }
  
  .source-content {
    font-size: 14px;
    line-height: 1.6;
    color: #606266;
    white-space: pre-wrap;
  }
}
</style>
