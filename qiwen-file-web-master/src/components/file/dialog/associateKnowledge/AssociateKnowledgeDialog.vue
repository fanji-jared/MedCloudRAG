<template>
  <el-dialog
    title="关联知识库"
    :visible.sync="visible"
    width="500px"
    @close="handleClose"
  >
    <div class="associate-knowledge-dialog">
      <div class="file-info">
        <i class="el-icon-document"></i>
        <span>{{ fileInfo.fileName }}</span>
      </div>
      
      <el-divider></el-divider>
      
      <div class="kb-select-section">
        <p class="section-title">选择要关联的知识库：</p>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索知识库"
          prefix-icon="el-icon-search"
          size="small"
          clearable
          style="margin-bottom: 12px"
        ></el-input>
        
        <div class="kb-list" v-loading="listLoading">
          <div
            v-for="kb in filteredKnowledgeBases"
            :key="kb.id"
            class="kb-item"
            :class="{ active: selectedKB === kb.id }"
            @click="selectedKB = kb.id"
          >
            <div class="kb-icon">
              <i class="el-icon-reading"></i>
            </div>
            <div class="kb-info">
              <div class="kb-name">{{ kb.name }}</div>
              <div class="kb-meta">
                <span>{{ kb.fileCount || 0 }} 个文件</span>
                <span>·</span>
                <span>{{ kb.status === 'ready' ? '就绪' : '处理中' }}</span>
              </div>
            </div>
            <i v-if="selectedKB === kb.id" class="el-icon-check check-icon"></i>
          </div>
          
          <el-empty
            v-if="!listLoading && filteredKnowledgeBases.length === 0"
            description="暂无知识库"
            :image-size="60"
          ></el-empty>
        </div>
      </div>
    </div>
    
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleConfirm" :loading="loading" :disabled="!selectedKB">
        确认关联
      </el-button>
    </span>
  </el-dialog>
</template>

<script>
import { getKbList, associateFilesToKb } from '_r/kb.js'

export default {
  name: 'AssociateKnowledgeDialog',
  data() {
    return {
      visible: false,
      loading: false,
      listLoading: false,
      searchKeyword: '',
      selectedKB: '',
      knowledgeBases: [],
      fileInfo: {}
    }
  },
  computed: {
    filteredKnowledgeBases() {
      if (!this.searchKeyword) {
        return this.knowledgeBases
      }
      return this.knowledgeBases.filter(kb =>
        kb.name.toLowerCase().includes(this.searchKeyword.toLowerCase())
      )
    }
  },
  watch: {
    visible(val) {
      if (val) {
        this.loadKnowledgeBases()
      }
    }
  },
  methods: {
    async loadKnowledgeBases() {
      this.listLoading = true
      try {
        const res = await getKbList({ currentPage: 1, pageCount: 100 })
        if (res.success && res.data) {
          this.knowledgeBases = res.data.list || []
        } else {
          this.$message.error(res.message || '获取知识库列表失败')
        }
      } catch (e) {
        console.error('加载知识库列表失败:', e)
        this.$message.error('加载知识库列表失败')
      } finally {
        this.listLoading = false
      }
    },
    
    handleClose() {
      this.visible = false
      this.selectedKB = ''
      this.searchKeyword = ''
      this.callback('cancel')
    },
    
    async handleConfirm() {
      if (!this.selectedKB) {
        this.$message.warning('请选择要关联的知识库')
        return
      }
      
      this.loading = true
      try {
        const res = await associateFilesToKb(this.selectedKB, {
          userFileIds: [this.fileInfo.userFileId]
        })
        
        if (res.success) {
          this.$message.success('关联成功')
          this.visible = false
          this.callback('confirm', { kbId: this.selectedKB })
        } else {
          this.$message.error(res.message || '关联失败')
        }
      } catch (e) {
        console.error('关联知识库失败:', e)
        this.$message.error('关联失败')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.associate-knowledge-dialog
  .file-info
    display flex
    align-items center
    padding 12px
    background #f5f7fa
    border-radius 8px
    
    i
      font-size 24px
      color #409eff
      margin-right 12px
    
    span
      font-size 14px
      color #303133
  
  .kb-select-section
    .section-title
      margin 0 0 12px
      font-size 14px
      color #606266
    
    .kb-list
      max-height 300px
      overflow-y auto
      
      .kb-item
        display flex
        align-items center
        padding 12px
        border 1px solid #e4e7ed
        border-radius 8px
        margin-bottom 8px
        cursor pointer
        transition all 0.2s
        
        &:hover
          border-color #409eff
          background #f5f7fa
        
        &.active
          border-color #409eff
          background #ecf5ff
          
          .kb-icon
            background #409eff
            color #fff
        
        .kb-icon
          width 40px
          height 40px
          background #f0f2f5
          border-radius 8px
          display flex
          align-items center
          justify-content center
          margin-right 12px
          
          i
            font-size 20px
            color #409eff
        
        .kb-info
          flex 1
          
          .kb-name
            font-size 14px
            color #303133
            margin-bottom 4px
          
          .kb-meta
            font-size 12px
            color #909399
            
            span
              margin-right 4px
        
        .check-icon
          color #409eff
          font-size 18px
</style>
