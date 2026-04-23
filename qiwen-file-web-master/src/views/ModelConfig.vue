<template>
  <div class="model-config">
    <div class="config-header">
      <h2>模型配置</h2>
      <p>配置智能问答使用的LLM模型和对话参数，设置后对所有对话生效</p>
    </div>

    <el-tabs v-model="activeTab" class="config-tabs">
      <el-tab-pane v-if="!isPatient" name="model">
        <span slot="label"><i class="el-icon-magic-stick"></i> 模型与提示词</span>
        <div class="config-section">
          <div class="priority-tip">
            <i class="el-icon-info"></i>
            此页面配置的是用户个人默认参数，优先级高于系统默认和知识库配置。各知识库可在知识库管理中设置独立的对话参数。
          </div>
          <el-form :model="llmConfig" label-width="120px">
            <div class="form-section">
              <div class="section-title">
                <i class="el-icon-magic-stick"></i>
                LLM 模型
              </div>
              <el-form-item label="模型提供商">
                <el-select v-model="llmConfig.provider" @change="handleProviderChange" style="width: 100%">
                  <el-option
                    v-for="provider in llmProviders"
                    :key="provider.value"
                    :label="provider.label"
                    :value="provider.value"
                  >
                    <span>{{ provider.label }}</span>
                    <span style="float: right; color: #8492a6; font-size: 12px">
                      {{ provider.models.length }} 个模型
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>

              <el-form-item label="模型选择">
                <el-select v-model="llmConfig.model" style="width: 100%">
                  <el-option
                    v-for="model in currentModels"
                    :key="model"
                    :label="model"
                    :value="model"
                  ></el-option>
                </el-select>
              </el-form-item>

              <el-form-item label="API Key">
                <el-input
                  v-model="llmConfig.apiKey"
                  type="password"
                  show-password
                  placeholder="请输入 API Key"
                ></el-input>
              </el-form-item>

              <el-form-item label="API Base URL">
                <el-input
                  v-model="llmConfig.baseUrl"
                  placeholder="可选，自定义 API 地址"
                ></el-input>
              </el-form-item>
            </div>

            <div class="form-section">
              <div class="section-title">
                <i class="el-icon-chat-line-round"></i>
                提示词配置
              </div>
              <el-form-item label="提示词模板">
                <el-input
                  v-model="promptConfig.systemPrompt"
                  type="textarea"
                  :rows="4"
                  placeholder="设置 AI 助手的角色和行为，需包含 {knowledge} 变量"
                ></el-input>
                <div class="param-hint">自定义系统提示词，定义 AI 助手的角色、专业领域和回答风格</div>
              </el-form-item>

              <el-form-item label="助理描述">
                <el-input v-model="promptConfig.description" placeholder="可选，AI助理的描述信息"></el-input>
                <div class="param-hint">AI助理的描述信息，用于标识助理的用途</div>
              </el-form-item>

              <el-form-item label="开场白">
                <el-input v-model="promptConfig.opener" placeholder="可选，用户开始对话时的欢迎语"></el-input>
                <div class="param-hint">用户开始对话时AI自动发送的欢迎语</div>
              </el-form-item>

              <el-form-item label="空回复">
                <el-input v-model="promptConfig.emptyResponse" placeholder="可选，知识库中未找到相关内容时的回复"></el-input>
                <div class="param-hint">当知识库中未找到相关内容时的回复</div>
              </el-form-item>

              <el-form-item label="医疗领域提示">
                <el-switch v-model="promptConfig.enableMedicalPrompt"></el-switch>
                <div class="param-hint">启用后将自动添加医疗领域的专业提示</div>
              </el-form-item>

              <el-form-item v-if="promptConfig.enableMedicalPrompt" label="医疗提示词">
                <el-input
                  v-model="promptConfig.medicalPrompt"
                  type="textarea"
                  :rows="3"
                  placeholder="医疗领域专业提示"
                ></el-input>
              </el-form-item>
            </div>

            <el-form-item>
              <el-button type="primary" @click="testLLMConnection" :loading="testing">
                测试连接
              </el-button>
              <el-button type="success" @click="saveModelConfig">保存配置</el-button>
            </el-form-item>
            <el-form-item v-if="testResult">
              <el-alert
                :title="testResult.success ? '连接成功' : '连接失败'"
                :type="testResult.success ? 'success' : 'error'"
                :description="testResult.message"
                show-icon
                :closable="false"
              >
                <template v-if="testResult.success">
                  <div class="test-result-detail">
                    <span>响应时间: {{ testResult.responseTime }}ms</span>
                    <span v-if="testResult.responsePreview" style="margin-left: 16px">预览: {{ testResult.responsePreview }}</span>
                  </div>
                </template>
              </el-alert>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="检索配置" name="retrieval">
        <span slot="label"><i class="el-icon-search"></i> 检索配置</span>
        <div class="config-section">
          <el-form :model="retrievalConfig" label-width="140px">
            <div class="form-section">
              <div class="section-title">
                <i class="el-icon-search"></i>
                检索参数
              </div>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="检索数量 Top N">
                    <el-input-number v-model="retrievalConfig.topN" :min="1" :max="20" style="width: 100%"></el-input-number>
                    <div class="param-hint">检索返回的结果数量</div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="检索参数 Top K">
                    <el-input-number v-model="retrievalConfig.topK" :min="1" :max="2048" style="width: 100%"></el-input-number>
                    <div class="param-hint">检索时的搜索范围参数</div>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="相似度阈值">
                    <el-slider v-model="retrievalConfig.similarityThreshold" :min="0" :max="1" :step="0.05" show-input></el-slider>
                    <div class="param-hint">低于此阈值的结果将被过滤</div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="向量相似度权重">
                    <el-slider v-model="retrievalConfig.vectorSimilarityWeight" :min="0" :max="1" :step="0.05" show-input></el-slider>
                    <div class="param-hint">向量检索与关键词检索的权重比例</div>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>

            <el-form-item>
              <el-button type="primary" @click="saveRetrievalConfig">保存配置</el-button>
              <el-button @click="resetRetrievalConfig">重置默认</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="生成配置" name="generation">
        <span slot="label"><i class="el-icon-odometer"></i> 生成配置</span>
        <div class="config-section">
          <el-form :model="generationConfig" label-width="120px">
            <div class="form-section">
              <div class="section-title">
                <i class="el-icon-odometer"></i>
                生成参数
              </div>
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="Temperature">
                    <el-slider
                      v-model="generationConfig.temperature"
                      :min="0"
                      :max="2"
                      :step="0.1"
                      show-input
                    ></el-slider>
                    <div class="param-hint">控制输出随机性，值越高越随机</div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="Top P">
                    <el-slider
                      v-model="generationConfig.topP"
                      :min="0"
                      :max="1"
                      :step="0.05"
                      show-input
                    ></el-slider>
                    <div class="param-hint">核采样参数，控制输出多样性</div>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="Top K">
                    <el-input-number
                      v-model="generationConfig.topK"
                      :min="1"
                      :max="100"
                      style="width: 100%"
                    ></el-input-number>
                    <div class="param-hint">限制每步考虑的词汇数量</div>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="最大 Token 数">
                    <el-input-number
                      v-model="generationConfig.maxTokens"
                      :min="100"
                      :max="32000"
                      :step="100"
                      style="width: 100%"
                    ></el-input-number>
                    <div class="param-hint">限制单次回答的最大Token数</div>
                  </el-form-item>
                </el-col>
              </el-row>
            </div>

            <el-form-item>
              <el-button type="primary" @click="saveGenerationConfig">保存配置</el-button>
              <el-button @click="resetGenerationConfig">重置默认</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="快速问题" name="quickQuestion">
        <span slot="label"><i class="el-icon-chat-dot-round"></i> 快速问题</span>
        <div class="config-section">
          <el-form :model="quickQuestionConfig" label-width="120px">
            <div class="form-section">
              <div class="section-title">
                <i class="el-icon-chat-line-round"></i>
                快速问题设置
              </div>
              <div class="param-hint" style="margin-bottom: 16px">手动添加快速问题，用户在对话时可快速选择预设问题</div>
              <el-form-item v-for="(q, index) in quickQuestionConfig.questions" :key="index" :label="'问题' + (index + 1)">
                <div style="display: flex; gap: 8px;">
                  <el-input v-model="quickQuestionConfig.questions[index]" placeholder="请输入快速问题" style="flex: 1" />
                  <el-button type="danger" icon="el-icon-delete" circle size="mini" @click="removeQuickQuestion(index)" :disabled="quickQuestionConfig.questions.length <= 1"></el-button>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" plain size="small" icon="el-icon-plus" @click="addQuickQuestion" :disabled="quickQuestionConfig.questions.length >= 5">添加问题</el-button>
                <span class="param-hint" style="margin-left: 8px">最多5个问题</span>
              </el-form-item>
            </div>

            <el-form-item>
              <el-button type="primary" @click="saveQuickQuestionConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import modelApi from '@/request/model'
import systemConfigApi from '@/request/systemConfig'
import { llmProviders as defaultLlmProviders } from '@/data/ragConfig'
import { mapGetters } from 'vuex'

export default {
  name: 'ModelConfig',
  data() {
    return {
      activeTab: 'model',
      testing: false,
      llmProviders: defaultLlmProviders,
      testResult: null,
      llmConfig: {
        provider: 'openai',
        model: 'gpt-3.5-turbo',
        apiKey: '',
        baseUrl: ''
      },
      promptConfig: {
        systemPrompt: '你是一个专业的医疗助手，基于提供的医学知识库回答用户问题。',
        description: '',
        opener: '',
        emptyResponse: '',
        enableMedicalPrompt: true,
        medicalPrompt: '请注意：你的回答应该基于循证医学，如果不确定，请建议用户咨询专业医生。'
      },
      retrievalConfig: {
        topN: 6,
        topK: 5,
        similarityThreshold: 0.1,
        vectorSimilarityWeight: 0.3
      },
      generationConfig: {
        temperature: 0.7,
        topP: 0.9,
        topK: 10,
        maxTokens: 2048
      },
      quickQuestionConfig: {
        questions: ['']
      }
    }
  },
  computed: {
    ...mapGetters(['userInfo']),
    isPatient() {
      return this.userInfo && this.userInfo.role === 'patient'
    },
    currentModels() {
      const provider = this.llmProviders.find(p => p.value === this.llmConfig.provider)
      return provider ? provider.models : []
    }
  },
  created() {
    if (this.isPatient) {
      this.activeTab = 'retrieval'
    }
    this.loadConfig()
    if (!this.isPatient) {
      this.loadAvailableModels()
    }
  },
  methods: {
    async loadConfig() {
      if (!this.isPatient) {
        try {
          const res = await modelApi.getModelConfig()
          if ((res.success || res.code === 0 || res.code === 200) && res.data) {
            if (res.data.llm) {
              this.llmConfig = {
                ...this.llmConfig,
                provider: res.data.llm.provider || 'openai',
                model: res.data.llm.model || 'gpt-3.5-turbo'
              }
              this.generationConfig = {
                temperature: res.data.llm.temperature || 0.7,
                topP: res.data.llm.topP || 0.9,
                topK: res.data.llm.topK || 10,
                maxTokens: res.data.llm.maxTokens || 2048
              }
            }
          }
        } catch (e) {
          console.error('加载配置失败:', e)
        }
        try {
          const configRes = await systemConfigApi.getSystemConfigByGroup('ragflow')
          if ((configRes.success || configRes.code === 0 || configRes.code === 200) && configRes.data) {
            const data = configRes.data
            if (data.default_llm_model) this.llmConfig.model = data.default_llm_model
            if (data.default_temperature !== undefined) this.generationConfig.temperature = parseFloat(data.default_temperature)
            if (data.default_top_p !== undefined) this.generationConfig.topP = parseFloat(data.default_top_p)
            if (data.default_max_tokens !== undefined) this.generationConfig.maxTokens = parseInt(data.default_max_tokens)
            if (data.default_top_k !== undefined) this.generationConfig.topK = parseInt(data.default_top_k)
            if (data.default_prompt_template) this.promptConfig.systemPrompt = data.default_prompt_template
          }
        } catch (e) {
          console.error('加载系统配置失败:', e)
        }
      }
      try {
        const userConfigRes = await this.$http.get('/api/chat/user-config')
        if ((userConfigRes.data?.success || userConfigRes.data?.code === 0 || userConfigRes.data?.code === 200) && userConfigRes.data?.data) {
          const userConfigs = userConfigRes.data.data.userConfigs || {}
          if (userConfigs.llm_model) this.llmConfig.model = userConfigs.llm_model
          if (userConfigs.temperature !== undefined) this.generationConfig.temperature = parseFloat(userConfigs.temperature)
          if (userConfigs.top_p !== undefined) this.generationConfig.topP = parseFloat(userConfigs.top_p)
          if (userConfigs.top_k !== undefined) this.generationConfig.topK = parseInt(userConfigs.top_k)
          if (userConfigs.max_tokens !== undefined) this.generationConfig.maxTokens = parseInt(userConfigs.max_tokens)
          if (userConfigs.prompt_template) this.promptConfig.systemPrompt = userConfigs.prompt_template
          if (userConfigs.top_n !== undefined) this.retrievalConfig.topN = parseInt(userConfigs.top_n)
          if (userConfigs.retrieval_top_k !== undefined) this.retrievalConfig.topK = parseInt(userConfigs.retrieval_top_k)
          if (userConfigs.similarity_threshold !== undefined) this.retrievalConfig.similarityThreshold = parseFloat(userConfigs.similarity_threshold)
          if (userConfigs.vector_similarity_weight !== undefined) this.retrievalConfig.vectorSimilarityWeight = parseFloat(userConfigs.vector_similarity_weight)
          if (userConfigs.description) this.promptConfig.description = userConfigs.description
          if (userConfigs.opener) this.promptConfig.opener = userConfigs.opener
          if (userConfigs.empty_response) this.promptConfig.emptyResponse = userConfigs.empty_response
        }
      } catch (e) {
        console.error('加载用户配置失败:', e)
      }
    },

    handleProviderChange() {
      const provider = this.llmProviders.find(p => p.value === this.llmConfig.provider)
      if (provider && provider.models.length > 0) {
        this.llmConfig.model = provider.models[0]
      }
      this.testResult = null
    },

    async testLLMConnection() {
      if (this.llmConfig.provider === 'ollama' && !this.llmConfig.baseUrl) {
        this.$message.warning('请先输入 Ollama API 地址')
        return
      }
      if (this.llmConfig.provider !== 'ollama' && !this.llmConfig.apiKey) {
        this.$message.warning('请先输入 API Key')
        return
      }

      this.testing = true
      this.testResult = null
      try {
        const res = await modelApi.testModelConnection({
          provider: this.llmConfig.provider,
          modelName: this.llmConfig.model,
          apiUrl: this.llmConfig.baseUrl,
          apiKey: this.llmConfig.apiKey
        })
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.testResult = res.data
          if (res.data.success) {
            this.$message.success(`连接测试成功！响应时间: ${res.data.responseTime}ms`)
          } else {
            this.$message.error(res.data.message || '连接测试失败')
          }
        } else {
          this.$message.error(res.message || '连接测试失败')
        }
      } catch (error) {
        this.$message.error('连接测试失败：' + error.message)
      } finally {
        this.testing = false
      }
    },

    async saveModelConfig() {
      try {
        const userConfigMap = {
          llm_model: this.llmConfig.model,
          llm_provider: this.llmConfig.provider,
          llm_api_key: this.llmConfig.apiKey,
          llm_base_url: this.llmConfig.baseUrl,
          prompt_template: this.promptConfig.systemPrompt,
          description: this.promptConfig.description,
          opener: this.promptConfig.opener,
          empty_response: this.promptConfig.emptyResponse
        }
        await this.saveUserConfigs(userConfigMap)
        this.$message.success('模型与提示词配置已保存')
        this.$emit('config-saved', { type: 'model' })
      } catch (e) {
        this.$message.error('保存配置失败')
      }
    },

    async saveRetrievalConfig() {
      try {
        const userConfigMap = {
          top_n: String(this.retrievalConfig.topN),
          retrieval_top_k: String(this.retrievalConfig.topK),
          similarity_threshold: String(this.retrievalConfig.similarityThreshold),
          vector_similarity_weight: String(this.retrievalConfig.vectorSimilarityWeight)
        }
        await this.saveUserConfigs(userConfigMap)
        this.$message.success('检索配置已保存')
        this.$emit('config-saved', { type: 'retrieval' })
      } catch (e) {
        this.$message.error('保存检索配置失败')
      }
    },

    resetRetrievalConfig() {
      this.retrievalConfig = {
        topN: 6,
        topK: 5,
        similarityThreshold: 0.1,
        vectorSimilarityWeight: 0.3
      }
      this.$message.success('已重置为默认配置')
    },

    async saveGenerationConfig() {
      try {
        const userConfigMap = {
          temperature: String(this.generationConfig.temperature),
          top_p: String(this.generationConfig.topP),
          top_k: String(this.generationConfig.topK),
          max_tokens: String(this.generationConfig.maxTokens)
        }
        await this.saveUserConfigs(userConfigMap)
        this.$message.success('生成配置已保存')
        this.$emit('config-saved', { type: 'generation' })
      } catch (e) {
        this.$message.error('保存生成配置失败')
      }
    },

    resetGenerationConfig() {
      this.generationConfig = {
        temperature: 0.7,
        topP: 0.9,
        topK: 10,
        maxTokens: 2048
      }
      this.$message.success('已重置为默认配置')
    },

    addQuickQuestion() {
      if (this.quickQuestionConfig.questions.length < 5) {
        this.quickQuestionConfig.questions.push('')
      }
    },

    removeQuickQuestion(index) {
      if (this.quickQuestionConfig.questions.length > 1) {
        this.quickQuestionConfig.questions.splice(index, 1)
      }
    },

    async saveQuickQuestionConfig() {
      try {
        const userConfigMap = {
          quick_question_mode: 'manual',
          quick_questions: JSON.stringify(this.quickQuestionConfig.questions.filter(q => q.trim()))
        }
        await this.saveUserConfigs(userConfigMap)
        this.$message.success('快速问题配置已保存')
        this.$emit('config-saved', { type: 'quickQuestion' })
      } catch (e) {
        this.$message.error('保存快速问题配置失败')
      }
    },

    async saveUserConfigs(configMap) {
      try {
        await this.$http.put('/api/chat/user-config', configMap)
      } catch (e) {
        console.error('保存用户配置失败:', e)
        throw e
      }
    },

    async loadAvailableModels() {
      try {
        const res = await modelApi.getAvailableModels()
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          if (res.data.llm && res.data.llm.length > 0) {
            this.llmProviders = res.data.llm.map(item => ({
              value: item.provider,
              label: item.label || item.provider,
              models: item.models || [],
              icon: item.provider
            }))
          }
        }
      } catch (e) {
        console.error('加载可用模型列表失败:', e)
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.model-config {
  padding: 28px 32px;
  background-color: #fff;
  border-radius: 10px;
  min-height: calc(100vh - 120px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

  .config-header {
    margin-bottom: 28px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f0f0f0;

    h2 {
      margin: 0 0 8px;
      font-size: 22px;
      font-weight: 600;
      color: #1a1a1a;
    }

    p {
      margin: 0;
      color: #999;
      font-size: 14px;
    }
  }

  .config-tabs {
    ::v-deep .el-tabs__header {
      margin-bottom: 24px;
      border-bottom: 2px solid #f0f0f0;
    }

    ::v-deep .el-tabs__nav-wrap::after {
      display: none;
    }

    ::v-deep .el-tabs__active-bar {
      height: 3px;
      border-radius: 2px;
      background: linear-gradient(90deg, #409eff, #66b1ff);
    }

    ::v-deep .el-tabs__item {
      font-size: 14px;
      font-weight: 500;
      color: #606266;
      padding: 0 20px;
      height: 44px;
      line-height: 44px;
      transition: all 0.3s ease;

      i {
        margin-right: 5px;
        font-size: 15px;
      }

      &:hover {
        color: #409eff;
      }

      &.is-active {
        color: #409eff;
        font-weight: 600;
      }
    }

    ::v-deep .el-tabs__content {
      padding: 4px 0 0;
    }
  }

  .priority-tip {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 12px 16px;
    margin-bottom: 24px;
    background: linear-gradient(135deg, #ecf5ff 0%, #f0f7ff 100%);
    border-left: 3px solid #409eff;
    border-radius: 6px;
    font-size: 13px;
    color: #506e8a;
    line-height: 1.6;

    i {
      color: #409eff;
      font-size: 15px;
      margin-top: 1px;
      flex-shrink: 0;
    }
  }

  .config-section {
    max-width: 900px;

    .form-section {
      margin-bottom: 24px;
      padding: 24px 28px;
      background: #fafbfc;
      border-radius: 10px;
      border: 1px solid #eeeef0;
      transition: box-shadow 0.2s ease;

      &:hover {
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
      }

      .section-title {
        display: flex;
        align-items: center;
        font-size: 15px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 22px;
        padding-bottom: 14px;
        border-bottom: 1px dashed #e4e7ed;

        i {
          margin-right: 8px;
          color: #409eff;
          font-size: 16px;
        }
      }

      ::v-deep .el-row {
        .el-col {
          &:not(:last-child) .el-form-item {
            margin-right: 0;
          }
        }
      }
    }

    .param-hint {
      font-size: 12px;
      color: #aaa;
      margin-top: 4px;
      line-height: 1.5;
    }

    .test-result-detail {
      margin-top: 8px;
      font-size: 13px;
      color: #606266;
    }

    ::v-deep .el-form-item {
      margin-bottom: 20px;
    }

    ::v-deep .el-form-item__label {
      color: #555;
      font-weight: 500;
    }

    ::v-deep .el-button--primary {
      border-radius: 6px;
      padding: 10px 20px;
    }
  }
}
</style>
