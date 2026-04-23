<template>
  <el-dialog
    title="智能文件命名建议"
    :visible.sync="visible"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="rename-content">
      <div class="current-name">
        <span class="label">当前文件名：</span>
        <span class="name">{{ fileInfo.fileName }}.{{ fileInfo.extendName }}</span>
      </div>

      <el-alert
        v-if="needMoreInfo"
        class="need-info-alert"
        title="无法生成命名建议"
        type="warning"
        :closable="false"
        show-icon
      >
        <template slot="default">
          {{ needMoreInfoMessage }}
        </template>
      </el-alert>

      <div class="suggestions-section" v-if="suggestions.length > 0 && !loading">
        <div class="section-title">系统建议的文件名：</div>
        <el-radio-group v-model="selectedName" class="suggestions-list">
          <el-radio 
            v-for="(suggestion, index) in suggestions" 
            :key="index" 
            :label="suggestion"
            class="suggestion-item"
          >
            <span class="suggestion-name">{{ suggestion }}</span>
          </el-radio>
        </el-radio-group>
      </div>

      <div class="custom-name-section" v-if="!loading && !needMoreInfo">
        <div class="section-title">或自定义文件名：</div>
        <el-input 
          v-model="customName" 
          placeholder="请输入自定义文件名"
          clearable
        >
          <template slot="append">.{{ fileInfo.extendName }}</template>
        </el-input>
      </div>

      <div class="loading-container" v-if="loading">
        <i class="el-icon-loading"></i>
        <span>正在分析文件信息并生成命名建议...</span>
      </div>

      <div class="empty-state" v-if="!loading && !needMoreInfo && suggestions.length === 0">
        <i class="el-icon-edit-outline"></i>
        <p>点击"生成命名建议"按钮，系统将根据文件元数据和摘要生成智能命名</p>
        <p class="hint-text">需要先设置医疗元数据或生成文档摘要才能使用此功能</p>
      </div>
    </div>

    <div slot="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button 
        v-if="!needMoreInfo" 
        type="primary" 
        @click="loadSuggestions" 
        :loading="loading"
      >
        {{ loading ? '生成中...' : (suggestions.length > 0 ? '重新生成' : '生成命名建议') }}
      </el-button>
      <el-button 
        v-if="suggestions.length > 0 || customName" 
        type="success" 
        @click="applyRename" 
        :disabled="!canSubmit"
      >
        应用命名
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
import { generateNamingSuggestion, renameFile } from '_r/file.js'

export default {
  name: 'RenameSuggestDialog',
  data() {
    return {
      visible: false,
      loading: false,
      fileInfo: {},
      suggestions: [],
      selectedName: '',
      customName: '',
      needMoreInfo: false,
      needMoreInfoMessage: ''
    }
  },
  computed: {
    canSubmit() {
      return this.selectedName || this.customName
    },
    newName() {
      if (this.customName) {
        return this.customName + '.' + this.fileInfo.extendName
      }
      return this.selectedName
    }
  },
  watch: {
    visible(val) {
      if (val) {
        this.suggestions = []
        this.selectedName = ''
        this.customName = ''
        this.needMoreInfo = false
        this.needMoreInfoMessage = ''
      }
    },
    customName(val) {
      if (val) {
        this.selectedName = ''
      }
    },
    selectedName(val) {
      if (val) {
        this.customName = ''
      }
    }
  },
  methods: {
    async loadSuggestions() {
      if (!this.fileInfo?.userFileId) {
        this.$message.warning('文件信息不完整')
        return
      }

      this.loading = true
      this.suggestions = []
      this.selectedName = ''
      this.customName = ''
      this.needMoreInfo = false
      this.needMoreInfoMessage = ''
      
      try {
        const res = await generateNamingSuggestion({
          userFileId: this.fileInfo.userFileId,
          originalName: this.fileInfo.fileName
        })
        if (res.success && res.data) {
          if (res.data.needMoreInfo) {
            this.needMoreInfo = true
            this.needMoreInfoMessage = res.data.message || '请先设置医疗元数据或生成文档摘要'
            return
          }

          const suggestedName = res.data.suggestedName
          const alternativeNames = res.data.alternativeNames || []
          
          this.suggestions = []
          if (suggestedName) {
            this.suggestions.push(suggestedName)
          }
          if (alternativeNames && alternativeNames.length > 0) {
            this.suggestions.push(...alternativeNames)
          }
          
          if (this.suggestions.length === 0) {
            this.$message.warning('无法生成命名建议')
          }
        } else {
          this.$message.error(res.message || '获取命名建议失败')
        }
      } catch (e) {
        console.error('获取命名建议失败:', e)
        this.$message.error('获取命名建议失败')
      } finally {
        this.loading = false
      }
    },
    handleClose() {
      this.visible = false
      this.callback('cancel')
    },
    async applyRename() {
      if (!this.newName) {
        this.$message.warning('请选择或输入新文件名')
        return
      }

      const fileNameWithoutExt = this.newName.replace(/\.[^.]+$/, '')
      
      try {
        const res = await renameFile({
          userFileId: this.fileInfo.userFileId,
          fileName: fileNameWithoutExt
        })
        if (res.success) {
          this.$message.success('文件重命名成功')
          this.callback('confirm', this.newName)
        } else {
          this.$message.error(res.message || '重命名失败')
        }
      } catch (e) {
        console.error('重命名失败:', e)
        this.$message.error('重命名失败')
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.rename-content
  .current-name
    padding 15px
    background #f5f7fa
    border-radius 4px
    margin-bottom 20px
    
    .label
      color #909399
      font-size 14px
    
    .name
      color #303133
      font-weight 500

  .need-info-alert
    margin-bottom 20px

  .section-title
    font-size 14px
    color #606266
    margin-bottom 10px

  .suggestions-section
    margin-bottom 20px
    
    .suggestions-list
      width 100%

      .suggestion-item
        display block
        margin-bottom 10px
        padding 10px 15px
        background #fff
        border 1px solid #DCDFE6
        border-radius 4px
        transition all 0.3s

        &:hover
          border-color #409EFF
          background #ecf5ff

        &.is-checked
          border-color #409EFF
          background #ecf5ff

        .suggestion-name
          font-size 14px
          color #303133

  .custom-name-section
    margin-top 20px

  .loading-container
    display flex
    align-items center
    justify-content center
    padding 30px 0
    color #909399

    i
      margin-right 10px
      font-size 18px

  .empty-state
    display flex
    flex-direction column
    align-items center
    justify-content center
    padding 40px 0
    color #909399

    i
      font-size 40px
      margin-bottom 15px

    p
      margin 0
      font-size 14px

    .hint-text
      margin-top 8px
      font-size 12px
      color #C0C4CC
</style>
