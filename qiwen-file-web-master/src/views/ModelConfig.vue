<template>
  <div class="model-config">
    <div class="config-header">
      <h2>模型配置</h2>
      <p>配置大语言模型和嵌入模型，用于智能问答和文档处理</p>
    </div>
    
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
import { llmProviders, embeddingModels } from '@/data/ragConfig'

export default {
  name: 'ModelConfig',
  data() {
    return {
      activeTab: 'llm',
      testing: false,
      testingEmbedding: false,
      llmProviders: llmProviders,
      embeddingModels: embeddingModels,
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
        model: 'text-embedding-ada-002',
        apiKey: '',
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
    },
    
    handleProviderChange() {
      const provider = this.llmProviders.find(p => p.value === this.llmConfig.provider)
      if (provider && provider.models.length > 0) {
        this.llmConfig.model = provider.models[0]
      }
    },
    
    async testLLMConnection() {
      if (!this.llmConfig.apiKey) {
        this.$message.warning('请先输入 API Key')
        return
      }
      
      this.testing = true
      try {
        const res = await modelApi.testModelConnection({
          provider: this.llmConfig.provider,
          model: this.llmConfig.model,
          apiKey: this.llmConfig.apiKey
        })
        if ((res.success || res.code === 0 || res.code === 200) && res.data?.success) {
          this.$message.success('连接测试成功！')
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
      try {
        const res = await modelApi.testModelConnection({
          provider: 'openai',
          model: this.embeddingConfig.model,
          apiKey: this.embeddingConfig.apiKey
        })
        if ((res.success || res.code === 0 || res.code === 200) && res.data?.success) {
          this.$message.success('连接测试成功！')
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
          provider: 'openai',
          model: this.embeddingConfig.model,
          apiKey: this.embeddingConfig.apiKey,
          chunkSize: this.embeddingConfig.chunkSize,
          chunkOverlap: this.embeddingConfig.chunkOverlap
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('嵌入模型配置已保存')
          this.$emit('config-saved', { type: 'embedding', config: this.embeddingConfig })
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        this.$message.error('保存配置失败')
      }
    },
    
    savePromptConfig() {
      localStorage.setItem('promptConfig', JSON.stringify(this.promptConfig))
      this.$message.success('提示词配置已保存')
      this.$emit('config-saved', { type: 'prompt', config: this.promptConfig })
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
  }
}
</style>
