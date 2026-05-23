<template>
  <div class="admin-container">
    <!-- 导航标签 -->
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <!-- 用户管理标签 -->
      <el-tab-pane label="用户管理" name="users">
        <div class="tab-content">
          <!-- 操作按钮 -->
          <div class="toolbar">
            <el-button type="primary" icon="el-icon-plus" @click="showAddUserDialog">新增用户</el-button>
            <el-button @click="batchAssignQuota" v-if="selectedUsers.length > 0">批量分配配额</el-button>
            <span v-if="selectedUsers.length > 0" class="selection-info">已选择 {{ selectedUsers.length }} 个用户</span>
          </div>
          
          <!-- 搜索和过滤 -->
          <div class="search-bar">
            <el-select
              v-model="userSearchField"
              placeholder="请选择搜索字段"
              class="search-field-select"
            >
              <el-option label="真实名称" value="realName"></el-option>
              <el-option label="用户名" value="username"></el-option>
              <el-option label="邮箱" value="email"></el-option>
              <el-option label="电话" value="phone"></el-option>
            </el-select>
            <el-input
              v-model="userSearchQuery"
              :placeholder="'搜索' + getSearchFieldLabel(userSearchField) + '...'"
              class="search-input"
            ></el-input>
            <el-select
              v-model="userRoleFilter"
              placeholder="角色筛选"
              class="role-filter"
              clearable
            >
              <el-option label="医生" value="doctor"></el-option>
              <el-option label="患者" value="patient"></el-option>
              <el-option label="管理员" value="admin"></el-option>
            </el-select>
          </div>

          <!-- 用户列表表格 -->
          <el-table
            :data="filteredUsers"
            stripe
            border
            @selection-change="handleSelectionChange"
            style="width: 100%; margin-top: 20px"
          >
            <el-table-column type="selection" width="50"></el-table-column>
            <el-table-column prop="id" label="ID" width="60"></el-table-column>
            <el-table-column prop="username" label="用户名" width="120"></el-table-column>
            <el-table-column prop="realName" label="真实名称" width="100"></el-table-column>
            <el-table-column prop="email" label="邮箱" width="150"></el-table-column>
            <el-table-column prop="phone" label="电话" width="120"></el-table-column>
            <el-table-column label="角色" width="80">
              <template slot-scope="scope">
                <el-tag
                  :type="scope.row.role === 'admin' ? 'danger' : (scope.row.role === 'doctor' ? 'primary' : 'success')"
                >
                  {{ getRoleLabel(scope.row.role) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="存储配额" width="120">
              <template slot-scope="scope">
                {{ (scope.row.storageQuota / 1024 / 1024 / 1024).toFixed(2) }} GB
              </template>
            </el-table-column>
            <el-table-column label="已用存储" width="120">
              <template slot-scope="scope">
                {{ (scope.row.usedStorage / 1024 / 1024 / 1024).toFixed(2) }} GB
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 'active' ? 'success' : 'info'">
                  {{ scope.row.status === 'active' ? '活跃' : '非活跃' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" :resizable="false">
              <template slot-scope="scope">
                <div class="action-buttons">
                  <el-button size="small" @click="editUser(scope.row)">编辑</el-button>
                  <el-button size="small" @click="modifyQuota(scope.row)">配额</el-button>
                  <el-button size="small" type="danger" @click="deleteUser(scope.row)">删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 系统监控标签 -->
      <el-tab-pane label="系统监控" name="monitor">
        <div class="tab-content">
          <!-- 系统状态概览 -->
          <div class="monitor-overview">
            <div class="status-card">
              <div class="status-icon cpu">CPU</div>
              <div class="status-info">
                <h4>CPU使用率</h4>
                <p class="value">{{ systemMonitor.cpuUsage }}%</p>
                <el-progress
                  :percentage="systemMonitor.cpuUsage"
                  :color="getProgressColor(systemMonitor.cpuUsage)"
                ></el-progress>
              </div>
            </div>
            <div class="status-card">
              <div class="status-icon memory">内存</div>
              <div class="status-info">
                <h4>内存使用率</h4>
                <p class="value">{{ systemMonitor.memoryUsage }}%</p>
                <el-progress
                  :percentage="systemMonitor.memoryUsage"
                  :color="getProgressColor(systemMonitor.memoryUsage)"
                ></el-progress>
              </div>
            </div>
            <div class="status-card">
              <div class="status-icon disk">磁盘</div>
              <div class="status-info">
                <h4>磁盘使用率</h4>
                <p class="value">{{ systemMonitor.diskUsage }}%</p>
                <el-progress
                  :percentage="systemMonitor.diskUsage"
                  :color="getProgressColor(systemMonitor.diskUsage)"
                ></el-progress>
              </div>
            </div>
            <div class="status-card">
              <div class="status-icon network">连接</div>
              <div class="status-info">
                <h4>活跃连接数</h4>
                <p class="value">{{ systemMonitor.activeConnections }}</p>
                <p class="network-value">数据库活跃连接</p>
              </div>
            </div>
          </div>

          <!-- 服务状态 -->
          <div class="service-status">
            <h3>服务状态</h3>
            <div class="status-list">
              <div class="status-item" v-for="service in systemMonitor.services" :key="service.name">
                <span class="service-name">{{ getServiceDisplayName(service.name) }}</span>
                <el-tag :type="service.status === 'running' ? 'success' : 'danger'">
                  {{ service.status === 'running' ? '正常' : '异常' }}
                </el-tag>
              </div>
            </div>
          </div>

          <!-- 系统信息 -->
          <div class="system-info">
            <h3>系统信息</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="label">系统运行时间：</span>
                <span class="value">{{ systemMonitor.uptime }}</span>
              </div>
              <div class="info-item">
                <span class="label">最后备份时间：</span>
                <span class="value">{{ systemMonitor.lastBackupTime }}</span>
              </div>
              <div class="info-item">
                <span class="label">活跃会话数：</span>
                <span class="value">{{ systemMonitor.activeSessions }}</span>
              </div>
              <div class="info-item">
                <span class="label">总用户数：</span>
                <span class="value">{{ systemMonitor.totalUsers }}</span>
              </div>
              <div class="info-item">
                <span class="label">总文件数：</span>
                <span class="value">{{ systemMonitor.totalFiles }}</span>
              </div>
              <div class="info-item">
                <span class="label">总存储容量：</span>
                <span class="value">{{ (systemMonitor.totalStorage / 1024 / 1024 / 1024).toFixed(2) }} GB</span>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="monitor-actions">
            <el-button type="primary" @click="createBackup">创建备份</el-button>
            <el-button @click="viewBackupRecords">查看备份记录</el-button>
            <el-button @click="refreshMonitor">刷新数据</el-button>
          </div>
        </div>
      </el-tab-pane>

      <!-- 操作日志标签 -->
      <el-tab-pane label="操作日志" name="logs">
        <div class="tab-content">
          <!-- 日志搜索 -->
          <div class="search-bar">
            <el-input
              v-model="logSearchQuery"
              placeholder="搜索用户、操作类型..."
              class="search-input"
            ></el-input>
            <el-date-picker
              v-model="logDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              class="date-picker"
            ></el-date-picker>
          </div>

          <!-- 日志表格 -->
          <el-table
            :data="filteredLogs"
            stripe
            border
            style="width: 100%; margin-top: 20px"
          >
            <el-table-column prop="logId" label="ID" width="60"></el-table-column>
            <el-table-column prop="username" label="用户" width="120"></el-table-column>
            <el-table-column label="操作" width="120">
              <template slot-scope="scope">
                <el-tag size="small">{{ scope.row.operation }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="module" label="模块" width="120"></el-table-column>
            <el-table-column prop="details" label="详情" width="200"></el-table-column>
            <el-table-column label="状态" width="80">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
                  {{ scope.row.status === 'success' ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="ipAddress" label="IP地址" width="120"></el-table-column>
            <el-table-column prop="createTime" label="时间" width="150"></el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <!-- 系统配置标签 -->
      <el-tab-pane label="系统配置" name="config">
        <div class="tab-content">
          <el-form
            ref="configForm"
            :model="sysConfig"
            label-width="200px"
            class="config-form"
          >
            <div class="config-section">
              <h4 class="section-title">存储服务</h4>
              <el-form-item label="MinIO服务地址">
                <el-input v-model="sysConfig.minioUrl" placeholder="http://minio.example.com:9000"></el-input>
              </el-form-item>
            </div>

            <div class="config-section">
              <h4 class="section-title">RAG 服务</h4>
              <el-form-item label="RAGFlow服务地址">
                <el-input v-model="sysConfig.ragflowUrl" placeholder="http://ragflow.example.com:9380"></el-input>
              </el-form-item>
              <el-form-item label="RAGFlow API密钥">
                <el-input v-model="sysConfig.ragflowApiKey" type="password"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="small" :loading="ragflowTestLoading" @click="testRagflowConnection">测试连接</el-button>
                <span v-if="ragflowTestResult" :style="{ color: ragflowTestResult.success ? '#67C23A' : '#F56C6C', marginLeft: '10px' }">
                  {{ ragflowTestResult.message }}
                  <span v-if="ragflowTestResult.responseTime">({{ ragflowTestResult.responseTime }}ms)</span>
                </span>
              </el-form-item>
            </div>

            <div class="config-section">
              <h4 class="section-title">RAG 默认配置</h4>
              <el-form-item label="默认嵌入模型">
                <el-select
                  v-model="sysConfig.defaultEmbeddingModel"
                  placeholder="选择默认嵌入模型"
                  style="width: 100%"
                  :loading="modelsLoading"
                >
                  <el-option-group
                    v-for="group in embeddingModelGroups"
                    :key="group.label"
                    :label="group.label"
                  >
                    <el-option
                      v-for="model in group.options"
                      :key="model.value"
                      :label="model.label"
                      :value="model.value"
                    >
                      <span>{{ model.label }}</span>
                      <span style="float: right; color: #8492a6; font-size: 12px">{{ model.provider }}</span>
                    </el-option>
                  </el-option-group>
                </el-select>
                <div class="form-hint">创建知识库时使用的默认嵌入模型，如未配置将无法创建知识库</div>
              </el-form-item>

              <el-form-item label="默认 LLM 模型">
                <el-select
                  v-model="sysConfig.defaultLlmModel"
                  placeholder="选择默认 LLM 模型"
                  style="width: 100%"
                  :loading="modelsLoading"
                >
                  <el-option
                    v-for="model in llmModels"
                    :key="model.value"
                    :label="model.label"
                    :value="model.value"
                  />
                </el-select>
                <div class="form-hint">对话和图谱生成使用的默认 LLM 模型</div>
              </el-form-item>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="默认分块大小">
                    <el-input-number
                      v-model="sysConfig.defaultChunkSize"
                      :min="128"
                      :max="2048"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="Top K">
                    <el-input-number
                      v-model="sysConfig.topK"
                      :min="1"
                      :max="50"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="提示词模板">
                <el-input
                  v-model="sysConfig.promptTemplate"
                  type="textarea"
                  rows="3"
                ></el-input>
                <div class="form-hint">知识库创建时的默认提示词模板，必须包含 {knowledge} 变量引用检索到的知识，{question} 变量引用用户问题</div>
              </el-form-item>
            </div>

            <div class="config-section">
              <h4 class="section-title">系统设置</h4>
              <el-form-item label="最大上传文件大小(MB)">
                <el-input-number
                  v-model="sysConfig.maxUploadSizeMB"
                  :min="1"
                  :max="1000"
                ></el-input-number>
              </el-form-item>
              <el-form-item label="默认存储配额(GB)">
                <el-input-number
                  v-model="sysConfig.storageQuotaDefaultGB"
                  :min="1"
                  :max="1000"
                ></el-input-number>
              </el-form-item>
              <el-form-item label="Token有效期(小时)">
                <el-input-number
                  v-model="sysConfig.tokenExpirationHours"
                  :min="1"
                  :max="720"
                ></el-input-number>
              </el-form-item>
            </div>

            <el-form-item>
              <el-button type="primary" @click="saveConfig">保存配置</el-button>
              <el-button @click="resetConfig">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 水印管理标签 -->
      <el-tab-pane label="水印管理" name="watermark">
        <div class="tab-content">
          <WatermarkManager />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 编辑用户对话框 -->
    <el-dialog
      title="编辑用户"
      :visible.sync="editUserDialogVisible"
      width="500px"
    >
      <el-form
        v-if="editingUser"
        ref="editUserForm"
        :model="editingUser"
        label-width="80px"
      >
        <el-form-item label="用户名">
          <el-input v-model="editingUser.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="真实名称">
          <el-input v-model="editingUser.realName"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editingUser.email"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="editingUser.phone"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editingUser.role">
            <el-option label="医生" value="doctor"></el-option>
            <el-option label="患者" value="patient"></el-option>
            <el-option label="管理员" value="admin"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editingUser.status">
            <el-option label="活跃" value="active"></el-option>
            <el-option label="非活跃" value="inactive"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editUserDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUserEdit">保存</el-button>
      </span>
    </el-dialog>

    <!-- 修改配额对话框 -->
    <el-dialog
      title="修改存储配额"
      :visible.sync="quotaDialogVisible"
      width="450px"
    >
      <div v-if="editingUser" class="quota-dialog-content">
        <div class="quota-info">
          <div class="info-row">
            <span class="label">用户名：</span>
            <span class="value">{{ editingUser.username }}</span>
          </div>
          <div class="info-row">
            <span class="label">当前配额：</span>
            <span class="value">{{ (editingUser.storageQuota / 1024 / 1024 / 1024).toFixed(2) }} GB</span>
          </div>
          <div class="info-row">
            <span class="label">已用存储：</span>
            <span class="value">{{ (editingUser.usedStorage / 1024 / 1024 / 1024).toFixed(2) }} GB</span>
          </div>
        </div>
        <el-form label-width="100px">
          <el-form-item label="新配额(GB)">
            <el-input-number
              v-model="newQuota"
              :min="usedStorageGB"
              :max="1000"
              style="width: 100%"
            ></el-input-number>
          </el-form-item>
        </el-form>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="quotaDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveQuota">保存</el-button>
      </span>
    </el-dialog>

    <!-- 新增用户对话框 -->
    <el-dialog
      title="新增用户"
      :visible.sync="addUserDialogVisible"
      width="500px"
    >
      <el-form
        ref="addUserForm"
        :model="newUserForm"
        label-width="100px"
      >
        <el-form-item label="用户名">
          <el-input v-model="newUserForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="newUserForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="真实名称">
          <el-input v-model="newUserForm.realName" placeholder="请输入真实名称"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="newUserForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="newUserForm.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="newUserForm.role">
            <el-option label="医生" value="doctor"></el-option>
            <el-option label="患者" value="patient"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="存储配额(GB)">
          <el-input-number v-model="newUserForm.storageQuota" :min="1" :max="1000" style="width: 100%"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addUserDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createUser">创建</el-button>
      </span>
    </el-dialog>

    <!-- 批量分配配额对话框 -->
    <el-dialog
      title="批量分配存储配额"
      :visible.sync="batchQuotaDialogVisible"
      width="400px"
    >
      <div class="batch-quota-content">
        <p>将为以下 {{ selectedUsers.length }} 个用户分配存储配额：</p>
        <div class="selected-users">
          <el-tag v-for="user in selectedUsers" :key="user.id" closable>{{ user.username }}</el-tag>
        </div>
        <el-form label-width="100px">
          <el-form-item label="配额(GB)">
            <el-input-number v-model="batchQuotaValue" :min="1" :max="1000" style="width: 100%"></el-input-number>
          </el-form-item>
        </el-form>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="batchQuotaDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBatchQuota">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog
      title="备份记录"
      :visible.sync="backupDialogVisible"
      width="700px"
    >
      <el-table
        :data="backupList"
        stripe
        border
        style="width: 100%"
        v-loading="backupLoading"
      >
        <el-table-column prop="fileName" label="文件名" min-width="220"></el-table-column>
        <el-table-column label="文件大小" width="120">
          <template slot-scope="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="备份时间" width="180"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 'completed'" type="success" size="small">完成</el-tag>
            <el-tag v-else-if="scope.row.status === 'running'" type="warning" size="small">
              <i class="el-icon-loading"></i> 执行中
            </el-tag>
            <el-tag v-else type="danger" size="small">失败</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" :resizable="false">
          <template slot-scope="scope">
            <el-button
              size="small"
              type="primary"
              icon="el-icon-download"
              @click="downloadBackupFile(scope.row.fileName)"
              :disabled="scope.row.status !== 'completed'"
            >下载</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="backupList.length === 0 && !backupLoading" style="text-align: center; padding: 20px; color: #999;">
        暂无备份记录
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="backupDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="loadBackupList">刷新</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import adminApi from '@/request/admin'
import { fetchRagConfig } from '@/hooks/useRagConfig'
import WatermarkManager from '@/components/admin/WatermarkManager.vue'

export default {
  name: 'Admin',
  components: {
    WatermarkManager
  },
  data() {
    return {
      activeTab: 'users',
      users: [],
      logs: [],
      systemMonitor: {
        cpuUsage: 0,
        memoryUsage: 0,
        diskUsage: 0,
        activeConnections: 0,
        uptime: '-',
        lastBackupTime: '-',
        activeSessions: 0,
        totalUsers: 0,
        totalFiles: 0,
        totalStorage: 0,
        services: []
      },
      sysConfig: {
        defaultEmbeddingModel: '',
        defaultLlmModel: '',
        defaultChunkSize: 512,
        defaultChunkOverlap: 50
      },
      embeddingModels: [],
      llmModels: [],
      modelsLoading: false,
      ragflowTestLoading: false,
      ragflowTestResult: null,
      editingUser: null,
      newQuota: 10,
      userSearchQuery: '',
      userSearchField: 'realName',
      userRoleFilter: '',
      logSearchQuery: '',
      logDateRange: null,
      editUserDialogVisible: false,
      quotaDialogVisible: false,
      addUserDialogVisible: false,
      batchQuotaDialogVisible: false,
      selectedUsers: [],
      batchQuotaValue: 10,
      backupList: [],
      backupDialogVisible: false,
      backupLoading: false,
      backupPollingTimer: null,
      newUserForm: {
        username: '',
        password: '',
        realName: '',
        email: '',
        phone: '',
        role: 'doctor',
        storageQuota: 10
      }
    }
  },
  computed: {
    filteredUsers() {
      let filtered = this.users
      if (this.userSearchQuery) {
        filtered = filtered.filter(u =>
          (u[this.userSearchField] || '').includes(this.userSearchQuery)
        )
      }
      if (this.userRoleFilter) {
        filtered = filtered.filter(u => u.role === this.userRoleFilter)
      }
      return filtered
    },
    filteredLogs() {
      let filtered = this.logs
      if (this.logSearchQuery) {
        filtered = filtered.filter(l =>
          (l.username || '').includes(this.logSearchQuery) ||
          (l.operation || '').includes(this.logSearchQuery)
        )
      }
      return filtered
    },
    embeddingModelGroups() {
      const groups = {}
      this.embeddingModels.forEach(model => {
        const provider = model.provider || 'Other'
        if (!groups[provider]) {
          groups[provider] = {
            label: provider,
            options: []
          }
        }
        groups[provider].options.push(model)
      })
      return Object.values(groups)
    },
    usedStorageGB() {
      if (!this.editingUser || !this.editingUser.usedStorage) return 1
      return Math.ceil(this.editingUser.usedStorage / (1024 * 1024 * 1024))
    }
  },
  methods: {
    async loadData() {
      await this.loadUsers()
      await this.loadLogs()
      await this.loadMonitor()
      await this.loadConfig()
      await this.loadModels()
    },
    async loadModels() {
      this.modelsLoading = true
      try {
        const config = await fetchRagConfig()
        this.embeddingModels = config.embeddingModels || []
        this.llmModels = config.llmModels || []
      } catch (e) {
        console.error('加载模型列表失败', e)
        this.embeddingModels = []
        this.llmModels = []
      } finally {
        this.modelsLoading = false
      }
    },
    async loadUsers() {
      try {
        const res = await adminApi.getUserList({ currentPage: 1, pageCount: 100 })
        if (res.success || res.code === 0 || res.code === 200) {
          this.users = (res.data.list || []).map(u => ({
            id: u.userId,
            username: u.username,
            realName: u.realName || u.username,
            email: u.email || '',
            phone: u.telephone || '',
            role: u.role || 'patient',
            storageQuota: u.storageQuota || 0,
            usedStorage: u.useStorage || 0,
            status: u.available === 1 ? 'active' : 'inactive'
          }))
        }
      } catch (e) {
        console.error('加载用户列表失败', e)
      }
    },
    async loadLogs() {
      try {
        const res = await adminApi.getLogs({ currentPage: 1, pageCount: 100 })
        if (res.success || res.code === 0 || res.code === 200) {
          this.logs = (res.data.list || []).map(l => ({
            logId: l.logId,
            username: l.username || l.userId || '-',
            operation: l.operation || '-',
            module: l.module || '-',
            details: l.details || '',
            status: l.status === 'success' ? 'success' : 'failed',
            ipAddress: l.ipAddress || '-',
            createTime: l.createTime || '-'
          }))
        }
      } catch (e) {
        console.error('加载操作日志失败', e)
      }
    },
    async loadMonitor() {
      try {
        const res = await adminApi.getMonitor()
        if (res.success || res.code === 0 || res.code === 200) {
          const data = res.data || {}
          const uptimeSeconds = data.uptime || 0
          const days = Math.floor(uptimeSeconds / 86400)
          const hours = Math.floor((uptimeSeconds % 86400) / 3600)
          const minutes = Math.floor((uptimeSeconds % 3600) / 60)
          const uptimeStr = days > 0
            ? `${days}天${hours}小时${minutes}分钟`
            : hours > 0
              ? `${hours}小时${minutes}分钟`
              : `${minutes}分钟`

          this.systemMonitor = {
            cpuUsage: Math.round(data.cpu?.usage || 0),
            memoryUsage: Math.round(data.memory?.usage || 0),
            diskUsage: Math.round(data.disk?.usage || 0),
            activeConnections: data.activeConnections || 0,
            uptime: uptimeStr,
            lastBackupTime: data.lastBackupTime || '-',
            activeSessions: data.activeSessions || 0,
            totalUsers: data.userStatistics?.total || 0,
            totalFiles: data.storageStatistics?.fileCount || 0,
            totalStorage: data.disk?.total || 0,
            services: data.services || []
          }
        }
      } catch (e) {
        console.error('加载系统监控数据失败', e)
      }
    },
    async loadConfig() {
      try {
        const res = await adminApi.getConfig()
        if (res.success || res.code === 0 || res.code === 200) {
          const data = res.data || {}
          this.sysConfig = {
            minioUrl: data['minio.url'] || data.minioUrl || '',
            ragflowUrl: data['ragflow.url'] || data.ragflowUrl || '',
            ragflowApiKey: data['ragflow.apiKey'] || data.ragflowApiKey || '',
            topK: parseInt(data['ragflow.default_top_k'] || data.topK) || 5,
            promptTemplate: data['ragflow.default_prompt_template'] || data.promptTemplate || '你是基于Spring Boot+检索增强生成（RAG）技术的智能医疗网盘系统的AI助手。你的职责是基于检索到的医疗知识库内容，为医护人员和患者提供准确、专业的医疗信息咨询服务。\n\n请严格基于以下检索到的知识内容回答用户的问题。如果知识内容中没有相关信息，请如实告知用户，不要编造或推测医疗信息。\n\n检索到的知识内容：\n{knowledge}\n\n用户问题：{question}\n\n回答要求：\n1. 优先引用知识库中的原文内容\n2. 对于医学专业术语，请同时提供通俗解释\n3. 如果涉及用药、诊断等关键医疗信息，请提醒用户咨询专业医生\n4. 回答应当条理清晰，必要时使用编号列表',
            maxUploadSizeMB: parseInt(data['system.maxUploadSizeMB'] || data.maxUploadSizeMB) || 100,
            storageQuotaDefaultGB: parseInt(data['system.storageQuotaDefaultGB'] || data.storageQuotaDefaultGB) || 10,
            tokenExpirationHours: parseInt(data['system.tokenExpirationHours'] || data.tokenExpirationHours) || 24,
            defaultEmbeddingModel: data['ragflow.default_embedding_model'] || '',
            defaultLlmModel: data['ragflow.default_llm_model'] || '',
            defaultChunkSize: parseInt(data['ragflow.default_chunk_size']) || 512
          }
        }
      } catch (e) {
        console.error('加载系统配置失败', e)
      }
    },
    getSearchFieldLabel(field) {
      const fieldMap = {
        realName: '真实名称',
        username: '用户名',
        email: '邮箱',
        phone: '电话'
      }
      return fieldMap[field] || field
    },
    handleSelectionChange(selection) {
      this.selectedUsers = selection
    },
    handleTabClick() {
    },
    async testRagflowConnection() {
      this.ragflowTestLoading = true
      this.ragflowTestResult = null
      try {
        const res = await adminApi.testRagflowConnection()
        if (res.success || res.code === 0 || res.code === 200) {
          this.ragflowTestResult = res.data || { success: false, message: '未知响应' }
        } else {
          this.ragflowTestResult = { success: false, message: res.message || '测试失败' }
        }
      } catch (e) {
        this.ragflowTestResult = { success: false, message: '连接异常: ' + (e.message || '未知错误') }
      } finally {
        this.ragflowTestLoading = false
      }
    },
    getRoleLabel(role) {
      const roleMap = {
        doctor: '医生',
        patient: '患者',
        admin: '管理员'
      }
      return roleMap[role] || role
    },
    getServiceDisplayName(name) {
      const nameMap = {
        MySQL: '数据库',
        Redis: 'Redis缓存',
        MinIO: 'MinIO存储',
        RAGFlow: 'RAGFlow服务'
      }
      return nameMap[name] || name
    },
    showAddUserDialog() {
      this.newUserForm = {
        username: '',
        password: '',
        realName: '',
        email: '',
        phone: '',
        role: 'doctor',
        storageQuota: 10
      }
      this.addUserDialogVisible = true
    },
    async createUser() {
      try {
        const res = await adminApi.createUser({
          username: this.newUserForm.username,
          password: this.newUserForm.password,
          realName: this.newUserForm.realName,
          email: this.newUserForm.email,
          telephone: this.newUserForm.phone,
          role: this.newUserForm.role,
          storageQuota: this.newUserForm.storageQuota * 1024 * 1024 * 1024
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('用户创建成功')
          this.addUserDialogVisible = false
          this.loadUsers()
        } else {
          this.$message.error(res.message || '创建失败')
        }
      } catch (e) {
        this.$message.error('创建用户失败')
      }
    },
    editUser(user) {
      this.editingUser = JSON.parse(JSON.stringify(user))
      this.editUserDialogVisible = true
    },
    async saveUserEdit() {
      try {
        const res = await adminApi.updateUser(this.editingUser.id, {
          realName: this.editingUser.realName,
          email: this.editingUser.email,
          telephone: this.editingUser.phone
        })
        if (res.success || res.code === 0 || res.code === 200) {
          if (this.editingUser.role) {
            await adminApi.updateUserRole(this.editingUser.id, { role: this.editingUser.role })
          }
          this.$message.success('用户信息已更新')
          this.editUserDialogVisible = false
          this.loadUsers()
        } else {
          this.$message.error(res.message || '更新失败')
        }
      } catch (e) {
        this.$message.error('更新用户失败')
      }
    },
    modifyQuota(user) {
      this.editingUser = user
      this.newQuota = user.storageQuota / 1024 / 1024 / 1024
      this.quotaDialogVisible = true
    },
    async saveQuota() {
      const usedGB = this.editingUser.usedStorage / (1024 * 1024 * 1024)
      if (this.newQuota < usedGB) {
        this.$message.warning('新配额不能小于当前已用存储量 ' + usedGB.toFixed(2) + ' GB')
        return
      }
      try {
        const res = await adminApi.updateUserQuota(this.editingUser.id, {
          totalQuota: this.newQuota * 1024 * 1024 * 1024
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('存储配额已更新为 ' + this.newQuota + ' GB')
          this.quotaDialogVisible = false
          this.loadUsers()
        } else {
          this.$message.error(res.message || '更新失败')
        }
      } catch (e) {
        this.$message.error('更新配额失败')
      }
    },
    batchAssignQuota() {
      this.batchQuotaValue = 10
      this.batchQuotaDialogVisible = true
    },
    async saveBatchQuota() {
      try {
        for (const user of this.selectedUsers) {
          await adminApi.updateUserQuota(user.id, {
            totalQuota: this.batchQuotaValue * 1024 * 1024 * 1024
          })
        }
        this.$message.success(`已为 ${this.selectedUsers.length} 个用户分配配额 ${this.batchQuotaValue} GB`)
        this.batchQuotaDialogVisible = false
        this.selectedUsers = []
        this.loadUsers()
      } catch (e) {
        this.$message.error('批量分配配额失败')
      }
    },
    async deleteUser(user) {
      this.$confirm(`删除用户"${user.username}"后：\n\n• 保留用户已添加的所有文件和知识库\n• 释放的存储配额将回收\n• 无法恢复用户账户和相关记录\n\n是否继续删除?`, '删除用户警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: false
      }).then(async () => {
        try {
          const res = await adminApi.deleteUser(user.id)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('用户已删除')
            this.loadUsers()
          } else {
            this.$message.error(res.message || '删除失败')
          }
        } catch (e) {
          this.$message.error('删除用户失败')
        }
      }).catch(() => {})
    },
    getProgressColor(value) {
      if (value < 50) return '#67c23a'
      if (value < 80) return '#e6a23c'
      return '#f56c6c'
    },
    async createBackup() {
      this.$confirm('确定创建备份吗？备份将包含MySQL、MinIO、Elasticsearch和Redis的完整数据，执行过程可能需要几分钟。', '创建备份', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          const res = await adminApi.createBackup()
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('备份任务已启动，请稍候...')
            // Open backup dialog and start polling
            this.backupDialogVisible = true
            await this.loadBackupList()
            this.startBackupPolling(res.data.backupId)
          } else {
            this.$message.error(res.message || '备份失败')
          }
        } catch (e) {
          this.$message.error('创建备份失败')
        }
      }).catch(() => {})
    },
    startBackupPolling(backupId) {
      this.stopBackupPolling()
      this.backupPollingTimer = setInterval(async () => {
        try {
          const res = await adminApi.getBackupStatus(backupId)
          if (res.success || res.code === 0 || res.code === 200) {
            const status = res.data.status
            await this.loadBackupList()
            if (status === 'completed') {
              this.$message.success('备份完成！')
              this.stopBackupPolling()
            } else if (status === 'failed') {
              this.$message.error('备份失败: ' + (res.data.message || ''))
              this.stopBackupPolling()
            }
          }
        } catch (e) {
          console.error('查询备份状态失败', e)
        }
      }, 3000)
    },
    stopBackupPolling() {
      if (this.backupPollingTimer) {
        clearInterval(this.backupPollingTimer)
        this.backupPollingTimer = null
      }
    },
    async viewBackupRecords() {
      this.backupDialogVisible = true
      await this.loadBackupList()
    },
    async loadBackupList() {
      this.backupLoading = true
      try {
        const res = await adminApi.getBackupList()
        if (res.success || res.code === 0 || res.code === 200) {
          this.backupList = res.data || []
          // Auto-poll if there are running tasks
          const runningTask = this.backupList.find(b => b.status === 'running')
          if (runningTask && !this.backupPollingTimer) {
            this.startBackupPolling(runningTask.backupId)
          }
        } else {
          this.$message.error(res.message || '获取备份记录失败')
        }
      } catch (e) {
        console.error('获取备份记录失败', e)
        this.$message.error('获取备份记录失败')
      } finally {
        this.backupLoading = false
      }
    },
    downloadBackupFile(filename) {
      const url = adminApi.downloadBackup(filename)
      const link = document.createElement('a')
      link.href = url
      link.download = filename
      link.click()
    },
    formatFileSize(bytes) {
      if (!bytes || bytes === 0) return '0 B'
      const units = ['B', 'KB', 'MB', 'GB']
      let i = 0
      let size = bytes
      while (size >= 1024 && i < units.length - 1) {
        size /= 1024
        i++
      }
      return size.toFixed(2) + ' ' + units[i]
    },
    async refreshMonitor() {
      const loading = this.$loading({ text: '正在刷新数据...' })
      await this.loadMonitor()
      loading.close()
      this.$message.success('数据已刷新')
    },
    async saveConfig() {
      try {
        const res = await adminApi.updateConfig({
          'minio.url': this.sysConfig.minioUrl,
          'ragflow.url': this.sysConfig.ragflowUrl,
          'ragflow.apiKey': this.sysConfig.ragflowApiKey,
          'ragflow.default_top_k': String(this.sysConfig.topK),
          'ragflow.default_prompt_template': this.sysConfig.promptTemplate,
          'system.maxUploadSizeMB': String(this.sysConfig.maxUploadSizeMB),
          'system.storageQuotaDefaultGB': String(this.sysConfig.storageQuotaDefaultGB),
          'system.tokenExpirationHours': String(this.sysConfig.tokenExpirationHours),
          'ragflow.default_embedding_model': this.sysConfig.defaultEmbeddingModel || '',
          'ragflow.default_llm_model': this.sysConfig.defaultLlmModel || '',
          'ragflow.default_chunk_size': String(this.sysConfig.defaultChunkSize || 512)
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('系统配置已保存')
        } else {
          this.$message.error(res.message || '保存失败')
        }
      } catch (e) {
        this.$message.error('保存配置失败')
      }
    },
    resetConfig() {
      this.loadData()
      this.$message.info('配置已重置')
    }
  },
  mounted() {
    this.loadData()
  },
  beforeDestroy() {
    this.stopBackupPolling()
  }
}
</script>

<style scoped lang="stylus">
.admin-container
  padding 20px

  ::v-deep .el-tabs.el-tabs--top .el-tabs__content
    width 100%

.tab-content
  padding 20px 0

.toolbar
  display flex
  gap 15px
  align-items center
  margin-bottom 20px

  .selection-info
    color #666
    font-size 14px
    margin-left 20px

.search-bar
  display flex
  gap 15px
  margin-bottom 20px
  align-items center

  .search-field-select
    width 140px

  .search-input
    flex 1
    max-width 300px

  .role-filter
    width 150px

  .date-picker
    width 250px

.action-buttons
  display flex
  gap 8px
  flex-wrap nowrap
  white-space nowrap

  .el-button
    flex-shrink 0

// 配额对话框样式
.quota-dialog-content
  .quota-info
    margin-bottom 20px
    padding 15px
    background #f5f7fa
    border-radius 4px

    .info-row
      display flex
      justify-content space-between
      align-items center
      margin-bottom 10px
      font-size 14px

      &:last-child
        margin-bottom 0

      .label
        color #606266
        font-weight bold
        min-width 100px

      .value
        color #333
        flex 1
        text-align right

// 批量配额对话框样式
.batch-quota-content
  .selected-users
    margin 15px 0
    padding 15px
    background #f5f7fa
    border-radius 4px
    max-height 150px
    overflow-y auto

    .el-tag
      margin 5px 5px 5px 0

  p
    margin 0 0 10px 0
    color #606266

// 监控面板样式
.monitor-overview
  display grid
  grid-template-columns repeat(2, 1fr)
  gap 20px
  margin-bottom 30px

.status-card
  display flex
  gap 20px
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  .status-icon
    min-width 80px
    height 80px
    border-radius 8px
    display flex
    align-items center
    justify-content center
    color #fff
    font-weight bold
    font-size 14px

    &.cpu
      background linear-gradient(135deg, #667eea 0%, #764ba2 100%)

    &.memory
      background linear-gradient(135deg, #f093fb 0%, #f5576c 100%)

    &.disk
      background linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)

    &.network
      background linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)

  .status-info
    flex 1

    h4
      margin 0 0 10px 0
      color #333
      font-weight bold

    .value
      font-size 24px
      font-weight bold
      color #333
      margin 5px 0
      margin-bottom 10px

    .network-value
      font-size 18px
      font-weight bold
      color #666
      margin 0

    .el-progress
      margin-top 10px

.service-status
  margin-bottom 30px
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  h3
    margin 0 0 20px 0
    font-size 18px
    font-weight bold
    color #333

  .status-list
    display grid
    grid-template-columns repeat(auto-fit, minmax(200px, 1fr))
    gap 15px

    .status-item
      display flex
      justify-content space-between
      align-items center
      padding 10px
      background #f9f9f9
      border-radius 4px

      .service-name
        color #333
        font-weight bold

.system-info
  margin-bottom 30px
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  h3
    margin 0 0 20px 0
    font-size 18px
    font-weight bold
    color #333

  .info-grid
    display grid
    grid-template-columns repeat(auto-fit, minmax(200px, 1fr))
    gap 15px

    .info-item
      display flex
      justify-content space-between
      padding 10px
      background #f9f9f9
      border-radius 4px

      .label
        color #999
        margin-right 10px

      .value
        color #333
        font-weight bold

.monitor-actions
  display flex
  gap 10px
  margin-bottom 20px

// 配置表单样式
.config-form
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

.config-section
  margin-bottom 24px
  padding-bottom 16px
  border-bottom 1px solid #ebeef5

  &:last-of-type
    border-bottom none
    margin-bottom 16px

.section-title
  font-size 14px
  font-weight 600
  color #303133
  margin 0 0 16px 0
  padding-left 8px
  border-left 3px solid #409eff
</style>
