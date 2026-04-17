<template>
  <div class="model-config">
    <div class="config-header">
      <h2>模型配置</h2>
      <p>配置大语言模型和嵌入模型，用于智能问答和文档处理</p>
    </div>

    <el-alert
      title="配置优先级说明"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 20px;"
    >
      <template slot="default">
        注意：此页面配置的是系统级全局默认参数。各知识库可在知识库管理中设置独立的对话参数，
        知识库配置优先级高于此处设置。用户个人配置优先级最高。
      </template>
    </el-alert>

    <el-tabs v-model="activeTab" class="config-tabs">
      <el-tab-pane label="LLM 模型配置" name="llm">
        <div class="config-section">
          <el-form :model="llmConfig" label-width="120px">
            <el-form-item label="模型提供商">
              <el-select v-model="llmConfig.provider" @change="handleProviderChange">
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
              <el-select v-model="llmConfig.model">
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
            
            <el-divider content-position="left">模型参数</el-divider>
            
            <el-form-item label="Temperature">
              <el-slider
                v-model="llmConfig.temperature"
                :min="0"
                :max="2"
                :step="0.1"
                show-input
              ></el-slider>
              <div class="param-hint">控制输出的随机性，值越高输出越随机</div>
            </el-form-item>
            
            <el-form-item label="Top-K">
              <el-input-number
                v-model="llmConfig.topK"
                :min="1"
                :max="100"
              ></el-input-number>
              <div class="param-hint">限制每步考虑的词汇数量</div>
            </el-form-item>
            
            <el-form-item label="Top-P">
              <el-slider
                v-model="llmConfig.topP"
                :min="0"
                :max="1"
                :step="0.05"
                show-input
              ></el-slider>
              <div class="param-hint">核采样参数，控制输出多样性</div>
            </el-form-item>
            
            <el-form-item label="最大 Token">
              <el-input-number
                v-model="llmConfig.maxTokens"
                :min="100"
                :max="32000"
                :step="100"
              ></el-input-number>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="testLLMConnection" :loading="testing">
                测试连接
              </el-button>
              <el-button @click="saveLLMConfig">保存配置</el-button>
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
      
      <el-tab-pane label="嵌入模型配置" name="embedding">
        <div class="config-section">
          <el-form :model="embeddingConfig" label-width="120px">
            <el-form-item label="嵌入模型">
              <el-select v-model="embeddingConfig.model">
                <el-option
                  v-for="model in embeddingModels"
                  :key="model.value"
                  :label="model.label"
                  :value="model.value"
                >
                  <span>{{ model.label }}</span>
                  <span style="float: right; color: #8492a6; font-size: 12px">
                    {{ model.dimension }} 维
                  </span>
                </el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="API Key">
              <el-input
                v-model="embeddingConfig.apiKey"
                type="password"
                show-password
                placeholder="请输入 API Key"
              ></el-input>
            </el-form-item>
            
            <el-divider content-position="left">分块参数</el-divider>
            
            <el-form-item label="Chunk Size">
              <el-input-number
                v-model="embeddingConfig.chunkSize"
                :min="128"
                :max="2048"
                :step="64"
              ></el-input-number>
              <div class="param-hint">每个文本块的最大 Token 数</div>
            </el-form-item>
            
            <el-form-item label="Chunk Overlap">
              <el-input-number
                v-model="embeddingConfig.chunkOverlap"
                :min="0"
                :max="512"
                :step="16"
              ></el-input-number>
              <div class="param-hint">相邻文本块之间的重叠 Token 数</div>
            </el-form-item>
            
            <el-form-item label="分隔符">
              <el-select v-model="embeddingConfig.separator" style="width: 200px">
                <el-option label="双换行符 (\\n\\n)" value="\n\n"></el-option>
                <el-option label="单换行符 (\\n)" value="\n"></el-option>
                <el-option label="句号 (。)" value="。"></el-option>
                <el-option label="段落" value="\n\n\n"></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="testEmbeddingConnection" :loading="testingEmbedding">
                测试连接
              </el-button>
              <el-button @click="saveEmbeddingConfig">保存配置</el-button>
            </el-form-item>
            <el-form-item v-if="embeddingTestResult">
              <el-alert
                :title="embeddingTestResult.success ? '连接成功' : '连接失败'"
                :type="embeddingTestResult.success ? 'success' : 'error'"
                :description="embeddingTestResult.message"
                show-icon
                :closable="false"
              >
                <template v-if="embeddingTestResult.success">
                  <div class="test-result-detail">
                    <span>响应时间: {{ embeddingTestResult.responseTime }}ms</span>
                  </div>
                </template>
              </el-alert>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="系统提示词" name="prompt">
        <div class="config-section">
          <el-form :model="promptConfig" label-width="120px">
            <el-form-item label="系统提示词">
              <el-input
                v-model="promptConfig.systemPrompt"
                type="textarea"
                :rows="6"
                placeholder="设置 AI 助手的角色和行为"
              ></el-input>
              <div class="param-hint">定义 AI 助手的角色、专业领域和回答风格</div>
            </el-form-item>
            
            <el-form-item label="医疗领域提示">
              <el-switch v-model="promptConfig.enableMedicalPrompt"></el-switch>
              <div class="param-hint">启用后将自动添加医疗领域的专业提示</div>
            </el-form-item>
            
            <el-form-item v-if="promptConfig.enableMedicalPrompt">
              <el-input
                v-model="promptConfig.medicalPrompt"
                type="textarea"
                :rows="4"
                placeholder="医疗领域专业提示"
              ></el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="savePromptConfig">保存配置</el-button>
              <el-button @click="resetPromptConfig">重置默认</el-button>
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
import { llmProviders as defaultLlmProviders, embeddingModels as defaultEmbeddingModels } from '@/data/ragConfig'

export default {
  name: 'ModelConfig',
  data() {
    return {
      activeTab: 'llm',
      testing: false,
      testingEmbedding: false,
      llmProviders: defaultLlmProviders,
      embeddingModels: defaultEmbeddingModels,
      testResult: null,
      embeddingTestResult: null,
      llmConfig: {
        provider: 'openai',
        model: 'gpt-3.5-turbo',
        apiKey: '',
        baseUrl: '',
        temperature: 0.7,
        topK: 10,
        topP: 0.9,
        maxTokens: 2048
      },
      embeddingConfig: {
        provider: 'openai',
        model: 'text-embedding-ada-002',
        apiKey: '',
        baseUrl: '',
        chunkSize: 512,
        chunkOverlap: 50,
        separator: '\n\n'
      },
      promptConfig: {
        systemPrompt: '你是一个专业的医疗助手，基于提供的医学知识库回答用户问题。',
        enableMedicalPrompt: true,
        medicalPrompt: '请注意：你的回答应该基于循证医学，如果不确定，请建议用户咨询专业医生。'
      }
    }
  },
  computed: {
    currentModels() {
      const provider = this.llmProviders.find(p => p.value === this.llmConfig.provider)
      return provider ? provider.models : []
    }
  },
  created() {
    this.loadConfig()
    this.loadAvailableModels()
  },
  methods: {
    async loadConfig() {
      try {
        const res = await modelApi.getModelConfig()
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          if (res.data.llm) {
            this.llmConfig = {
              ...this.llmConfig,
              provider: res.data.llm.provider || 'openai',
              model: res.data.llm.model || 'gpt-3.5-turbo',
              temperature: res.data.llm.temperature || 0.7,
              topK: res.data.llm.topK || 10,
              topP: res.data.llm.topP || 0.9,
              maxTokens: res.data.llm.maxTokens || 2048
            }
          }
          if (res.data.embedding) {
            this.embeddingConfig = {
              ...this.embeddingConfig,
              model: res.data.embedding.model || 'text-embedding-ada-002',
              chunkSize: res.data.embedding.chunkSize || 512,
              chunkOverlap: res.data.embedding.chunkOverlap || 50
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
          if (data.default_temperature !== undefined) this.llmConfig.temperature = parseFloat(data.default_temperature)
          if (data.default_top_p !== undefined) this.llmConfig.topP = parseFloat(data.default_top_p)
          if (data.default_max_tokens !== undefined) this.llmConfig.maxTokens = parseInt(data.default_max_tokens)
          if (data.default_top_k !== undefined) this.llmConfig.topK = parseInt(data.default_top_k)
          if (data.default_embedding_model) this.embeddingConfig.model = data.default_embedding_model
          if (data.default_chunk_size !== undefined) this.embeddingConfig.chunkSize = parseInt(data.default_chunk_size)
          if (data.default_prompt_template) this.promptConfig.systemPrompt = data.default_prompt_template
        }
      } catch (e) {
        console.error('加载系统配置失败:', e)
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
    
    async testEmbeddingConnection() {
      if (!this.embeddingConfig.apiKey) {
        this.$message.warning('请先输入 API Key')
        return
      }
      
      this.testingEmbedding = true
      this.embeddingTestResult = null
      try {
        const res = await modelApi.testModelConnection({
          provider: this.embeddingConfig.provider || 'openai',
          modelName: this.embeddingConfig.model,
          apiUrl: this.embeddingConfig.baseUrl,
          apiKey: this.embeddingConfig.apiKey
        })
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.embeddingTestResult = res.data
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
        this.testingEmbedding = false
      }
    },
    
    async saveLLMConfig() {
      try {
        const res = await modelApi.saveLlmConfig({
          provider: this.llmConfig.provider,
          model: this.llmConfig.model,
          apiKey: this.llmConfig.apiKey,
          apiUrl: this.llmConfig.baseUrl,
          temperature: this.llmConfig.temperature,
          topK: this.llmConfig.topK,
          topP: this.llmConfig.topP,
          maxTokens: this.llmConfig.maxTokens
        })
        if (res.success || res.code === 0 || res.code === 200) {
          await this.saveConfigsToBackend([
            { key: 'default_llm_model', value: this.llmConfig.model, desc: '默认LLM模型' },
            { key: 'default_temperature', value: String(this.llmConfig.temperature), desc: '默认温度参数' },
            { key: 'default_top_p', value: String(this.llmConfig.topP), desc: '默认Top-P参数' },
            { key: 'default_max_tokens', value: String(this.llmConfig.maxTokens), desc: '默认最大Token数' },
            { key: 'default_top_k', value: String(this.llmConfig.topK), desc: '默认Top-K参数' }
          ])
          this.$message.success('LLM 配置已保存')
          this.$emit('config-saved', { type: 'llm', config: this.llmConfig })
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        this.$message.error('保存配置失败')
      }
    },
    
    async saveEmbeddingConfig() {
      try {
        const res = await modelApi.saveEmbeddingConfig({
          provider: this.embeddingConfig.provider || 'openai',
          model: this.embeddingConfig.model,
          apiKey: this.embeddingConfig.apiKey,
          apiUrl: this.embeddingConfig.baseUrl,
          chunkSize: this.embeddingConfig.chunkSize,
          chunkOverlap: this.embeddingConfig.chunkOverlap
        })
        if (res.success || res.code === 0 || res.code === 200) {
          await this.saveConfigsToBackend([
            { key: 'default_embedding_model', value: this.embeddingConfig.model, desc: '默认嵌入模型' },
            { key: 'default_chunk_size', value: String(this.embeddingConfig.chunkSize), desc: '默认分块大小' }
          ])
          this.$message.success('嵌入模型配置已保存')
          this.$emit('config-saved', { type: 'embedding', config: this.embeddingConfig })
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        this.$message.error('保存配置失败')
      }
    },
    
    async savePromptConfig() {
      try {
        await this.saveConfigsToBackend([
          { key: 'default_prompt_template', value: this.promptConfig.systemPrompt, desc: '默认系统提示词模板' }
        ])
        this.$message.success('提示词配置已保存')
        this.$emit('config-saved', { type: 'prompt', config: this.promptConfig })
      } catch (e) {
        this.$message.error('保存提示词配置失败')
      }
    },
    
    async saveConfigsToBackend(configs) {
      const promises = configs.map(({ key, value, desc }) =>
        systemConfigApi.saveSystemConfig({
          configGroup: 'ragflow',
          configKey: key,
          configValue: value,
          configDesc: desc
        })
      )
      await Promise.all(promises)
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
          if (res.data.embedding && res.data.embedding.length > 0) {
            const dynamicEmbeddingModels = []
            res.data.embedding.forEach(item => {
              if (item.models && item.models.length > 0) {
                item.models.forEach(modelName => {
                  dynamicEmbeddingModels.push({
                    value: modelName,
                    label: `${item.label || item.provider} - ${modelName}`,
                    provider: item.provider,
                    dimension: 0
                  })
                })
              }
            })
            if (dynamicEmbeddingModels.length > 0) {
              this.embeddingModels = dynamicEmbeddingModels
            }
          }
        }
      } catch (e) {
        console.error('加载可用模型列表失败:', e)
      }
    },

    resetPromptConfig() {
      this.promptConfig = {
        systemPrompt: '你是一个专业的医疗助手，基于提供的医学知识库回答用户问题。',
        enableMedicalPrompt: true,
        medicalPrompt: '请注意：你的回答应该基于循证医学，如果不确定，请建议用户咨询专业医生。'
      }
      this.$message.success('已重置为默认配置')
    }
  }
}
</script>

<style lang="stylus" scoped>
.model-config {
  padding: 24px;
  background-color: #fff;
  border-radius: 8px;
  
  .config-header {
    margin-bottom: 24px;
    
    h2 {
      margin: 0 0 8px;
      font-size: 20px;
      color: #303133;
    }
    
    p {
      margin: 0;
      color: #909399;
      font-size: 14px;
    }
  }
  
  .config-tabs {
    ::v-deep .el-tabs__content {
      padding: 20px 0;
    }
  }
  
  .config-section {
    max-width: 600px;
    
    .param-hint {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }

    .test-result-detail {
      margin-top: 8px;
      font-size: 13px;
      color: #606266;
    }
  }
}
</style>
