<template>
  <div class="chat-page">
    <div class="chat-layout">
      <!-- 左侧会话列表 -->
      <div class="session-sidebar">
        <SessionList
          :sessions="filteredSessions"
          :current-session-id="currentSessionId"
          @create="createSession"
          @select="selectSession"
          @delete="deleteSession"
          @rename="renameSession"
          @export="exportSession"
          @pin="pinSession"
        />
      </div>

      <!-- 主内容区域 -->
      <div class="chat-main">
        <!-- 顶部标题栏 -->
        <div class="chat-header">
          <div class="header-left">
            <div class="header-title-group">
              <h2>智能医疗问答</h2>
              <p class="header-subtitle">基于RAG技术的医学知识库智能问答系统</p>
            </div>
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

        <!-- 参数配置面板 -->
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

        <!-- 中间内容区域：左右分栏布局 -->
        <div class="chat-content-wrapper">
          <!-- 左侧：问题输入区域 -->
          <div class="question-panel">
            <div class="panel-header">
              <i class="el-icon-edit-outline"></i>
              <span>提问区域</span>
            </div>

            <div class="input-section">
              <label class="input-label">请输入您的问题：</label>
              <el-input
                v-model="inputMessage"
                type="textarea"
                :rows="5"
                placeholder="例如：&#10;• 如何诊断和治疗高血压？&#10;• 糖尿病患者的饮食禁忌有哪些？&#10;• 心律不齐的常见原因是什么？"
                @keydown.enter.native="handleKeyDown"
                :disabled="isStreaming"
                class="question-textarea"
              ></el-input>
            </div>

            <div class="quick-questions-section">
              <label class="input-label">或选择快速问题：</label>
              <div class="quick-questions-grid">
                <div
                  v-for="q in quickQuestions"
                  :key="q"
                  class="quick-question-card"
                  @click="selectQuickQuestion(q)"
                  :class="{ active: inputMessage === q }"
                >
                  {{ q }}
                </div>
              </div>
            </div>

            <div class="action-buttons">
              <el-button
                type="primary"
                size="large"
                :loading="isStreaming"
                :disabled="!inputMessage.trim() || !selectedKB"
                @click="sendMessage"
                class="submit-btn"
              >
                <i v-if="!isStreaming" class="el-icon-search"></i>
                {{ isStreaming ? '生成中...' : '提交问题' }}
              </el-button>
              <el-button
                size="large"
                @click="clearInput"
                class="clear-btn"
              >
                清空
              </el-button>
            </div>
          </div>

          <!-- 右侧：答案展示区域 -->
          <div class="answer-panel">
            <div class="panel-header">
              <i class="el-icon-document"></i>
              <span>答案</span>
              <div class="sort-options">
                <span class="sort-label">排序</span>
                <i class="el-icon-sort-down"></i>
              </div>
            </div>

            <div class="answer-content">
              <MessageList
                :messages="currentMessages"
                @source-click="handleSourceClick"
                @regenerate="handleRegenerate"
                @feedback="handleFeedback"
              />
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 引用来源弹窗 -->
    <el-dialog
      title="引用来源"
      :visible.sync="sourceDialogVisible"
      width="600px"
      custom-class="source-dialog"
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
        '如何诊断和治疗高血压？',
        '糖尿病患者的饮食禁忌有哪些？',
        '心律不齐的常见原因是什么？',
        '什么是冠心病及其预防措施？',
        '如何进行高效健康的运动？'
      ]
    }
  },
  computed: {
    ...mapGetters(['userInfo']),
    currentMessages() {
      return this.messages[this.currentSessionId] || []
    },
    filteredSessions() {
      if (!this.selectedKB) return this.sessions
      return this.sessions.filter(s => s.kbId === this.selectedKB)
    }
  },
  watch: {
    selectedKB(newKbId) {
      const currentSession = this.sessions.find(s => s.id === this.currentSessionId)
      if (!currentSession || currentSession.kbId !== newKbId) {
        const firstSession = this.sessions.find(s => s.kbId === newKbId)
        if (firstSession) {
          this.currentSessionId = firstSession.id
          if (!this.messages[firstSession.id]) {
            this.loadSessionMessages(firstSession.id)
          }
        } else {
          this.currentSessionId = ''
        }
      }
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
          const rawSessions = sessionRes.data.list || []
          const seenIds = new Set()
          this.sessions = rawSessions.map(s => {
            const kb = this.knowledgeBaseList.find(kb => kb.id === s.kbId)
            return {
              ...s,
              id: s.sessionId,
              kbId: s.kbId,
              kbName: kb ? kb.name : '未知知识库'
            }
          }).filter(s => {
            if (seenIds.has(s.id)) return false
            seenIds.add(s.id)
            return true
          })
          if (this.sessions.length > 0) {
            const firstMatch = this.sessions.find(s => s.kbId === this.selectedKB)
            this.currentSessionId = firstMatch ? firstMatch.id : this.sessions[0].id
            if (firstMatch) {
              this.selectedKB = firstMatch.kbId
            }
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
          const kb = this.knowledgeBaseList.find(kb => kb.id === res.data.kbId)
          const session = {
            ...res.data,
            id: res.data.sessionId,
            kbId: res.data.kbId,
            kbName: kb ? kb.name : '未知知识库'
          }
          const exists = this.sessions.some(s => s.id === session.id)
          if (!exists) {
            this.sessions.unshift(session)
          }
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

    clearInput() {
      this.inputMessage = ''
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
        feedback: null,
        isStreaming: true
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
            aiMessage.isStreaming = false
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
  background-color: #f0f2f5;
  overflow: hidden;
}

.chat-layout {
  display: flex;
  width: 100%;
  height: 100%;
}

.session-sidebar {
  width: 280px;
  flex-shrink: 0;
  background-color: #fff;
  border-right: 1px solid #e8e8e8;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;

  .header-left {
    display: flex;
    align-items: center;
    gap: 20px;

    .header-title-group {
      h2 {
        margin: 0;
        font-size: 18px;
        font-weight: 600;
        color: #1a1a1a;
      }

      .header-subtitle {
        margin: 2px 0 0;
        font-size: 12px;
        color: #909399;
      }
    }

    .kb-select {
      width: 200px;

      ::v-deep .el-input__inner {
        background-color: #f5f7fa;
        border: 1px solid #dcdfe6;
        color: #303133;
        font-weight: 500;
      }
    }
  }

  .header-right {
    .el-button {
      color: #606266;

      &:hover {
        color: #409eff;
      }
    }
  }
}

.param-panel {
  padding: 14px 24px;
  border-bottom: 1px solid #e8e8e8;
  background-color: #fafafa;

  .param-panel-content {
    display: flex;
    align-items: flex-start;
    gap: 28px;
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
      margin-bottom: 6px;
      font-size: 13px;
      color: #606266;
      font-weight: 500;

      .param-value {
        font-weight: 600;
        color: #409eff;
        font-size: 13px;
      }
    }
  }
}

.chat-content-wrapper {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 20px;
  overflow: hidden;
  background-color: #f0f2f5;
}

.question-panel {
  width: 380px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 20px;
  background-color: #fff;
  border-radius: 6px;
  overflow-y: auto;

  .panel-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    padding-bottom: 14px;
    border-bottom: 1px solid #ebeef5;

    i {
      color: #409eff;
      font-size: 16px;
    }
  }

  .input-section {
    display: flex;
    flex-direction: column;
    gap: 10px;

    .input-label {
      font-size: 13px;
      font-weight: 500;
      color: #606266;
    }

    .question-textarea {
      ::v-deep .el-textarea__inner {
        border-radius: 4px;
        border: 1px solid #dcdfe6;
        font-size: 14px;
        line-height: 1.6;
        transition: all 0.2s;
        background-color: #fafafa;

        &:focus {
          border-color: #409eff;
          background-color: #fff;
        }

        &::placeholder {
          color: #c0c4cc;
          line-height: 1.8;
        }
      }
    }
  }

  .quick-questions-section {
    display: flex;
    flex-direction: column;
    gap: 10px;

    .input-label {
      font-size: 13px;
      font-weight: 500;
      color: #606266;
    }

    .quick-questions-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 10px;

      .quick-question-card {
        padding: 11px 13px;
        background-color: #f5f7fa;
        border: 1px solid #ebeef5;
        border-radius: 4px;
        font-size: 12px;
        color: #606266;
        cursor: pointer;
        transition: all 0.2s;
        text-align: center;
        line-height: 1.4;

        &:hover {
          border-color: #409eff;
          background-color: #ecf5ff;
          color: #409eff;
        }

        &.active {
          border-color: #409eff;
          background-color: #ecf5ff;
          color: #409eff;
          font-weight: 500;
        }
      }
    }
  }

  .action-buttons {
    display: flex;
    gap: 10px;
    margin-top: auto;
    padding-top: 18px;
    border-top: 1px solid #ebeef5;

    .submit-btn {
      flex: 1;
      height: 40px;
      font-size: 14px;
      font-weight: 500;
      border-radius: 4px;
      background-color: #409eff;
      border: none;

      &:hover {
        background-color: #66b1ff;
      }

      i {
        margin-right: 4px;
      }
    }

    .clear-btn {
      width: 80px;
      height: 40px;
      font-size: 14px;
      border-radius: 4px;
    }
  }
}

.answer-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #fff;
  border-radius: 6px;
  overflow: hidden;

  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    background-color: #fafafa;
    border-bottom: 1px solid #ebeef5;

    > div {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 15px;
      font-weight: 600;
      color: #303133;

      i {
        color: #409eff;
        font-size: 16px;
      }
    }

    .sort-options {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      font-weight: normal;
      color: #909399;
      cursor: pointer;
      transition: color 0.2s;

      &:hover {
        color: #409eff;
      }

      .sort-label {
        font-weight: 500;
      }

      i {
        color: inherit;
        font-size: 14px;
      }
    }
  }

  .answer-content {
    flex: 1;
    overflow: hidden;
    padding: 0;
  }
}

.source-detail {
  h4 {
    margin: 0 0 8px;
    font-size: 15px;
    color: #303133;
    font-weight: 600;
  }

  .source-relevance {
    font-size: 13px;
    color: #909399;
    margin: 0;
  }

  .source-content {
    font-size: 14px;
    line-height: 1.7;
    color: #606266;
    white-space: pre-wrap;
    padding: 16px;
    background-color: #f5f7fa;
    border-radius: 4px;
    max-height: 400px;
    overflow-y: auto;
  }
}

::v-deep .source-dialog {
  border-radius: 6px;

  .el-dialog__header {
    background-color: #409eff;
    padding: 14px 20px;
    margin: 0;

    .el-dialog__title {
      color: #fff;
      font-size: 15px;
      font-weight: 600;
    }

    .el-dialog__headerbtn .el-dialog__close {
      color: #fff;
    }
  }

  .el-dialog__body {
    padding: 20px;
  }
}
</style>
