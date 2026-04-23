<template>
  <el-dialog
    title="解析详情"
    :visible.sync="visible"
    width="700px"
    custom-class="parse-detail-dialog"
    @close="handleClose"
  >
    <div v-if="loading" class="loading-container">
      <i class="el-icon-loading"></i>
      <p>加载中...</p>
    </div>

    <div v-else-if="detail" class="detail-content">
      <div class="file-header">
        <div class="file-icon">
          <i :class="getFileIcon(detail.extendName)"></i>
        </div>
        <div class="file-title">
          <h3>{{ detail.fileName }}<span v-if="detail.extendName">.{{ detail.extendName }}</span></h3>
          <div class="file-status">
            <el-tag :type="getStatusType(detail.status)" size="small" effect="dark">
              <i :class="getStatusIcon(detail.status)"></i>
              {{ getStatusName(detail.status) }}
            </el-tag>
            <el-tag v-if="!detail.enabled" type="info" size="small" effect="plain">
              <i class="el-icon-close"></i> 已禁用
            </el-tag>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">
          <i class="el-icon-document"></i>
          基本信息
        </div>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">文件大小</span>
            <span class="info-value">{{ detail.fileSizeFormat || '未知' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">文件类型</span>
            <span class="info-value">{{ detail.extendName || '未知' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">关联时间</span>
            <span class="info-value">{{ detail.createTime || '未知' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">索引时间</span>
            <span class="info-value">{{ detail.indexedTime || '未索引' }}</span>
          </div>
        </div>
      </div>

      <div class="detail-section" v-if="detail.parseConfig">
        <div class="section-title">
          <i class="el-icon-setting"></i>
          解析配置
        </div>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">解析模式</span>
            <span class="info-value">{{ getParseModeName(detail.parseConfig.parseMode) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">嵌入模型</span>
            <span class="info-value">{{ detail.parseConfig.embeddingModel || '默认' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">分块大小</span>
            <span class="info-value">{{ detail.parseConfig.chunkSize || 512 }} tokens</span>
          </div>
          <div class="info-item">
            <span class="info-label">重叠大小</span>
            <span class="info-value">{{ detail.parseConfig.chunkOverlap || 50 }} tokens</span>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">
          <i class="el-icon-data-analysis"></i>
          解析结果
        </div>
        <div class="result-content">
          <div class="result-item">
            <span class="result-label">状态</span>
            <span class="result-value">
              <el-tag :type="getStatusType(progressData.status || detail.status)" size="mini" effect="plain">
                {{ getStatusName(progressData.status || detail.status) }}
              </el-tag>
            </span>
          </div>
          <div class="result-item" v-if="progressData.chunkCount || detail.chunkCount">
            <span class="result-label">分块数量</span>
            <span class="result-value">{{ progressData.chunkCount || detail.chunkCount }} 个</span>
          </div>
          <div class="result-item" v-if="progressData.tokenCount">
            <span class="result-label">Token 数量</span>
            <span class="result-value">{{ progressData.tokenCount }}</span>
          </div>
          <div class="result-item" v-if="progressData.processDuration">
            <span class="result-label">处理耗时</span>
            <span class="result-value">{{ progressData.processDuration.toFixed(2) }} 秒</span>
          </div>
          <div class="result-item">
            <span class="result-label">解析进度</span>
            <span class="result-value">
              <el-progress 
                :percentage="progressData.progress || detail.progress || 0" 
                :status="getProgressStatus(progressData.status || detail.status)"
                :stroke-width="10"
              ></el-progress>
            </span>
          </div>
          <div class="result-item" v-if="progressData.progressMsg">
            <span class="result-label">进度信息</span>
            <span class="result-value progress-msg">
              <pre>{{ progressData.progressMsg }}</pre>
            </span>
          </div>
        </div>
      </div>

      <div class="detail-section error-section" v-if="(progressData.status || detail.status) === 'failed' && (progressData.errorMessage || detail.errorMessage)">
        <div class="section-title error-title">
          <i class="el-icon-warning"></i>
          错误信息
        </div>
        <div class="error-message">
          <pre>{{ progressData.errorMessage || detail.errorMessage }}</pre>
        </div>
      </div>

      <div class="detail-section chunks-section" v-if="showChunks && chunks.length > 0">
        <div class="section-title">
          <i class="el-icon-tickets"></i>
          分块列表
          <span class="chunk-count">共 {{ chunksTotal }} 个分块</span>
        </div>
        <div class="chunks-list">
          <div v-for="(chunk, index) in chunks" :key="chunk.id" class="chunk-item">
            <div class="chunk-header">
              <span class="chunk-index">#{{ (chunksPage - 1) * chunksPageSize + index + 1 }}</span>
              <el-tag :type="chunk.available ? 'success' : 'info'" size="mini">
                {{ chunk.available ? '可用' : '禁用' }}
              </el-tag>
            </div>
            <div class="chunk-content">{{ chunk.content }}</div>
          </div>
        </div>
        <div class="chunks-pagination" v-if="chunksTotal > chunksPageSize">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="chunksTotal"
            :page-size="chunksPageSize"
            :current-page="chunksPage"
            @current-change="handleChunksPageChange"
          ></el-pagination>
        </div>
      </div>
    </div>

    <div v-else class="empty-container">
      <i class="el-icon-warning-outline"></i>
      <p>无法获取解析详情</p>
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button 
        v-if="detail && detail.chunkCount > 0" 
        type="text" 
        @click="toggleChunks"
      >
        {{ showChunks ? '隐藏分块' : '查看分块' }}
      </el-button>
      <el-button @click="visible = false">关闭</el-button>
      <el-button 
        v-if="detail && canParse" 
        type="primary" 
        :loading="parsing"
        @click="handleParse"
      >
        {{ (progressData.status || detail.status) === 'failed' ? '重新解析' : '触发解析' }}
      </el-button>
    </span>
  </el-dialog>
</template>

<script>
import knowledgeApi from '@/request/knowledge'

export default {
  name: 'FileParseDetailDialog',
  props: {
    kbId: {
      type: String,
      required: true
    },
    fileId: {
      type: String,
      default: null
    }
  },
  data() {
    return {
      visible: false,
      loading: false,
      parsing: false,
      detail: null,
      currentFileId: null,
      progressData: {},
      progressTimer: null,
      showChunks: false,
      chunks: [],
      chunksTotal: 0,
      chunksPage: 1,
      chunksPageSize: 5
    }
  },
  computed: {
    canParse() {
      const status = this.progressData.status || this.detail?.status
      return ['pending', 'failed', 'indexed'].includes(status)
    }
  },
  beforeDestroy() {
    this.stopProgressPolling()
  },
  methods: {
    async show(fileId) {
      if (fileId) {
        this.currentFileId = fileId
      }
      if (!this.currentFileId) return
      
      this.visible = true
      this.progressData = {}
      this.showChunks = false
      this.chunks = []
      await this.loadDetail()
    },
    async loadDetail() {
      this.loading = true
      try {
        const res = await knowledgeApi.getFileDetail(this.kbId, this.currentFileId)
        if (res.success || res.code === 0 || res.code === 200) {
          this.detail = res.data
          if (this.detail.status === 'parsing') {
            this.startProgressPolling()
          }
        } else {
          this.$message.error(res.message || '获取详情失败')
        }
      } catch (e) {
        console.error('获取解析详情失败:', e)
        this.$message.error('获取详情失败')
      } finally {
        this.loading = false
      }
    },
    async loadProgress() {
      try {
        const res = await knowledgeApi.getFileParsingProgress(this.kbId, this.currentFileId)
        if (res.success || res.code === 0 || res.code === 200) {
          this.progressData = res.data
          if (res.data.status !== 'parsing') {
            this.stopProgressPolling()
            if (res.data.status === 'indexed') {
              this.detail.status = 'indexed'
              this.detail.chunkCount = res.data.chunkCount
              this.detail.progress = res.data.progress
              this.detail.indexedTime = res.data.indexedTime || this.getCurrentTimeStr()
              this.$emit('parsed')
            }
          }
        }
      } catch (e) {
        console.error('获取解析进度失败:', e)
      }
    },
    startProgressPolling() {
      this.stopProgressPolling()
      this.progressTimer = setInterval(() => {
        this.loadProgress()
      }, 3000)
    },
    stopProgressPolling() {
      if (this.progressTimer) {
        clearInterval(this.progressTimer)
        this.progressTimer = null
      }
    },
    async handleParse() {
      this.parsing = true
      try {
        const res = await knowledgeApi.parseFile(this.kbId, this.currentFileId)
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('已触发解析')
          this.progressData = { status: 'parsing', progress: 0 }
          this.startProgressPolling()
          this.$emit('parsed')
        } else {
          this.$message.error(res.message || '触发解析失败')
        }
      } catch (e) {
        console.error('触发解析失败:', e)
        this.$message.error('触发解析失败')
      } finally {
        this.parsing = false
      }
    },
    async toggleChunks() {
      this.showChunks = !this.showChunks
      if (this.showChunks) {
        await this.loadChunks()
      }
    },
    async loadChunks() {
      try {
        const res = await knowledgeApi.getFileChunks(this.kbId, this.currentFileId, {
          page: this.chunksPage,
          pageSize: this.chunksPageSize
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.chunks = res.data.list || []
          this.chunksTotal = res.data.total || 0
        }
      } catch (e) {
        console.error('获取分块列表失败:', e)
      }
    },
    handleChunksPageChange(page) {
      this.chunksPage = page
      this.loadChunks()
    },
    handleClose() {
      this.stopProgressPolling()
      this.detail = null
      this.progressData = {}
      this.showChunks = false
      this.chunks = []
    },
    getProgressStatus(status) {
      if (status === 'indexed') return 'success'
      if (status === 'failed') return 'exception'
      return ''
    },
    getFileIcon(ext) {
      const iconMap = {
        pdf: 'el-icon-document',
        doc: 'el-icon-document',
        docx: 'el-icon-document',
        xls: 'el-icon-s-grid',
        xlsx: 'el-icon-s-grid',
        ppt: 'el-icon-data-board',
        pptx: 'el-icon-data-board',
        jpg: 'el-icon-picture',
        jpeg: 'el-icon-picture',
        png: 'el-icon-picture',
        gif: 'el-icon-picture',
        txt: 'el-icon-document',
        md: 'el-icon-document'
      }
      return iconMap[ext?.toLowerCase()] || 'el-icon-document'
    },
    getStatusType(status) {
      const types = {
        pending: 'info',
        parsing: 'warning',
        indexed: 'success',
        failed: 'danger',
        disabled: 'info',
        cancelled: 'info'
      }
      return types[status] || 'info'
    },
    getStatusName(status) {
      const names = {
        pending: '待解析',
        parsing: '解析中',
        indexed: '已索引',
        failed: '解析失败',
        disabled: '已禁用',
        cancelled: '已取消'
      }
      return names[status] || status
    },
    getStatusIcon(status) {
      const icons = {
        pending: 'el-icon-time',
        parsing: 'el-icon-loading',
        indexed: 'el-icon-success',
        failed: 'el-icon-error',
        disabled: 'el-icon-remove',
        cancelled: 'el-icon-close'
      }
      return icons[status] || 'el-icon-question'
    },
    getParseModeName(mode) {
      const names = {
        naive: '通用解析',
        qa: '问答解析',
        table: '表格解析',
        paper: '论文解析',
        book: '书籍解析',
        laws: '法律文档',
        manual: '手册解析',
        picture: '图片解析'
      }
      return names[mode] || mode || '通用解析'
    },
    getCurrentTimeStr() {
      const now = new Date()
      const pad = (n) => String(n).padStart(2, '0')
      return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
    }
  }
}
</script>

<style scoped lang="stylus">
.loading-container,
.empty-container
  text-align center
  padding 60px 20px
  color #909399

  i
    font-size 48px
    margin-bottom 16px

  p
    margin 0
    font-size 14px

.detail-content
  max-height 65vh
  overflow-y auto

  .file-header
    display flex
    align-items flex-start
    margin-bottom 24px
    padding-bottom 16px
    border-bottom 1px solid #f0f0f0

    .file-icon
      width 56px
      height 56px
      background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
      border-radius 12px
      display flex
      align-items center
      justify-content center
      margin-right 16px

      i
        font-size 28px
        color #fff

    .file-title
      flex 1

      h3
        margin 0 0 8px
        font-size 16px
        font-weight 600
        color #303133
        word-break break-all

      .file-status
        display flex
        gap 8px

        .el-tag i
          margin-right 4px

  .detail-section
    margin-bottom 20px

    .section-title
      font-size 14px
      font-weight 500
      color #303133
      margin-bottom 12px
      display flex
      align-items center

      i
        margin-right 8px
        color #409eff

      .chunk-count
        margin-left auto
        font-size 12px
        color #909399
        font-weight normal

    .info-grid
      display grid
      grid-template-columns repeat(2, 1fr)
      gap 12px
      background #f5f7fa
      border-radius 8px
      padding 16px

      .info-item
        display flex
        flex-direction column
        gap 4px

        .info-label
          font-size 12px
          color #909399

        .info-value
          font-size 14px
          color #303133

    .result-content
      background #f5f7fa
      border-radius 8px
      padding 16px

      .result-item
        display flex
        align-items flex-start
        margin-bottom 12px

        &:last-child
          margin-bottom 0

        .result-label
          width 80px
          font-size 12px
          color #909399
          flex-shrink 0
          padding-top 2px

        .result-value
          flex 1
          font-size 14px
          color #303133

          &.progress-msg
            pre
              margin 0
              font-size 11px
              color #606266
              white-space pre-wrap
              word-break break-all
              font-family inherit
              background #fff
              padding 8px
              border-radius 4px
              max-height 100px
              overflow-y auto

  .error-section
    .error-title
      color #f56c6c

      i
        color #f56c6c

    .error-message
      background #fef0f0
      border 1px solid #fde2e2
      border-radius 8px
      padding 12px

      pre
        margin 0
        font-size 12px
        color #f56c6c
        white-space pre-wrap
        word-break break-all
        font-family inherit

  .chunks-section
    .chunks-list
      max-height 300px
      overflow-y auto

      .chunk-item
        background #fff
        border 1px solid #e4e7ed
        border-radius 6px
        padding 12px
        margin-bottom 8px

        &:last-child
          margin-bottom 0

        .chunk-header
          display flex
          justify-content space-between
          align-items center
          margin-bottom 8px

          .chunk-index
            font-size 12px
            font-weight 500
            color #409eff

        .chunk-content
          font-size 13px
          color #303133
          line-height 1.6
          display -webkit-box
          -webkit-line-clamp 3
          -webkit-box-orient vertical
          overflow hidden
          text-overflow ellipsis

    .chunks-pagination
      margin-top 12px
      text-align center

.dialog-footer
  display flex
  justify-content flex-end
  gap 8px
</style>
