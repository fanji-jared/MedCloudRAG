<template>
  <el-dialog
    title="编辑知识库管理参数"
    :visible.sync="visible"
    width="650px"
    @close="handleClose"
    class="edit-kb-dialog"
  >
    <div class="edit-kb-content">
      <p style="margin-bottom: 16px; color: #606266; font-size: 13px;">
        管理知识库的文档处理和索引方式。修改解析模式、嵌入模型或分块大小后，可能需要重新解析文档才能生效。
      </p>
      <el-form
        ref="editForm"
        :model="editForm"
        :rules="rules"
        label-width="110px"
        label-position="right"
      >
        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-setting"></i>
            基础解析参数
          </div>
          
          <el-form-item label="解析模式" prop="parseMode">
            <el-select v-model="editForm.parseMode" placeholder="选择解析模式" style="width: 100%">
              <el-option
                v-for="mode in parseModes"
                :key="mode.value"
                :label="mode.label"
                :value="mode.value"
              >
                <div class="parse-mode-option">
                  <span class="mode-label">{{ mode.label }}</span>
                  <span class="mode-desc">{{ mode.description }}</span>
                </div>
              </el-option>
            </el-select>
            <div class="form-hint">文档的解析和分块方式</div>
          </el-form-item>
          
          <el-form-item label="嵌入模型" prop="embeddingModel">
            <el-select v-model="editForm.embeddingModel" placeholder="选择嵌入模型" style="width: 100%">
              <el-option
                v-for="model in embeddingModels"
                :key="model.value"
                :label="model.label"
                :value="model.value"
              >
                <span>{{ model.label }}</span>
                <span style="float: right; color: #8492a6; font-size: 12px">{{ model.dimension }} 维</span>
              </el-option>
            </el-select>
            <div class="form-hint">用于将文档向量化的模型，修改后需重新解析</div>
          </el-form-item>
          
          <el-form-item label="分块大小" prop="chunkSize">
            <el-input-number
              v-model="editForm.chunkSize"
              :min="128"
              :max="2048"
              :step="64"
              style="width: 100%"
            ></el-input-number>
            <div class="form-hint">每个文本块的最大 Token 数</div>
          </el-form-item>

          <el-form-item label="分隔符" prop="delimiter">
            <el-select v-model="editForm.delimiter" placeholder="选择分隔符" style="width: 100%">
              <el-option label="换行符 (\\n)" value="\n"></el-option>
              <el-option label="双换行符 (\\n\\n)" value="\n\n"></el-option>
              <el-option label="句号" value="。"></el-option>
              <el-option label="段落" value="\n\n\n"></el-option>
            </el-select>
            <div class="form-hint">文本分块时使用的分隔符</div>
          </el-form-item>
        </div>

        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-magic-stick"></i>
            增强处理
          </div>

          <el-form-item label="自动关键词">
            <el-input-number
              v-model="editForm.autoKeywords"
              :min="0"
              :max="32"
              style="width: 100%"
            ></el-input-number>
            <div class="form-hint">自动提取的关键词数量，0 表示不提取</div>
          </el-form-item>

          <el-form-item label="自动问题">
            <el-input-number
              v-model="editForm.autoQuestions"
              :min="0"
              :max="10"
              style="width: 100%"
            ></el-input-number>
            <div class="form-hint">自动生成的问题数量，0 表示不生成</div>
          </el-form-item>

          <el-form-item label="知识图谱">
            <el-switch v-model="editForm.enableGraphRag"></el-switch>
            <div class="form-hint">启用后将在解析时构建知识图谱，增强检索效果</div>
          </el-form-item>
        </div>
      </el-form>
    </div>
    
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSave" :loading="saving">保存修改</el-button>
    </span>
  </el-dialog>
</template>

<script>
import { fetchRagConfig } from '@/hooks/useRagConfig'
import knowledgeApi from '@/request/knowledge'

export default {
  name: 'EditKnowledgeDialog',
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
      modelsLoading: false,
      parseModes: [],
      embeddingModels: [],
      ragConfigDefaults: {},
      editForm: {
        parseMode: 'naive',
        embeddingModel: '',
        chunkSize: 512,
        delimiter: '\\n',
        autoKeywords: 0,
        autoQuestions: 0,
        enableGraphRag: false
      },
      rules: {
        parseMode: [
          { required: true, message: '请选择解析模式', trigger: 'change' }
        ]
      },
      callback: null
    }
  },
  watch: {
    visible(val) {
      if (val && this.knowledgeBase) {
        this.loadModels()
        this.loadFormData()
      }
    }
  },
  methods: {
    async loadModels() {
      this.modelsLoading = true
      try {
        const config = await fetchRagConfig()
        this.embeddingModels = config.embeddingModels || []
        this.parseModes = config.chunkMethods || []
        this.ragConfigDefaults = config.defaults || {}
      } catch (e) {
        console.error('加载模型列表失败:', e)
        this.embeddingModels = []
        this.parseModes = []
      } finally {
        this.modelsLoading = false
      }
    },
    
    loadFormData() {
      if (this.knowledgeBase) {
        const parserConfig = this.knowledgeBase.parserConfig || {}
        this.editForm = {
          parseMode: this.knowledgeBase.parseMode || this.ragConfigDefaults.parseMode || 'naive',
          embeddingModel: this.knowledgeBase.embeddingModel || this.ragConfigDefaults.embeddingModel || '',
          chunkSize: this.knowledgeBase.chunkSize || this.ragConfigDefaults.chunkSize || 512,
          delimiter: parserConfig.delimiter || '\\n',
          autoKeywords: parserConfig.auto_keywords ?? 0,
          autoQuestions: parserConfig.auto_questions ?? 0,
          enableGraphRag: parserConfig.graphrag?.use_graphrag ?? false
        }
      }
    },
    
    handleClose() {
      this.visible = false
      this.$refs.editForm && this.$refs.editForm.resetFields()
      this.callback && this.callback('cancel')
    },
    
    async handleSave() {
      try {
        await this.$refs.editForm.validate()
      } catch (e) {
        return
      }
      
      this.saving = true
      try {
        const submitData = {
          parseMode: this.editForm.parseMode,
          embeddingModel: this.editForm.embeddingModel,
          chunkSize: this.editForm.chunkSize,
          parserConfig: {
            delimiter: this.editForm.delimiter,
            auto_keywords: this.editForm.autoKeywords,
            auto_questions: this.editForm.autoQuestions,
            graphrag: {
              use_graphrag: this.editForm.enableGraphRag
            }
          }
        }
        const res = await knowledgeApi.updateKb(this.knowledgeBase.id || this.knowledgeBase.kbId, submitData)
        
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('保存成功')
          this.visible = false
          this.callback && this.callback('confirm', this.editForm)
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        console.error('保存知识库失败:', e)
        this.$message.error('保存失败')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.edit-kb-dialog
  ::v-deep .el-dialog__body
    padding 10px 20px
  
  .edit-kb-content
    max-height 60vh
    overflow-y auto
    
    .form-section
      margin-bottom 24px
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
    
    .parse-mode-option
      display flex
      flex-direction column
      
      .mode-label
        font-size 14px
        color #303133
      
      .mode-desc
        font-size 12px
        color #909399
</style>
