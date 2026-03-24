<template>
  <el-dialog
    title="编辑知识库"
    :visible.sync="visible"
    width="750px"
    @close="handleClose"
    class="edit-kb-dialog"
  >
    <div class="edit-kb-content">
      <el-form
        ref="editForm"
        :model="editForm"
        :rules="rules"
        label-width="100px"
        label-position="right"
      >
        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-info"></i>
            基本信息
          </div>
          <el-form-item label="知识库名称" prop="name">
            <el-input v-model="editForm.name" placeholder="请输入知识库名称" maxlength="50" show-word-limit></el-input>
          </el-form-item>
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="editForm.description"
              type="textarea"
              rows="3"
              placeholder="请输入知识库描述"
              maxlength="200"
              show-word-limit
            ></el-input>
          </el-form-item>
          <el-form-item label="可见性" prop="visibility">
            <el-radio-group v-model="editForm.visibility">
              <el-radio label="private">
                <i class="el-icon-lock"></i> 私有
              </el-radio>
              <el-radio label="shared">
                <i class="el-icon-share"></i> 共享
              </el-radio>
              <el-radio label="public">
                <i class="el-icon-view"></i> 公开
              </el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
        
        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-setting"></i>
            RAG 配置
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
          </el-form-item>
          
          <el-row :gutter="20">
            <el-col :span="12">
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
            </el-col>
            <el-col :span="12">
              <el-form-item label="重叠大小" prop="chunkOverlap">
                <el-input-number
                  v-model="editForm.chunkOverlap"
                  :min="0"
                  :max="512"
                  :step="16"
                  style="width: 100%"
                ></el-input-number>
                <div class="form-hint">相邻文本块之间的重叠 Token 数</div>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="分隔符" prop="separator">
            <el-select v-model="editForm.separator" style="width: 100%">
              <el-option label="双换行符 (\\n\\n)" value="\n\n"></el-option>
              <el-option label="单换行符 (\\n)" value="\n"></el-option>
              <el-option label="句号 (。)" value="。"></el-option>
              <el-option label="段落 (\\n\\n\\n)" value="\n\n\n"></el-option>
            </el-select>
          </el-form-item>
        </div>
        
        <div class="form-section">
          <div class="section-title">
            <i class="el-icon-magic-stick"></i>
            高级配置
          </div>
          
          <el-form-item label="检索设置">
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="config-item">
                  <span class="config-label">Top K</span>
                  <el-input-number v-model="editForm.topK" :min="1" :max="20" size="small"></el-input-number>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="config-item">
                  <span class="config-label">相似度阈值</span>
                  <el-slider v-model="editForm.similarityThreshold" :min="0" :max="1" :step="0.05" show-input></el-slider>
                </div>
              </el-col>
            </el-row>
          </el-form-item>
          
          <el-form-item label="自动提取">
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="config-item">
                  <span class="config-label">自动关键词</span>
                  <el-switch v-model="editForm.autoKeywords"></el-switch>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="config-item">
                  <span class="config-label">自动问题</span>
                  <el-switch v-model="editForm.autoQuestions"></el-switch>
                </div>
              </el-col>
            </el-row>
          </el-form-item>
          
          <el-form-item label="知识图谱">
            <el-switch v-model="editForm.enableGraphRag"></el-switch>
            <span class="form-hint" style="margin-left: 12px">启用后将构建知识图谱，提升检索精度</span>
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
      llmModels: [],
      ragConfigDefaults: {},
      editForm: {
        name: '',
        description: '',
        visibility: 'private',
        parseMode: 'naive',
        embeddingModel: '',
        chunkSize: 512,
        chunkOverlap: 50,
        separator: '\n\n',
        topK: 5,
        similarityThreshold: 0.7,
        autoKeywords: false,
        autoQuestions: false,
        enableGraphRag: false
      },
      rules: {
        name: [
          { required: true, message: '请输入知识库名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入知识库描述', trigger: 'blur' }
        ],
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
        this.llmModels = config.llmModels || []
        this.parseModes = config.chunkMethods || []
        this.ragConfigDefaults = config.defaults || {}
      } catch (e) {
        console.error('加载模型列表失败:', e)
        this.embeddingModels = []
        this.llmModels = []
        this.parseModes = []
      } finally {
        this.modelsLoading = false
      }
    },
    
    loadFormData() {
      if (this.knowledgeBase) {
        this.editForm = {
          name: this.knowledgeBase.name || '',
          description: this.knowledgeBase.description || '',
          visibility: this.knowledgeBase.visibility || 'private',
          parseMode: this.knowledgeBase.parseMode || this.ragConfigDefaults.parseMode || 'naive',
          embeddingModel: this.knowledgeBase.embeddingModel || this.ragConfigDefaults.embeddingModel || '',
          chunkSize: this.knowledgeBase.chunkSize || this.ragConfigDefaults.chunkSize || 512,
          chunkOverlap: this.knowledgeBase.chunkOverlap || this.ragConfigDefaults.chunkOverlap || 50,
          separator: this.knowledgeBase.separator || '\n\n',
          topK: this.knowledgeBase.topK || 5,
          similarityThreshold: this.knowledgeBase.similarityThreshold || 0.7,
          autoKeywords: this.knowledgeBase.autoKeywords || false,
          autoQuestions: this.knowledgeBase.autoQuestions || false,
          enableGraphRag: this.knowledgeBase.enableGraphRag || false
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
        const res = await knowledgeApi.updateKb(this.knowledgeBase.id || this.knowledgeBase.kbId, this.editForm)
        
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
    
    .config-item
      display flex
      align-items center
      justify-content space-between
      padding 8px 0
      
      .config-label
        font-size 14px
        color #606266
</style>
