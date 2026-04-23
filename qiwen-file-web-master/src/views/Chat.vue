<template>
  <div class="chat-page">
    <div class="chat-layout">
      <!-- 左侧会话列表 -->
      <div class="session-sidebar">
        <SessionList
          ref="sessionList"
          :sessions="filteredSessions"
          :current-session-id="currentSessionId"
          @create="createSession"
          @select="selectSession"
          @delete="deleteSession"
          @rename="renameSession"
          @export="exportSession"
          @pin="pinSession"
          @delete-kb-sessions="deleteKbSessions"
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
              >
                <span>{{ kb.name }}</span>
                <el-tag
                  v-if="kb.isAuthorized && kb.permission"
                  :type="getPermissionTagType(kb.permission)"
                  size="mini"
                  effect="plain"
                  style="margin-left: 8px;"
                >{{ getPermissionLabel(kb.permission) }}</el-tag>
                <el-tag
                  v-else-if="isKbOwner(kb)"
                  size="mini"
                  effect="plain"
                  style="margin-left: 8px;"
                >所有者</el-tag>
              </el-option>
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

        <!-- 参数配置面板 - 自由度驱动 -->
        <transition name="panel-slide">
          <div v-if="canAdjustParams && paramPanelExpanded" class="param-panel">
            <div class="param-panel-content">
              <!-- 自由度选择器 -->
              <div class="freedom-selector">
                <div class="freedom-label">
                  <i class="el-icon-magic-stick"></i>
                  <span>自由度</span>
                  <el-tag size="mini" :type="getFreedomTagType(selectedFreedomLevel)" effect="dark">
                    {{ freedomPresets[selectedFreedomLevel]?.label || '自定义' }}
                  </el-tag>
                </div>
                <el-select
                  v-model="selectedFreedomLevel"
                  placeholder="选择自由度级别"
                  size="small"
                  class="freedom-select"
                  @change="onFreedomLevelChange"
                >
                  <el-option
                    v-for="(preset, key) in freedomPresets"
                    :key="key"
                    :label="preset.label"
                    :value="key"
                  >
                    <div class="freedom-option">
                      <span>{{ preset.label }}</span>
                      <span class="option-desc">{{ getFreedomDescription(key) }}</span>
                    </div>
                  </el-option>
                  <el-option label="自定义" value="custom"></el-option>
                </el-select>

                <!-- 当前参数预览 -->
                <div class="current-params-preview">
                  <div class="preview-item" v-if="selectedFreedomLevel !== 'custom'">
                    <span class="preview-label">温度</span>
                    <span class="preview-value">{{ inferenceParams.temperature }}</span>
                  </div>
                  <div class="preview-item" v-if="selectedFreedomLevel !== 'custom'">
                    <span class="preview-label">Top-P</span>
                    <span class="preview-value">{{ inferenceParams.top_p }}</span>
                  </div>
                  <div class="preview-item">
                    <span class="preview-label">最大Token</span>
                    <span class="preview-value">{{ inferenceParams.max_tokens }}</span>
                  </div>
                </div>
              </div>

              <el-button
                size="mini"
                type="text"
                @click="resetParams"
                style="align-self: flex-end;"
              >恢复默认</el-button>
            </div>
          </div>
        </transition>

        <!-- 自定义参数弹窗 -->
        <el-dialog
          title="自定义推理参数"
          :visible.sync="customParamsDialogVisible"
          width="520px"
          custom-class="custom-params-dialog"
          :close-on-click-modal="false"
        >
          <div class="custom-params-content">
            <div class="custom-param-item">
              <div class="custom-param-label">
                <span>温度 (Temperature)</span>
                <span class="param-value-display">{{ userChatConfig.customParams.temperature }}</span>
              </div>
              <el-slider
                v-model="userChatConfig.customParams.temperature"
                :min="0"
                :max="2"
                :step="0.1"
                :show-tooltip="false"
                :format-tooltip="(val) => val.toFixed(1)"
              ></el-slider>
              <div class="param-hint">值越高，输出越随机；值越低，输出越确定</div>
            </div>

            <div class="custom-param-item">
              <div class="custom-param-label">
                <span>Top P</span>
                <span class="param-value-display">{{ userChatConfig.customParams.top_p }}</span>
              </div>
              <el-slider
                v-model="userChatConfig.customParams.top_p"
                :min="0"
                :max="1"
                :step="0.05"
                :show-tooltip="false"
                :format-tooltip="(val) => val.toFixed(2)"
              ></el-slider>
              <div class="param-hint">控制采样范围，值越小越保守</div>
            </div>

            <div class="custom-param-item">
              <div class="custom-param-label">
                <span>存在处罚 (Presence Penalty)</span>
                <span class="param-value-display">{{ userChatConfig.customParams.presence_penalty }}</span>
              </div>
              <el-slider
                v-model="userChatConfig.customParams.presence_penalty"
                :min="0"
                :max="2"
                :step="0.1"
                :show-tooltip="false"
                :format-tooltip="(val) => val.toFixed(1)"
              ></el-slider>
              <div class="param-hint">惩罚已出现的主题，鼓励新内容</div>
            </div>

            <div class="custom-param-item">
              <div class="custom-param-label">
                <span>频率处罚 (Frequency Penalty)</span>
                <span class="param-value-display">{{ userChatConfig.customParams.frequency_penalty }}</span>
              </div>
              <el-slider
                v-model="userChatConfig.customParams.frequency_penalty"
                :min="0"
                :max="2"
                :step="0.1"
                :show-tooltip="false"
                :format-tooltip="(val) => val.toFixed(1)"
              ></el-slider>
              <div class="param-hint">惩罚重复的词语，提高多样性</div>
            </div>

            <div class="custom-param-item">
              <div class="custom-param-label">
                <span>最大 Token 数</span>
              </div>
              <el-input-number
                v-model="userChatConfig.customParams.max_tokens"
                :min="1"
                :max="4096"
                :step="64"
                size="small"
                style="width: 100%"
              ></el-input-number>
              <div class="param-hint">限制生成文本的最大长度</div>
            </div>
          </div>

          <span slot="footer" class="dialog-footer">
            <el-button @click="customParamsDialogVisible = false" size="small">取消</el-button>
            <el-button type="primary" @click="saveCustomParams" size="small">保存并应用</el-button>
          </span>
        </el-dialog>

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
                @source-locate="locateSource"
                @regenerate="handleRegenerate"
                @feedback="handleFeedback"
              />
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import chatApi from '@/request/chat'
import knowledgeApi from '@/request/knowledge'
import SessionList from '@/components/chat/SessionList.vue'
import MessageList from '@/components/chat/MessageList.vue'
import fileFunction from '@/libs/globalFunction/file.js'
import { officeFileType, fileSuffixCodeModeMap, markdownFileType } from '@/libs/map.js'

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
      freedomPresets: {
        'precise': { label: '精确', temperature: 0.2, top_p: 0.1, presence_penalty: 0.3, frequency_penalty: 0.3 },
        'balanced': { label: '平衡', temperature: 0.7, top_p: 0.9, presence_penalty: 0.1, frequency_penalty: 0.1 },
        'creative': { label: '即兴创作', temperature: 1.2, top_p: 0.95, presence_penalty: 0, frequency_penalty: 0 }
      },
      selectedFreedomLevel: 'precise',
      customParamsDialogVisible: false,
      userChatConfig: {
        freedomLevel: 'precise',
        customParams: {
          temperature: 0.7,
          top_p: 0.9,
          presence_penalty: 0.1,
          frequency_penalty: 0.1,
          max_tokens: 2048
        }
      },
      quickQuestions: []
    }
  },
  computed: {
    ...mapGetters(['userInfo', 'isAdmin', 'isDoctor']),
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
      if (newKbId) {
        this.ensureAssistantForKb(newKbId)
      }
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
      this.loadQuickQuestions(newKbId)
    }
  },
  methods: {
    async ensureAssistantForKb(kbId) {
      try {
        const res = await chatApi.ensureAssistant(kbId)
        if (res.success || res.code === 0 || res.code === 200) {
          if (res.data && res.data.created) {
            this.$message.success(`已为知识库「${res.data.kbName || kbId}」创建对话助手`)
          }
        }
      } catch (e) {
        console.warn('确保Assistant存在时出错:', e)
      }
    },
    async loadQuickQuestions(kbId) {
      if (!kbId) {
        this.quickQuestions = []
        return
      }
      try {
        const res = await knowledgeApi.getChatConfig(kbId)
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          const config = res.data
          if (config.quickQuestionMode === 'manual' && config.quickQuestions && config.quickQuestions.length > 0) {
            this.quickQuestions = config.quickQuestions.filter(q => q && q.trim())
          } else if (config.suggestQuestion) {
            this.quickQuestions = []
          } else {
            this.quickQuestions = []
          }
        } else {
          this.quickQuestions = []
        }
      } catch (e) {
        console.error('加载快速问题失败:', e)
        this.quickQuestions = []
      }
    },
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
      this.selectedFreedomLevel = 'precise'
      this.inferenceParams = { ...this.defaultInferenceParams }
      this.userChatConfig.freedomLevel = 'precise'
      this.saveUserChatConfig()
    },
    onFreedomLevelChange(level) {
      if (level === 'custom') {
        this.openCustomParamsDialog()
      } else {
        this.applyFreedomPreset(level)
        this.userChatConfig.freedomLevel = level
        this.saveUserChatConfig()
      }
    },
    openCustomParamsDialog() {
      this.customParamsDialogVisible = true
    },
    saveCustomParams() {
      const custom = this.userChatConfig.customParams
      this.inferenceParams.temperature = custom.temperature
      this.inferenceParams.top_p = custom.top_p
      this.inferenceParams.max_tokens = custom.max_tokens
      this.selectedFreedomLevel = 'custom'
      this.userChatConfig.freedomLevel = 'custom'
      this.customParamsDialogVisible = false
      this.saveUserChatConfig()
      this.$message.success('自定义参数已保存并应用')
    },
    applyFreedomPreset(level) {
      const preset = this.freedomPresets[level]
      if (preset) {
        this.inferenceParams.temperature = preset.temperature
        this.inferenceParams.top_p = preset.top_p
        this.inferenceParams.max_tokens = 2048
      }
    },
    getFreedomTagType(level) {
      const typeMap = {
        'precise': '',
        'balanced': 'success',
        'creative': 'warning',
        'custom': 'danger'
      }
      return typeMap[level] || 'info'
    },
    getFreedomDescription(key) {
      const descMap = {
        'precise': '低随机性，适合事实性问答',
        'balanced': '平衡模式，适合大多数场景',
        'creative': '高创造性，适合创意写作'
      }
      return descMap[key] || ''
    },
    loadUserChatConfig() {
      try {
        const saved = localStorage.getItem('userChatConfig')
        if (saved) {
          const config = JSON.parse(saved)
          this.userChatConfig = { ...this.userChatConfig, ...config }
          this.selectedFreedomLevel = config.freedomLevel || 'precise'
          if (config.customParams) {
            this.userChatConfig.customParams = { ...this.userChatConfig.customParams, ...config.customParams }
          }
          if (this.selectedFreedomLevel !== 'custom') {
            this.applyFreedomPreset(this.selectedFreedomLevel)
          } else {
            const custom = this.userChatConfig.customParams
            this.inferenceParams.temperature = custom.temperature
            this.inferenceParams.top_p = custom.top_p
            this.inferenceParams.max_tokens = custom.max_tokens
          }
        } else {
          this.applyFreedomPreset('precise')
        }
      } catch (e) {
        console.error('加载用户配置失败:', e)
        this.applyFreedomPreset('precise')
      }
    },
    async saveUserChatConfig() {
      try {
        localStorage.setItem('userChatConfig', JSON.stringify(this.userChatConfig))
      } catch (e) {
        console.error('保存用户配置失败:', e)
      }
    },
    async loadData() {
      try {
        const [kbRes, sessionRes] = await Promise.all([
          knowledgeApi.getKbList({ currentPage: 1, pageCount: 100 }),
          chatApi.getSessions({})
        ])

        if (kbRes.success || kbRes.code === 0 || kbRes.code === 200) {
          const allKbs = (kbRes.data?.list || kbRes.data || [])
          const kbArray = Array.isArray(allKbs) ? allKbs : []
          this.knowledgeBaseList = kbArray
            .filter(kb => {
              if (this.isAdmin) return true
              if (String(kb.ownerId) === String(this.userInfo?.userId)) return true
              if (kb.visibility === 'public') return true
              if (kb.isAuthorized && kb.permission) return true
              return false
            })
            .map(kb => ({
              ...kb,
              id: kb.kbId,
              isAuthorized: !!kb.isAuthorized,
              permission: kb.permission || null
            }))
          if (this.knowledgeBaseList.length > 0) {
            const queryKbId = this.$route.query.kbId
            if (queryKbId && this.knowledgeBaseList.some(kb => kb.id === queryKbId)) {
              this.selectedKB = queryKbId
            } else {
              this.selectedKB = this.knowledgeBaseList[0].id
            }
            this.loadQuickQuestions(this.selectedKB)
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
              sources: typeof chat.sources === 'string' ? (function() { try { return JSON.parse(chat.sources) } catch(e) { return [] } })() : (chat.sources || []),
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
          
          if (this.$refs.sessionList && session.kbId) {
            this.$nextTick(() => {
              this.$refs.sessionList.expandGroup(session.kbId)
            })
          }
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

    async deleteKbSessions({ kbName, sessions }) { // eslint-disable-line no-unused-vars
      try {
        const deletePromises = sessions.map(session =>
          chatApi.deleteSession(session.id).catch(() => null)
        )
        await Promise.all(deletePromises)

        const deletedIds = new Set(sessions.map(s => s.id))
        this.sessions = this.sessions.filter(s => !deletedIds.has(s.id))

        sessions.forEach(session => {
          this.$delete(this.messages, session.id)
        })

        if (deletedIds.has(this.currentSessionId)) {
          if (this.sessions.length > 0) {
            this.currentSessionId = this.sessions[0].id
          } else {
            this.currentSessionId = ''
          }
        }

        this.$message.success(`已删除"${kbName}"下的 ${sessions.length} 个对话`)
      } catch (e) {
        this.$message.error('批量删除失败')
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
        id: `msg_user_${Date.now()}_${Math.random().toString(36).substr(2, 4)}`,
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
        id: `msg_ai_${Date.now()}_${Math.random().toString(36).substr(2, 4)}`,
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
          },
          (sourcesData) => {
            try {
              const parsedSources = JSON.parse(sourcesData)
              aiMessage.sources = parsedSources
            } catch (e) {
              console.error('解析引用来源失败:', e)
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
      if (source.previewable && source.userFileId) {
        this.previewSource(source)
      } else if (source.filePath) {
        this.locateSource(source)
      }
    },

    previewSource(source) {
      const row = {
        userFileId: source.userFileId,
        fileId: source.fileId,
        fileName: source.fileName,
        filePath: source.filePath,
        extendName: source.extendName,
        isDir: 0,
        deleteFlag: 0
      }
      const ext = (source.extendName || '').toLowerCase()
      const PIC = ['png', 'jpg', 'jpeg', 'gif', 'svg']
      if (PIC.includes(ext)) {
        fileFunction.handleImgPreview(0, row, [row])
      } else if (officeFileType.includes(ext)) {
        fileFunction.getFileOnlineViewPathByOffice(row)
      } else if (ext === 'pdf') {
        window.open(fileFunction.getViewFilePath(row), '_blank')
      } else if (fileSuffixCodeModeMap.has(ext) || (ext === '')) {
        this.$openBox.codePreview({ fileInfo: row, isEdit: false })
      } else if (markdownFileType.includes(ext)) {
        this.$openBox.markdownPreview({ fileInfo: row, editable: false })
      } else if (ext === 'mp4') {
        fileFunction.handleVideoPreview(0, row, [row])
      } else if (['mp3', 'flac'].includes(ext)) {
        fileFunction.handleAudioPreview(0, row, [row])
      } else {
        this.locateSource(source)
      }
    },

    locateSource(source) {
      this.$router.push({
        path: '/',
        query: {
          filePath: encodeURIComponent(source.filePath || ''),
          fileType: '0'
        }
      })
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
    },
    isKbOwner(kb) {
      if (!kb) return false
      return String(kb.ownerId) === String(this.userInfo?.userId)
    },
    getPermissionTagType(permission) {
      const typeMap = {
        'query_only': 'info',
        'read': '',
        'full': 'success',
        'collaborate': 'warning'
      }
      return typeMap[permission] || 'info'
    },
    getPermissionLabel(permission) {
      const labelMap = {
        'query_only': '仅提问',
        'read': '标准访问',
        'full': '完整访问',
        'collaborate': '协作管理'
      }
      return labelMap[permission] || '已授权'
    }
  },
  mounted() {
    this.loadData()
    this.loadAdjustableParams()
    this.loadUserChatConfig()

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

  .freedom-selector {
    flex: 1;
    min-width: 320px;
    max-width: 600px;

    .freedom-label {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 10px;
      font-size: 14px;
      font-weight: 600;
      color: #303133;

      i {
        color: #409eff;
        font-size: 16px;
      }
    }

    .freedom-select {
      width: 200px;

      ::v-deep .el-input__inner {
        background-color: #fff;
        border: 1px solid #dcdfe6;
        font-weight: 500;
        transition: all 0.2s;

        &:focus {
          border-color: #409eff;
          box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
        }
      }
    }

    .current-params-preview {
      display: flex;
      gap: 20px;
      margin-top: 12px;
      padding: 10px 14px;
      background-color: #f5f7fa;
      border-radius: 4px;
      border: 1px solid #ebeef5;

      .preview-item {
        display: flex;
        align-items: center;
        gap: 6px;

        .preview-label {
          font-size: 12px;
          color: #909399;
        }

        .preview-value {
          font-size: 13px;
          font-weight: 600;
          color: #409eff;
        }
      }
    }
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

.panel-slide-enter-active,
.panel-slide-leave-active {
  transition: all 0.3s ease;
  max-height: 300px;
  overflow: hidden;
}

.panel-slide-enter,
.panel-slide-leave-to {
  max-height: 0;
  opacity: 0;
  transform: translateY(-10px);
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

::v-deep .custom-params-dialog {
  border-radius: 8px;

  .el-dialog__header {
    padding: 16px 20px;
    border-bottom: 1px solid #ebeef5;
    background-color: #fafafa;

    .el-dialog__title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }

  .el-dialog__body {
    padding: 24px 20px;
  }

  .el-dialog__footer {
    padding: 14px 20px;
    border-top: 1px solid #ebeef5;
    background-color: #fafafa;
  }
}

.freedom-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;

  .option-desc {
    font-size: 12px;
    color: #909399;
    margin-left: 12px;
  }
}

.custom-params-content {
  .custom-param-item {
    margin-bottom: 22px;

    &:last-child {
      margin-bottom: 0;
    }

    .custom-param-label {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
      font-size: 13px;
      font-weight: 500;
      color: #303133;

      .param-value-display {
        font-weight: 600;
        color: #409eff;
        font-size: 14px;
        min-width: 40px;
        text-align: right;
      }
    }

    ::v-deep .el-slider__runway {
      height: 6px;
      border-radius: 3px;
    }

    ::v-deep .el-slider__bar {
      height: 6px;
      border-radius: 3px;
      background-color: #409eff;
    }

    ::v-deep .el-slider__button {
      width: 14px;
      height: 14px;
      border: 2px solid #409eff;
      transition: all 0.2s;
    }

    ::v-deep .el-slider__button:hover {
      transform: scale(1.2);
    }

    .param-hint {
      margin-top: 6px;
      font-size: 11px;
      color: #909399;
      line-height: 1.4;
    }
  }
}

.chat-input-area,
.ai-message-content,
.source-item,
.quick-questions {
  -webkit-user-select: text;
  -moz-user-select: text;
  -ms-user-select: text;
  user-select: text;
}
</style>
