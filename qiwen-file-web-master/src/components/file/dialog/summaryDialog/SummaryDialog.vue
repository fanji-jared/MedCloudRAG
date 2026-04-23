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

      <el-alert
        class="disclaimer-alert"
        title="免责声明"
        type="warning"
        :closable="false"
        show-icon
      >
        <template slot="default">
          AI生成的摘要仅供参考，<strong>不能用于实际的医疗诊断、治疗决策或其他医疗用途</strong>。如有健康问题，请务必咨询专业医疗人员。
        </template>
      </el-alert>

      <div class="loading-container" v-if="loadingExisting">
        <el-icon class="is-loading">
          <i class="el-icon-loading"></i>
        </el-icon>
        <span>正在加载已有摘要...</span>
      </div>

      <div class="summary-result" v-if="!loading && !loadingExisting && summary">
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
        <span>正在提取文件内容并生成摘要，请稍候...</span>
      </div>

      <div class="empty-state" v-if="!loading && !loadingExisting && !summary">
        <i class="el-icon-document"></i>
        <p>点击"生成摘要"按钮，系统将提取文档文本内容并自动生成摘要</p>
        <p class="hint-text">仅支持文本类文档（pdf、doc、docx、txt、md、xls、xlsx、csv、ppt、pptx等）</p>
      </div>
    </div>

    <div slot="footer">
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="generateSummary" :loading="loading" :disabled="loadingExisting">
        {{ loading ? '生成中...' : (summary ? '重新生成' : '生成摘要') }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
import { generateFileSummary, getExistingSummary } from '_r/file.js'

export default {
  name: 'SummaryDialog',
  data() {
    return {
      visible: false,
      loading: false,
      loadingExisting: false,
      fileInfo: {},
      summary: '',
      generatedTime: ''
    }
  },
  watch: {
    visible(val) {
      if (val) {
        this.summary = ''
        this.generatedTime = ''
        this.loadExistingSummary()
      }
    }
  },
  methods: {
    handleClose() {
      this.visible = false
      this.callback('cancel')
    },
    async loadExistingSummary() {
      if (!this.fileInfo?.userFileId) return
      this.loadingExisting = true
      try {
        const res = await getExistingSummary(this.fileInfo.userFileId)
        if (res.success && res.data && res.data.summary) {
          this.summary = res.data.summary
          this.generatedTime = res.data.updateTime || new Date().toLocaleString()
        }
      } catch (e) {
        console.error('获取已有摘要失败:', e)
      } finally {
        this.loadingExisting = false
      }
    },
    async generateSummary() {
      if (!this.fileInfo?.userFileId) {
        this.$message.warning('文件信息不完整')
        return
      }

      this.loading = true
      try {
        const res = await generateFileSummary({
          userFileId: this.fileInfo.userFileId,
          maxLength: 500
        })
        if (res.success && res.data) {
          this.summary = res.data.summary
          this.generatedTime = new Date().toLocaleString()
          this.$message.success('摘要生成成功')
          this.callback('confirm', {
            summary: this.summary,
            generatedTime: this.generatedTime
          })
        } else {
          this.$message.warning(res.message || '无法生成摘要，请稍后重试')
        }
      } catch (e) {
        console.error('生成摘要失败:', e)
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
    margin-bottom 16px

  .disclaimer-alert
    margin-bottom 16px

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

    .hint-text
      margin-top 8px
      font-size 12px
      color #C0C4CC
</style>
