<template>
  <div class="system-monitor-container">
    <el-card class="monitor-card">
      <div slot="header" class="card-header">
        <span class="header-title">系统监控</span>
        <el-button type="primary" icon="el-icon-refresh" @click="loadMonitorData">刷新</el-button>
      </div>
      
      <!-- 系统状态概览 -->
      <div class="overview-stats">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon cpu-icon">
                  <i class="el-icon-cpu"></i>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ systemStats.cpuUsage }}%</div>
                  <div class="stat-label">CPU使用率</div>
                </div>
              </div>
              <el-progress
                :percentage="systemStats.cpuUsage"
                :color="getProgressColor(systemStats.cpuUsage)"
                :stroke-width="6"
                style="margin-top: 10px"
              ></el-progress>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon memory-icon">
                  <i class="el-icon-tickets"></i>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ systemStats.memoryUsage }}%</div>
                  <div class="stat-label">内存使用率</div>
                </div>
              </div>
              <el-progress
                :percentage="systemStats.memoryUsage"
                :color="getProgressColor(systemStats.memoryUsage)"
                :stroke-width="6"
                style="margin-top: 10px"
              ></el-progress>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon disk-icon">
                  <i class="el-icon-folder-opened"></i>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ systemStats.diskUsage }}%</div>
                  <div class="stat-label">磁盘使用率</div>
                </div>
              </div>
              <el-progress
                :percentage="systemStats.diskUsage"
                :color="getProgressColor(systemStats.diskUsage)"
                :stroke-width="6"
                style="margin-top: 10px"
              ></el-progress>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-icon network-icon">
                  <i class="el-icon-connection"></i>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ systemStats.networkStatus }}</div>
                  <div class="stat-label">网络状态</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 系统详细信息 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card class="detail-card">
            <div slot="header">
              <span class="detail-title">服务器信息</span>
            </div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="操作系统">
                {{ systemInfo.os }}
              </el-descriptions-item>
              <el-descriptions-item label="系统架构">
                {{ systemInfo.arch }}
              </el-descriptions-item>
              <el-descriptions-item label="服务器版本">
                {{ systemInfo.version }}
              </el-descriptions-item>
              <el-descriptions-item label="运行时间">
                {{ systemInfo.uptime }}
              </el-descriptions-item>
              <el-descriptions-item label="CPU核心数">
                {{ systemInfo.cpuCount }}
              </el-descriptions-item>
              <el-descriptions-item label="CPU型号">
                {{ systemInfo.cpuModel }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="detail-card">
            <div slot="header">
              <span class="detail-title">存储信息</span>
            </div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="总存储">
                {{ formatFileSize(systemInfo.totalDiskSpace) }}
              </el-descriptions-item>
              <el-descriptions-item label="已用存储">
                {{ formatFileSize(systemInfo.usedDiskSpace) }}
              </el-descriptions-item>
              <el-descriptions-item label="可用存储">
                {{ formatFileSize(systemInfo.freeDiskSpace) }}
              </el-descriptions-item>
              <el-descriptions-item label="存储路径">
                {{ systemInfo.diskPath }}
              </el-descriptions-item>
              <el-descriptions-item label="内存总量">
                {{ formatFileSize(systemInfo.totalMemory) }}
              </el-descriptions-item>
              <el-descriptions-item label="已用内存">
                {{ formatFileSize(systemInfo.usedMemory) }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 服务状态 -->
      <el-card class="service-card" style="margin-top: 20px">
        <div slot="header">
          <span class="detail-title">服务状态</span>
        </div>
        <el-table :data="services" style="width: 100%" border>
          <el-table-column prop="name" label="服务名称" width="200"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="getServiceStatusType(scope.row.status)">
                {{ getServiceStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="version" label="版本" width="100"></el-table-column>
          <el-table-column prop="port" label="端口" width="100"></el-table-column>
          <el-table-column prop="startTime" label="启动时间"></el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button
                type="text"
                size="small"
                @click="handleServiceAction(scope.row, 'restart')"
                :disabled="scope.row.status !== 'running'"
              >重启</el-button>
              <el-button
                type="text"
                size="small"
                @click="handleServiceAction(scope.row, 'stop')"
                :disabled="scope.row.status !== 'running'"
              >停止</el-button>
              <el-button
                type="text"
                size="small"
                @click="handleServiceAction(scope.row, 'start')"
                :disabled="scope.row.status === 'running'"
              >启动</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      
      <!-- 用户统计 -->
      <el-card class="user-stats-card" style="margin-top: 20px">
        <div slot="header">
          <span class="detail-title">用户统计</span>
        </div>
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="user-stat-item">
              <div class="stat-number">{{ userStats.totalUsers }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="user-stat-item">
              <div class="stat-number">{{ userStats.activeUsers }}</div>
              <div class="stat-label">活跃用户</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="user-stat-item">
              <div class="stat-number">{{ userStats.todayNewUsers }}</div>
              <div class="stat-label">今日新增</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="user-stat-item">
              <div class="stat-number">{{ userStats.onlineUsers }}</div>
              <div class="stat-label">在线用户</div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { mock } from '@/mock'
import common from '@/libs/globalFunction/common.js'

export default {
  name: 'SystemMonitor',
  data() {
    return {
      systemStats: {
        cpuUsage: 45,
        memoryUsage: 62,
        diskUsage: 78,
        networkStatus: '正常'
      },
      systemInfo: {
        os: 'Linux Ubuntu 20.04 LTS',
        arch: 'x86_64',
        version: 'RAGFlow v0.23.1',
        uptime: '7天 3小时 25分钟',
        cpuCount: 8,
        cpuModel: 'Intel(R) Core(TM) i7-10700K CPU @ 3.80GHz',
        totalDiskSpace: 1099511627776, // 1TB
        usedDiskSpace: 858993459200, // 800GB
        freeDiskSpace: 240518168576, // 224GB
        diskPath: '/data/storage',
        totalMemory: 17179869184, // 16GB
        usedMemory: 10737418240 // 10GB
      },
      services: [
        {
          name: 'RAGFlow Server',
          status: 'running',
          version: 'v0.23.1',
          port: 8080,
          startTime: '2024-01-15 10:30:00'
        },
        {
          name: 'Database',
          status: 'running',
          version: 'PostgreSQL 13.12',
          port: 5432,
          startTime: '2024-01-15 10:30:00'
        },
        {
          name: 'Redis Cache',
          status: 'running',
          version: 'Redis 6.2.12',
          port: 6379,
          startTime: '2024-01-15 10:30:00'
        },
        {
          name: 'MinIO Storage',
          status: 'running',
          version: 'RELEASE.2023-10-07T16-38-58Z',
          port: 9000,
          startTime: '2024-01-15 10:30:00'
        }
      ],
      userStats: {
        totalUsers: 1256,
        activeUsers: 842,
        todayNewUsers: 12,
        onlineUsers: 47
      }
    }
  },
  created() {
    this.loadMonitorData()
    // 定时刷新数据
    this.timer = setInterval(() => {
      this.loadMonitorData()
    }, 30000) // 每30秒刷新一次
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    async loadMonitorData() {
      try {
        // 模拟获取系统监控数据
        const res = await mock.admin.mockGetMonitorData()
        if (res.success || res.code === 0 || res.code === 200) {
          // 更新数据
          this.systemStats = res.data.systemStats || this.systemStats
          this.systemInfo = res.data.systemInfo || this.systemInfo
          this.services = res.data.services || this.services
          this.userStats = res.data.userStats || this.userStats
        }
      } catch (e) {
        console.error('加载监控数据失败:', e)
        // 保持原有数据不变
      }
    },
    
    getProgressColor(percentage) {
      if (percentage > 80) return '#F56C6C'
      if (percentage > 60) return '#E6A23C'
      return '#67C23A'
    },
    
    getServiceStatusType(status) {
      const types = {
        running: 'success',
        stopped: 'danger',
        restarting: 'warning',
        unknown: 'info'
      }
      return types[status] || 'info'
    },
    
    getServiceStatusText(status) {
      const texts = {
        running: '运行中',
        stopped: '已停止',
        restarting: '重启中',
        unknown: '未知'
      }
      return texts[status] || '未知'
    },
    
    handleServiceAction(service, action) {
      this.$confirm(`确定要${this.getActionText(action)}服务"${service.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          // 模拟服务操作
          const res = await mock.admin.mockServiceAction({
            serviceName: service.name,
            action: action
          })
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success(`${this.getActionText(action)}成功`)
            // 模拟更新服务状态
            const serviceIndex = this.services.findIndex(s => s.name === service.name)
            if (serviceIndex !== -1) {
              if (action === 'start') {
                this.services[serviceIndex].status = 'running'
              } else if (action === 'stop') {
                this.services[serviceIndex].status = 'stopped'
              } else if (action === 'restart') {
                this.services[serviceIndex].status = 'restarting'
                // 3秒后恢复正常状态
                setTimeout(() => {
                  this.services[serviceIndex].status = 'running'
                }, 3000)
              }
            }
          } else {
            this.$message.error(`${this.getActionText(action)}失败`)
          }
        } catch (e) {
          this.$message.error(`${this.getActionText(action)}失败`)
        }
      }).catch(() => {
        // 取消操作
      })
    },
    
    getActionText(action) {
      const actions = {
        start: '启动',
        stop: '停止',
        restart: '重启'
      }
      return actions[action] || action
    },
    
    formatFileSize(bytes) {
      return common.calculateFileSize(bytes)
    }
  }
}
</script>

<style lang="stylus" scoped>
.system-monitor-container
  .monitor-card
    .card-header
      display flex
      justify-content space-between
      align-items center
      .header-title
        font-size 18px
        font-weight bold
    
    .overview-stats
      .stat-card
        height 120px
        .stat-content
          display flex
          align-items center
          .stat-icon
            width 50px
            height 50px
            border-radius 50%
            display flex
            align-items center
            justify-content center
            margin-right 15px
            font-size 24px
            &.cpu-icon
              background-color rgba(64, 158, 255, 0.1)
              color #409EFF
            &.memory-icon
              background-color rgba(103, 194, 58, 0.1)
              color #67C23A
            &.disk-icon
              background-color rgba(230, 162, 60, 0.1)
              color #E6A23C
            &.network-icon
              background-color rgba(245, 108, 108, 0.1)
              color #F56C6C
          .stat-info
            flex 1
            .stat-value
              font-size 24px
              font-weight bold
              color #303133
            .stat-label
              font-size 14px
              color #909399
    
    .detail-card
      .detail-title
        font-size 16px
        font-weight bold
    
    .service-card
      .detail-title
        font-size 16px
        font-weight bold
    
    .user-stats-card
      .user-stat-item
        text-align center
        padding 20px
        border 1px solid #EBEEF5
        border-radius 4px
        .stat-number
          font-size 28px
          font-weight bold
          color #303133
        .stat-label
          font-size 14px
          color #909399
          margin-top 10px
</style>