<template>
  <div class="medical-file-list">
    <div class="list-header">
      <h3>医疗文件列表</h3>
      <div class="list-actions">
        <el-input-number
          v-model="pageSize"
          :min="10"
          :max="100"
          @change="handlePageSizeChange"
          style="width: 100px"
        ></el-input-number>
        <span>条/页</span>
      </div>
    </div>

    <el-table
      :data="paginatedFiles"
      stripe
      border
      style="width: 100%"
    >
      <el-table-column prop="name" label="文件名称" width="200">
        <template slot-scope="scope">
          <div class="file-name-cell">
            <i :class="getFileIcon(scope.row.type)"></i>
            {{ scope.row.name }}
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="sizeFormat" label="大小" width="80"></el-table-column>

      <el-table-column label="医疗信息" width="200">
        <template slot-scope="scope">
          <div v-if="scope.row.metadata" class="medical-info">
            <p><strong>分类:</strong> {{ scope.row.metadata.fileType }}</p>
            <p v-if="scope.row.metadata.patientName">
              <strong>患者:</strong> {{ scope.row.metadata.patientName }}
            </p>
            <p v-if="scope.row.metadata.diagnosis">
              <strong>诊断:</strong> {{ scope.row.metadata.diagnosis }}
            </p>
          </div>
          <span v-else style="color: #999">未设置</span>
        </template>
      </el-table-column>

      <el-table-column prop="uploadTime" label="上传时间" width="150"></el-table-column>

      <el-table-column label="操作" width="150">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="preview(scope.row)">预览</el-button>
          <el-button size="small" @click="editMetadata(scope.row)">编辑信息</el-button>
          <el-button size="small" type="danger" @click="deleteFile(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        :current-page="currentPage"
        :page-size="pageSize"
        layout="prev, pager, next"
        :total="files.length"
        @current-change="handlePageChange"
      ></el-pagination>
    </div>

    <!-- 元数据编辑对话框 -->
    <MedicalFileMetadata
      ref="metadata"
      @save="onMetadataSave"
    ></MedicalFileMetadata>
  </div>
</template>

<script>
import MedicalFileMetadata from './MedicalFileMetadata.vue'

export default {
  name: 'MedicalFileList',
  components: {
    MedicalFileMetadata
  },
  props: {
    files: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      currentPage: 1,
      pageSize: 10
    }
  },
  computed: {
    paginatedFiles() {
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.files.slice(start, end)
    }
  },
  methods: {
    getFileIcon(type) {
      const iconMap = {
        pdf: 'el-icon-document',
        doc: 'el-icon-document',
        docx: 'el-icon-document',
        xlsx: 'el-icon-document-copy',
        jpg: 'el-icon-picture',
        png: 'el-icon-picture',
        dcm: 'el-icon-video-play',
        video: 'el-icon-video-play',
        mp3: 'el-icon-service'
      }
      return iconMap[type] || 'el-icon-document'
    },
    preview(file) {
      this.$message.info(`预览文件: ${file.name}`)
    },
    editMetadata(file) {
      this.$refs.metadata.open(file)
      this.editingFile = file
    },
    deleteFile(file) {
      this.$confirm('确定删除这个文件吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$emit('delete', file)
        this.$message.success('文件已删除')
      }).catch(() => {})
    },
    onMetadataSave(metadata) {
      this.$emit('metadata-save', { file: this.editingFile, metadata })
    },
    handlePageChange(page) {
      this.currentPage = page
    },
    handlePageSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
    }
  }
}
</script>

<style scoped lang="stylus">
.medical-file-list
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

.list-header
  display flex
  justify-content space-between
  align-items center
  margin-bottom 20px

  h3
    margin 0
    font-size 16px
    color #333

  .list-actions
    display flex
    align-items center
    gap 10px

.file-name-cell
  display flex
  align-items center
  gap 8px

  i
    font-size 18px
    color #409eff

.medical-info
  font-size 12px
  color #666
  line-height 1.6

  p
    margin 0
    white-space nowrap
    overflow hidden
    text-overflow ellipsis

.pagination
  margin-top 20px
  text-align center
</style>
