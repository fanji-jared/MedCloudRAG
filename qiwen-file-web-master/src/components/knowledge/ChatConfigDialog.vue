<template>
  <el-dialog
    title="对话默认配置"
    :visible.sync="visible"
    width="700px"
    @close="handleClose"
    class="chat-config-dialog"
  >
    <div class="chat-config-content">
      <p style="margin-bottom: 16px; color: #606266; font-size: 13px;">
        配置知识库 "<strong>{{ knowledgeBase?.name }}</strong>" 的默认对话参数。这些参数将作为该知识库智能问答的默认值，用户可在对话时自行调整允许的参数。
      </p>
      <el-form
        ref="configForm"
        :model="configForm"
        label-width="120px"
        label-position="right"
      >
        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-magic-stick"></i>
            模型与提示词
          </div>

          <el-form-item label="LLM 模型">
            <el-select v-model="configForm.llm_model" placeholder="选择LLM模型" style="width: 100%" clearable>
              <el-option
                v-for="model in llmModels"
                :key="model.value || model"
                :label="model.label || model"
                :value="model.value || model"
              >
                <span>{{ model.label || model }}</span>
              </el-option>
            </el-select>
            <div class="form-hint">对话使用的语言模型，留空使用系统默认</div>
          </el-form-item>

          <el-form-item label="提示词模板">
            <el-input v-model="configForm.prompt_template" type="textarea" rows="3" placeholder="可选，留空使用系统默认提示词"></el-input>
            <div class="form-hint">自定义该知识库的系统提示词，需包含 {knowledge} 变量</div>
          </el-form-item>

          <el-form-item label="助理描述">
            <el-input v-model="configForm.description" placeholder="可选，留空使用系统默认描述"></el-input>
            <div class="form-hint">AI助理的描述信息，用于标识助理的用途</div>
          </el-form-item>

          <el-form-item label="开场白">
            <el-input v-model="configForm.opener" placeholder="可选，留空使用系统默认开场白"></el-input>
            <div class="form-hint">用户开始对话时AI自动发送的欢迎语</div>
          </el-form-item>

          <el-form-item label="空回复">
            <el-input v-model="configForm.empty_response" placeholder="可选，留空使用系统默认空回复"></el-input>
            <div class="form-hint">当知识库中未找到相关内容时的回复</div>
          </el-form-item>
        </div>

        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-search"></i>
            检索配置
          </div>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="检索数量 Top N">
                <el-input-number v-model="configForm.top_n" :min="1" :max="20" size="small" style="width: 100%"></el-input-number>
                <div class="form-hint">检索返回的结果数量</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="检索参数 Top K">
                <el-input-number v-model="configForm.top_k" :min="1" :max="2048" size="small" style="width: 100%"></el-input-number>
                <div class="form-hint">检索时的搜索范围参数</div>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="相似度阈值">
                <el-slider v-model="configForm.similarity_threshold" :min="0" :max="1" :step="0.05" show-input></el-slider>
                <div class="form-hint">低于此阈值的结果将被过滤</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="向量相似度权重">
                <el-slider v-model="configForm.vector_similarity_weight" :min="0" :max="1" :step="0.05" show-input></el-slider>
                <div class="form-hint">向量检索与关键词检索的权重比例</div>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-odometer"></i>
            生成配置
          </div>

          <el-form-item label="Temperature">
            <el-slider v-model="configForm.temperature" :min="0" :max="2" :step="0.1" show-input></el-slider>
            <div class="form-hint">控制输出随机性，值越高越随机</div>
          </el-form-item>

          <el-form-item label="Top P">
            <el-slider v-model="configForm.top_p" :min="0" :max="1" :step="0.05" show-input></el-slider>
            <div class="form-hint">核采样参数，控制输出多样性</div>
          </el-form-item>

          <el-form-item label="最大Token数">
            <el-input-number v-model="configForm.max_tokens" :min="100" :max="8192" :step="100" size="small"></el-input-number>
            <div class="form-hint">限制单次回答的最大Token数</div>
          </el-form-item>
        </div>

        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-user"></i>
            用户可调整项
          </div>
          <el-form-item label="">
            <el-checkbox-group v-model="configForm.adjustable_params">
              <el-checkbox label="temperature">Temperature（温度）</el-checkbox>
              <el-checkbox label="top_p">Top P（核采样）</el-checkbox>
              <el-checkbox label="max_tokens">最大Token数</el-checkbox>
              <el-checkbox label="freedom_level">自由度级别</el-checkbox>
            </el-checkbox-group>
            <div class="form-hint">勾选后，使用该知识库的用户可自行调整对应参数</div>
          </el-form-item>
        </div>

        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-chat-line-round"></i>
            快速问题设置
          </div>
          <el-form-item label="问题来源">
            <el-radio-group v-model="configForm.quickQuestionMode" @change="handleQuickQuestionModeChange">
              <el-radio label="auto">自动生成</el-radio>
              <el-radio label="manual">手动设置</el-radio>
            </el-radio-group>
            <div class="form-hint">自动生成由AI根据知识库内容推荐问题；手动设置由管理员预设问题</div>
          </el-form-item>
          <div v-if="configForm.quickQuestionMode === 'manual'">
            <el-form-item v-for="(q, index) in configForm.quickQuestions" :key="index" :label="'问题' + (index + 1)">
              <div style="display: flex; gap: 8px;">
                <el-input v-model="configForm.quickQuestions[index]" placeholder="请输入快速问题" style="flex: 1" />
                <el-button type="danger" icon="el-icon-delete" circle size="mini" @click="removeQuickQuestion(index)" :disabled="configForm.quickQuestions.length <= 1"></el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" plain size="small" icon="el-icon-plus" @click="addQuickQuestion" :disabled="configForm.quickQuestions.length >= 5">添加问题</el-button>
              <span class="form-hint" style="margin-left: 8px">最多5个问题</span>
            </el-form-item>
          </div>
          <div v-if="configForm.quickQuestionMode === 'auto'">
            <el-form-item label="自动推荐">
              <el-switch v-model="configForm.suggestQuestion" active-text="开启" inactive-text="关闭"></el-switch>
              <div class="form-hint">开启后，AI会在回答后自动推荐相关问题</div>
            </el-form-item>
          </div>
        </div>
      </el-form>
    </div>
    
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSave" :loading="saving">保存配置</el-button>
    </span>
  </el-dialog>
</template>

<script>
import knowledgeApi from '@/request/knowledge'
import { fetchRagConfig } from '@/hooks/useRagConfig'

export default {
  name: 'ChatConfigDialog',
  props: {
    knowledgeBase: {
      type: Object,
      default: () => null
    }
  },
  data() {
    return {
      visible: false,
      saving: false,
      llmModels: [],
      currentKbId: null,
      configForm: {
        llm_model: '',
        prompt_template: '',
        description: '',
        opener: '',
        empty_response: '',
        top_n: 6,
        top_k: 5,
        similarity_threshold: 0.1,
        vector_similarity_weight: 0.3,
        temperature: 0.7,
        top_p: 0.9,
        max_tokens: 2048,
        adjustable_params: ['temperature', 'top_p', 'freedom_level'],
        quickQuestionMode: 'auto',
        quickQuestions: [''],
        suggestQuestion: false
      }
    }
  },
  methods: {
    async open(kb) {
      if (!kb) return
      this.currentKbId = kb.id || kb.kbId
      this.visible = true
      await this.loadLlmModels()
      await this.loadConfig()
    },

    async loadLlmModels() {
      try {
        const config = await fetchRagConfig()
        this.llmModels = config.llmModels || []
      } catch (e) {
        console.error('加载LLM模型列表失败:', e)
        this.llmModels = []
      }
    },

    async loadConfig() {
      if (!this.currentKbId) return
      try {
        const res = await knowledgeApi.getChatConfig(this.currentKbId)
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.configForm = {
            llm_model: res.data.llm_model || '',
            prompt_template: res.data.prompt_template || '',
            description: res.data.description || '',
            opener: res.data.opener || '',
            empty_response: res.data.empty_response || '',
            top_n: res.data.top_n ?? 6,
            top_k: res.data.top_k ?? 5,
            similarity_threshold: res.data.similarity_threshold ?? 0.1,
            vector_similarity_weight: res.data.vector_similarity_weight ?? 0.3,
            temperature: res.data.temperature ?? 0.7,
            top_p: res.data.top_p ?? 0.9,
            max_tokens: res.data.max_tokens ?? 2048,
            adjustable_params: res.data.adjustable_params || ['temperature', 'top_p', 'freedom_level'],
            quickQuestionMode: res.data.quickQuestionMode || 'auto',
            quickQuestions: res.data.quickQuestions && res.data.quickQuestions.length > 0 ? res.data.quickQuestions : [''],
            suggestQuestion: res.data.suggestQuestion || false
          }
        }
      } catch (e) {
        console.error('加载对话配置失败:', e)
        this.resetForm()
      }
    },

    async handleSave() {
      if (!this.currentKbId) return
      this.saving = true
      try {
        const res = await knowledgeApi.saveChatConfig(this.currentKbId, this.configForm)
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('对话默认配置已保存')
          this.visible = false
          this.$emit('saved', { ...this.configForm })
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        console.error('保存对话配置失败:', e)
        this.$message.error('保存配置失败，请稍后重试')
      } finally {
        this.saving = false
      }
    },

    resetForm() {
      this.configForm = {
        llm_model: '',
        prompt_template: '',
        top_n: 6,
        top_k: 5,
        similarity_threshold: 0.1,
        vector_similarity_weight: 0.3,
        temperature: 0.7,
        top_p: 0.9,
        max_tokens: 2048,
        adjustable_params: ['temperature', 'top_p', 'freedom_level'],
        quickQuestionMode: 'auto',
        quickQuestions: [''],
        suggestQuestion: false
      }
    },

    handleQuickQuestionModeChange(val) {
      if (val === 'manual') {
        this.configForm.suggestQuestion = false
      } else {
        this.configForm.quickQuestions = ['']
      }
    },

    addQuickQuestion() {
      if (this.configForm.quickQuestions.length < 5) {
        this.configForm.quickQuestions.push('')
      }
    },

    removeQuickQuestion(index) {
      if (this.configForm.quickQuestions.length > 1) {
        this.configForm.quickQuestions.splice(index, 1)
      }
    },

    handleClose() {
      this.visible = false
      this.currentKbId = null
    }
  }
}
</script>

<style lang="stylus" scoped>
.chat-config-dialog
  ::v-deep .el-dialog__body
    padding 10px 20px
  
  .chat-config-content
    max-height 65vh
    overflow-y auto
    
    .form-section
      margin-bottom 20px
      padding 16px
      background #f9fafb
      border-radius 8px
      
      .section-title
        font-size 15px
        font-weight 500
        color #303133
        margin-bottom 16px
        padding-bottom 12px
        border-bottom 1px solid #e4e7ed
        
        i
          margin-right 8px
          color #409eff
    
    .form-hint
      font-size 12px
      color #909399
      margin-top 4px
</style>
