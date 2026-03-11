<template>
  <el-dialog
    title="文档摘要生成"
    :visible.sync="visible"
    width="700px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="summary-content">
      <div class="file-info" v-if="fileInfo">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="文件名">{{ fileInfo.fileName }}</el-descriptions-item>
          <el-descriptions-item label="文件类型">{{ fileInfo.extendName?.toUpperCase() }}</el-descriptions-item>
          <el-descriptions-item label="文件大小">{{ $file.calculateFileSize(fileInfo.fileSize) }}</el-descriptions-item>
          <el-descriptions-item label="上传时间">{{ fileInfo.uploadTime }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="summary-result" v-if="!loading && summary">
        <div class="result-header">
          <span class="title">文档摘要</span>
          <el-button type="text" icon="el-icon-document-copy" @click="copySummary">复制</el-button>
        </div>
        <div class="summary-text">{{ summary }}</div>
        <div class="generated-time">
          <i class="el-icon-time"></i>
          生成时间：{{ generatedTime }}
        </div>
      </div>

      <div class="loading-container" v-if="loading">
        <el-icon class="is-loading">
          <i class="el-icon-loading"></i>
        </el-icon>
        <span>正在生成摘要，请稍候...</span>
      </div>

      <div class="empty-state" v-if="!loading && !summary">
        <i class="el-icon-document"></i>
        <p>点击"生成摘要"按钮，系统将自动分析文档内容并生成摘要</p>
      </div>
    </div>

    <div slot="footer">
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="generateSummary" :loading="loading">
        {{ loading ? '生成中...' : '生成摘要' }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
import { mock } from '@/mock'

export default {
  name: 'SummaryDialog',
  props: {
    fileInfo: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      visible: false,
      loading: false,
      summary: '',
      generatedTime: ''
    }
  },
  watch: {
    visible(val) {
      if (val) {
        this.summary = ''
        this.generatedTime = ''
        if (this.fileInfo?.summary) {
          this.summary = this.fileInfo.summary
          this.generatedTime = this.fileInfo.updateTime || new Date().toLocaleString()
        }
      }
    }
  },
  methods: {
    handleClose() {
      this.visible = false
      this.callback('cancel')
    },
    async generateSummary() {
      if (!this.fileInfo?.userFileId) {
        this.$message.warning('文件信息不完整')
        return
      }

      this.loading = true
      try {
        const res = await mock.fileSummary.mockGenerateSummary({
          fileIds: [this.fileInfo.userFileId]
        })
        if ((res.success || res.code === 0 || res.code === 200) && res.data.summaries && res.data.summaries.length > 0) {
          this.summary = res.data.summaries[0].summary
          this.generatedTime = res.data.summaries[0].generatedTime
          this.$message.success('摘要生成成功')
          this.callback('confirm', {
            summary: this.summary,
            generatedTime: this.generatedTime
          })
        } else {
          this.$message.warning('无法生成摘要，请稍后重试')
        }
      } catch (e) {
        console.error(e)
        this.$message.error('生成摘要失败')
      } finally {
        this.loading = false
      }
    },
    copySummary() {
      if (!this.summary) return
      
      const textarea = document.createElement('textarea')
      textarea.value = this.summary
      document.body.appendChild(textarea)
      textarea.select()
      document.execCommand('copy')
      document.body.removeChild(textarea)
      this.$message.success('已复制到剪贴板')
    }
  }
}
</script>

<style lang="stylus" scoped>
.summary-content
  min-height 200px
  
  .file-info
    margin-bottom 20px
  
  .summary-result
    background #f8f9fa
    border-radius 8px
    padding 20px
    
    .result-header
      display flex
      justify-content space-between
      align-items center
      margin-bottom 15px
      
      .title
        font-size 16px
        font-weight bold
        color #303133
    
    .summary-text
      line-height 1.8
      color #606266
      text-indent 2em
      white-space pre-wrap
    
    .generated-time
      margin-top 15px
      font-size 12px
      color #909399
      text-align right
  
  .loading-container
    display flex
    flex-direction column
    align-items center
    justify-content center
    padding 50px 0
    color #909399
    
    .el-icon-loading
      font-size 32px
      margin-bottom 10px
    
    span
      margin-top 10px
  
  .empty-state
    display flex
    flex-direction column
    align-items center
    justify-content center
    padding 50px 0
    color #909399
    
    i
      font-size 48px
      margin-bottom 15px
    
    p
      margin 0
      font-size 14px
</style>
