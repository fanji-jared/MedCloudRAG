<template>
  <el-dialog
    title="智能文件命名建议"
    :visible.sync="visible"
    width="550px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="rename-content">
      <div class="current-name">
        <span class="label">当前文件名：</span>
        <span class="name">{{ fileInfo.fileName }}.{{ fileInfo.extendName }}</span>
      </div>

      <div class="suggestions-section" v-if="suggestions.length > 0">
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

      <div class="custom-name-section">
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
        <span>正在分析文件内容...</span>
      </div>
    </div>

    <div slot="footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="applyRename" :disabled="!canSubmit">
        应用命名
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
import { mock } from '@/mock'

export default {
  name: 'RenameSuggestDialog',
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
      suggestions: [],
      selectedName: '',
      customName: ''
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
      if (val && this.fileInfo?.userFileId) {
        this.loadSuggestions()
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
      this.loading = true
      this.suggestions = []
      this.selectedName = ''
      this.customName = ''
      
      try {
        const res = await mock.fileRename.mockGetRenameSuggestions({
          fileId: this.fileInfo.userFileId,
          originalName: this.fileInfo.fileName,
          summary: this.fileInfo.summary || ''
        })
        if ((res.success || res.code === 0 || res.code === 200) && res.data.suggestions) {
          this.suggestions = res.data.suggestions
        }
      } catch (e) {
        console.error(e)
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

      try {
        const res = await mock.file.mockRenameFile(this.fileInfo.userFileId, this.newName)
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('文件重命名成功')
          this.callback('confirm', this.newName)
        } else {
          this.$message.error(res.message || '重命名失败')
        }
      } catch (e) {
        console.error(e)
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
</style>
