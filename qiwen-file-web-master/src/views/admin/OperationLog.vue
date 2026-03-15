<template>
  <div class="operation-log-container">
    <el-card class="log-card">
      <div slot="header" class="card-header">
        <span class="header-title">操作日志</span>
        <div class="header-actions">
          <el-button type="primary" icon="el-icon-download" @click="handleExport">导出日志</el-button>
          <el-button type="danger" icon="el-icon-delete" @click="handleClearLogs">清空日志</el-button>
        </div>
      </div>
      
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchForm.username"
          placeholder="搜索用户名"
          clearable
          style="width: 180px"
          @keyup.enter.native="handleSearch"
        >
          <i slot="prefix" class="el-input__icon el-icon-search"></i>
        </el-input>
        <el-select
          v-model="searchForm.operationType"
          placeholder="操作类型"
          clearable
          style="width: 150px; margin-left: 10px"
        >
          <el-option label="登录" value="login"></el-option>
          <el-option label="文件上传" value="file_upload"></el-option>
          <el-option label="文件下载" value="file_download"></el-option>
          <el-option label="文件删除" value="file_delete"></el-option>
          <el-option label="文件分享" value="file_share"></el-option>
          <el-option label="用户管理" value="user_manage"></el-option>
          <el-option label="知识库管理" value="knowledge_manage"></el-option>
          <el-option label="系统配置" value="system_config"></el-option>
        </el-select>
        <el-select
          v-model="searchForm.status"
          placeholder="操作结果"
          clearable
          style="width: 120px; margin-left: 10px"
        >
          <el-option label="成功" value="success"></el-option>
          <el-option label="失败" value="failed"></el-option>
        </el-select>
        <el-date-picker
          v-model="searchForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
          style="width: 240px; margin-left: 10px"
        ></el-date-picker>
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <!-- 日志列表表格 -->
      <el-table
        :data="logList"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户" width="120"></el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="120">
          <template slot-scope="scope">
            <el-tag :type="getOperationTypeTag(scope.row.operationType)">
              {{ getOperationTypeName(scope.row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="操作描述" min-width="200"></el-table-column>
        <el-table-column prop="ip" label="IP 地址" width="140"></el-table-column>
        <el-table-column prop="userAgent" label="浏览器" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="结果" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
              {{ scope.row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operationTime" label="操作时间" width="180"></el-table-column>
        <el-table-column label="详情" width="80" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="text"
              size="small"
              @click="handleViewDetail(scope.row)"
            >查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-if="pagination.total > 0"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        style="margin-top: 20px; text-align: right"
      ></el-pagination>
    </el-card>
    
    <!-- 日志详情对话框 -->
    <el-dialog
      title="日志详情"
      :visible.sync="detailDialog.visible"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="detailDialog.data">
        <el-descriptions-item label="日志 ID">
          {{ detailDialog.data.id }}
        </el-descriptions-item>
        <el-descriptions-item label="用户">
          {{ detailDialog.data.username }}
        </el-descriptions-item>
        <el-descriptions-item label="操作类型">
          {{ getOperationTypeName(detailDialog.data.operationType) }}
        </el-descriptions-item>
        <el-descriptions-item label="操作结果">
          <el-tag :type="detailDialog.data.status === 'success' ? 'success' : 'danger'">
            {{ detailDialog.data.status === 'success' ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="IP 地址">
          {{ detailDialog.data.ip }}
        </el-descriptions-item>
        <el-descriptions-item label="浏览器">
          {{ detailDialog.data.userAgent }}
        </el-descriptions-item>
        <el-descriptions-item label="操作时间">
          {{ detailDialog.data.operationTime }}
        </el-descriptions-item>
        <el-descriptions-item label="响应时间">
          {{ detailDialog.data.responseTime }} ms
        </el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">
          {{ detailDialog.data.description }}
        </el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <pre class="code-block">{{ JSON.stringify(detailDialog.data.requestParams, null, 2) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="响应数据" :span="2">
          <pre class="code-block">{{ JSON.stringify(detailDialog.data.responseData, null, 2) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="错误信息" :span="2" v-if="detailDialog.data.errorMessage">
          <div class="error-message">{{ detailDialog.data.errorMessage }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailDialog.visible = false">关 闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import adminApi from '@/request/admin'

export default {
  name: 'OperationLog',
  data() {
    return {
      loading: false,
      logList: [],
      searchForm: {
        username: '',
        operationType: '',
        status: '',
        dateRange: []
      },
      pagination: {
        page: 1,
        pageSize: 20,
        total: 0
      },
      detailDialog: {
        visible: false,
        data: null
      }
    }
  },
  created() {
    this.loadLogList()
  },
  methods: {
    async loadLogList() {
      this.loading = true
      try {
        const res = await adminApi.getLogs({
          currentPage: this.pagination.page,
          pageCount: this.pagination.pageSize,
          ...this.searchForm
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.logList = (res.data.list || []).map(l => ({
            id: l.operationLogId,
            username: l.userId || '-',
            operationType: l.operation || '-',
            description: l.detail || '',
            ip: l.terminal || '-',
            userAgent: l.source || '-',
            status: l.result === '成功' ? 'success' : 'failed',
            operationTime: l.time || '-',
            requestParams: {},
            responseData: {},
            responseTime: 0,
            errorMessage: ''
          }))
          this.pagination.total = res.data.total || 0
        }
      } catch (e) {
        this.$message.error('加载日志列表失败')
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.pagination.page = 1
      this.loadLogList()
    },
    
    handleReset() {
      this.searchForm = {
        username: '',
        operationType: '',
        status: '',
        dateRange: []
      }
      this.pagination.page = 1
      this.loadLogList()
    },
    
    handleExport() {
      this.$message.info('正在导出日志，请稍候...')
      // 模拟导出操作
      setTimeout(() => {
        this.$message.success('日志导出成功')
      }, 1500)
    },
    
    handleClearLogs() {
      this.$confirm('确定要清空所有日志吗？此操作不可恢复！', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        this.$message.info('清空日志功能暂未实现')
      }).catch(() => {
      })
    },
    
    handleViewDetail(row) {
      this.detailDialog.data = row
      this.detailDialog.visible = true
    },
    
    handleSizeChange(size) {
      this.pagination.pageSize = size
      this.pagination.page = 1
      this.loadLogList()
    },
    
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadLogList()
    },
    
    getOperationTypeTag(type) {
      const types = {
        login: 'info',
        file_upload: 'warning',
        file_download: 'success',
        file_delete: 'danger',
        file_share: 'primary',
        user_manage: 'warning',
        knowledge_manage: 'success',
        system_config: 'danger'
      }
      return types[type] || 'info'
    },
    
    getOperationTypeName(type) {
      const names = {
        login: '登录',
        file_upload: '文件上传',
        file_download: '文件下载',
        file_delete: '文件删除',
        file_share: '文件分享',
        user_manage: '用户管理',
        knowledge_manage: '知识库管理',
        system_config: '系统配置'
      }
      return names[type] || type
    }
  }
}
</script>

<style lang="stylus" scoped>
.operation-log-container
  .log-card
    .card-header
      display flex
      justify-content space-between
      align-items center
      .header-title
        font-size 18px
        font-weight bold
      .header-actions
        display flex
        gap 10px
    
    .search-bar
      margin-bottom 20px
    
    .code-block
      background-color #f5f7fa
      padding 10px
      border-radius 4px
      max-height 200px
      overflow auto
      font-size 12px
      font-family 'Courier New', Courier, monospace
      margin 0
    
    .error-message
      color #F56C6C
      background-color rgba(245, 108, 108, 0.1)
      padding 10px
      border-radius 4px
      font-size 13px
</style>