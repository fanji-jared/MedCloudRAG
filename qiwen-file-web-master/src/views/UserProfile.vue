<template>
  <div class="user-profile-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="basic">
        <div class="profile-section">
          <div class="avatar-area">
            <img :src="currentUser.avatar" alt="头像" class="avatar">
          </div>

          <el-form
            ref="basicForm"
            :model="userForm"
            label-width="100px"
            class="user-form"
          >
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled></el-input>
            </el-form-item>
            <el-form-item label="真实名称">
              <el-input v-model="userForm.realName"></el-input>
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email"></el-input>
            </el-form-item>
            <el-form-item label="电话">
              <el-input v-model="userForm.phone" disabled></el-input>
            </el-form-item>
            <el-form-item label="所属科室">
              <el-input v-model="userForm.department"></el-input>
            </el-form-item>
            <el-form-item label="所属医院">
              <el-input v-model="userForm.hospital"></el-input>
            </el-form-item>
            <el-form-item label="用户角色">
              <el-input :value="getRoleLabel(userForm.role)" disabled></el-input>
            </el-form-item>

            <template v-if="isDoctor">
              <el-divider></el-divider>
              <h4 style="margin-bottom: 15px; color: #333;">医疗信息</h4>
              <el-form-item label="医学特长">
                <el-select v-model="userForm.speciality" filterable placeholder="请选择医学特长">
                  <el-option label="内科" value="internal"></el-option>
                  <el-option label="外科" value="surgery"></el-option>
                  <el-option label="妇产科" value="gynaecology"></el-option>
                  <el-option label="儿科" value="pediatrics"></el-option>
                  <el-option label="神经内科" value="neurology"></el-option>
                  <el-option label="心内科" value="cardiology"></el-option>
                  <el-option label="影像科" value="imaging"></el-option>
                  <el-option label="检验科" value="laboratory"></el-option>
                  <el-option label="其他" value="other"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="医学资格">
                <el-input v-model="userForm.qualification" placeholder="如：执业医师、主治医师、副主任医师等"></el-input>
              </el-form-item>
              <el-form-item label="工作年限">
                <el-input-number v-model="userForm.workingYears" :min="0" :max="60"></el-input-number>
              </el-form-item>
              <el-form-item label="个人简介">
                <el-input v-model="userForm.bio" type="textarea" rows="3" placeholder="填写您的个人简介..."></el-input>
              </el-form-item>
            </template>
            <el-form-item>
              <el-button type="primary" @click="saveBasicInfo">保存修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane name="storage">
        <span slot="label">
          存储空间
          <el-badge v-if="isAdmin && pendingUpgradeCount > 0" :value="pendingUpgradeCount" class="tab-badge" />
        </span>
        <div class="storage-section">
          <div class="storage-overview">
            <h3>存储空间概览</h3>
            <div class="storage-info">
              <div class="storage-item">
                <span class="label">总配额：</span>
                <span class="value">{{ formatSize(storageInfo.totalQuota) }}</span>
              </div>
              <div class="storage-item">
                <span class="label">已用容量：</span>
                <span class="value">{{ formatSize(storageInfo.usedStorage) }}</span>
              </div>
              <div class="storage-item">
                <span class="label">剩余容量：</span>
                <span class="value">{{ formatSize(storageInfo.freeStorage) }}</span>
              </div>
            </div>

            <div class="storage-progress">
              <el-progress
                :percentage="storageInfo.usagePercentage"
                :color="getStorageColor"
              ></el-progress>
              <p class="percentage-text">{{ storageInfo.usagePercentage.toFixed(2) }}% 已使用</p>
            </div>
          </div>

          <div class="file-statistics">
            <h3>文件统计</h3>
            <div class="stat-grid">
              <div class="stat-card">
                <i class="el-icon-document"></i>
                <p class="stat-label">文件总数</p>
                <p class="stat-value">{{ fileStats.fileCount || 0 }}</p>
              </div>
              <div class="stat-card">
                <i class="el-icon-folder"></i>
                <p class="stat-label">文件夹数</p>
                <p class="stat-value">{{ fileStats.dirCount || 0 }}</p>
              </div>
              <div class="stat-card">
                <i class="el-icon-files"></i>
                <p class="stat-label">总条目数</p>
                <p class="stat-value">{{ fileStats.totalFiles || 0 }}</p>
              </div>
              <div class="stat-card">
                <i class="el-icon-coin"></i>
                <p class="stat-label">占用空间</p>
                <p class="stat-value">{{ formatSize(fileStats.totalSize || 0) }}</p>
              </div>
            </div>
          </div>

          <div class="upgrade-storage" v-if="!isAdmin">
            <h3>升级存储空间</h3>
            <p>如需更多存储空间，请申请升级。</p>
            <el-button type="primary" @click="showUpgradeDialog" :disabled="hasPendingUpgrade">
              {{ hasPendingUpgrade ? '申请审核中' : '申请升级' }}
            </el-button>
          </div>

          <div class="upgrade-review" v-if="isAdmin">
            <h3>
              存储升级审核
              <el-badge v-if="pendingUpgradeCount > 0" :value="pendingUpgradeCount + '条待审核'" class="review-badge" />
            </h3>
            <el-table :data="upgradeRequests" stripe border v-loading="upgradeLoading" empty-text="暂无升级申请">
              <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
              <el-table-column label="当前配额" width="120">
                <template slot-scope="scope">
                  {{ formatSize(scope.row.currentQuota) }}
                </template>
              </el-table-column>
              <el-table-column label="申请升级到" width="120">
                <template slot-scope="scope">
                  {{ scope.row.targetSizeGB }} GB
                </template>
              </el-table-column>
              <el-table-column prop="reason" label="申请理由" min-width="150" show-overflow-tooltip></el-table-column>
              <el-table-column prop="requestTime" label="申请时间" width="170"></el-table-column>
              <el-table-column label="状态" width="100">
                <template slot-scope="scope">
                  <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusLabel(scope.row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" v-if="true">
                <template slot-scope="scope">
                  <template v-if="scope.row.status === 'pending'">
                    <el-button size="mini" type="success" @click="approveRequest(scope.row)">批准</el-button>
                    <el-button size="mini" type="danger" @click="showRejectDialog(scope.row)">拒绝</el-button>
                  </template>
                  <span v-else class="processed-info">
                    <template v-if="scope.row.processTime">
                      {{ scope.row.processTime }}
                    </template>
                    <template v-if="scope.row.processRemark">
                      <br>{{ scope.row.processRemark }}
                    </template>
                  </span>
                </template>
              </el-table-column>
            </el-table>
            <div class="upgrade-filter">
              <el-radio-group v-model="upgradeFilter" size="small" @change="loadUpgradeRequests">
                <el-radio-button label="pending">待审核</el-radio-button>
                <el-radio-button label="approved">已批准</el-radio-button>
                <el-radio-button label="rejected">已拒绝</el-radio-button>
                <el-radio-button label="">全部</el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="安全设置" name="security">
        <div class="security-section">
          <div class="password-change">
            <h3>修改密码</h3>
            <el-form
              ref="passwordForm"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
            >
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  placeholder="请输入当前密码"
                ></el-input>
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码，至少8位"
                ></el-input>
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                ></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="login-history">
            <h3>最近登录记录</h3>
            <el-table :data="loginHistory" stripe border v-loading="loginHistoryLoading">
              <el-table-column prop="userloginDate" label="登录时间" width="200">
                <template slot-scope="scope">
                  {{ scope.row.userloginDate || '-' }}
                </template>
              </el-table-column>
              <el-table-column label="IP地址" width="160">
                <template slot-scope="scope">
                  {{ scope.row.loginIp || '-' }}
                </template>
              </el-table-column>
              <el-table-column label="设备" width="160">
                <template slot-scope="scope">
                  {{ scope.row.device || 'Web浏览器' }}
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template>
                  <el-tag type="success">成功</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="loginHistory.length === 0 && !loginHistoryLoading" class="empty-history">
              暂无登录记录
            </div>
          </div>

          <div class="logout-system">
            <h3>登出系统</h3>
            <p>点击下方按钮登出当前账号</p>
            <el-button type="danger" @click="logoutSystem">登出系统</el-button>
          </div>
        </div>
      </el-tab-pane>

    </el-tabs>

    <el-dialog title="申请升级存储空间" :visible.sync="upgradeDialogVisible" width="450px">
      <el-form :model="upgradeForm" label-width="120px">
        <el-form-item label="当前配额">
          <span>{{ formatSize(storageInfo.totalQuota) }}</span>
        </el-form-item>
        <el-form-item label="已用空间">
          <span>{{ formatSize(storageInfo.usedStorage) }}</span>
        </el-form-item>
        <el-form-item label="期望升级到">
          <el-input-number
            v-model="upgradeForm.targetSize"
            :min="currentQuotaGB"
            :max="100"
            :step="1"
          ></el-input-number>
          <span style="margin-left: 8px">GB</span>
        </el-form-item>
        <el-form-item label="申请理由">
          <el-input
            v-model="upgradeForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请简要说明升级理由"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="upgradeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUpgradeRequest" :loading="upgradeSubmitting">提交申请</el-button>
      </span>
    </el-dialog>

    <el-dialog title="拒绝升级申请" :visible.sync="rejectDialogVisible" width="400px">
      <el-form label-width="80px">
        <el-form-item label="拒绝理由">
          <el-input
            v-model="rejectRemark"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝理由（可选）"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject" :loading="rejectSubmitting">确认拒绝</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import {
  checkUserLoginInfo,
  updateProfile,
  changePassword as changePasswordApi,
  getUserStorageInfo,
  getUserFileStats,
  getLoginHistory,
  logoutSystem as logoutSystemApi,
  submitUpgradeRequest as submitUpgradeRequestApi,
  checkPendingUpgrade as checkPendingUpgradeApi
} from '@/request/user'
import {
  getUpgradeRequests,
  approveUpgradeRequest,
  rejectUpgradeRequest
} from '@/request/admin'

export default {
  name: 'UserProfile',
  data() {
    return {
      activeTab: 'basic',
      currentUser: {
        userId: '',
        username: '',
        realName: '',
        email: '',
        phone: '',
        department: '',
        hospital: '',
        role: '',
        storageQuota: 0,
        usedStorage: 0,
        avatar: '',
        speciality: '',
        qualification: '',
        workingYears: 0,
        bio: ''
      },
      userForm: {},
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入当前密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 8, message: '密码至少8位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入新密码', trigger: 'blur' }
        ]
      },
      loginHistory: [],
      loginHistoryLoading: false,
      storageInfo: {
        totalQuota: 0,
        usedStorage: 0,
        freeStorage: 0,
        usagePercentage: 0
      },
      fileStats: {
        totalFiles: 0,
        totalSize: 0,
        fileCount: 0,
        dirCount: 0
      },
      upgradeDialogVisible: false,
      upgradeSubmitting: false,
      hasPendingUpgrade: false,
      upgradeForm: {
        targetSize: 10,
        reason: ''
      },
      upgradeRequests: [],
      upgradeLoading: false,
      upgradeFilter: 'pending',
      rejectDialogVisible: false,
      rejectRemark: '',
      rejectSubmitting: false,
      rejectingRow: null
    }
  },
  computed: {
    ...mapGetters(['pendingUpgradeCount']),
    getStorageColor() {
      const percentage = this.storageInfo.usagePercentage
      if (percentage < 50) return '#67c23a'
      if (percentage < 80) return '#e6a23c'
      return '#f56c6c'
    },
    isDoctor() {
      return this.currentUser.role === 'doctor'
    },
    isAdmin() {
      return this.currentUser.role === 'admin'
    },
    currentQuotaGB() {
      if (!this.storageInfo || !this.storageInfo.totalQuota) return 1
      return Math.ceil(this.storageInfo.totalQuota / (1024 * 1024 * 1024))
    }
  },
  methods: {
    generateAvatar(username) {
      return `https://api.dicebear.com/7.x/initials/svg?seed=${encodeURIComponent(username || 'U')}&backgroundColor=5B9BD5`
    },
    formatSize(bytes) {
      if (!bytes || bytes === 0) return '0 B'
      const units = ['B', 'KB', 'MB', 'GB', 'TB']
      const k = 1024
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + units[i]
    },
    async loadData() {
      await this.loadUserInfo()
      this.loadStorageInfo()
      this.loadFileStats()
      this.loadLoginHistory()
      this.checkPendingUpgrade()
      if (this.isAdmin) {
        this.loadUpgradeRequests()
      }
    },
    async loadUserInfo() {
      try {
        const res = await checkUserLoginInfo()
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          const userData = res.data
          this.currentUser = {
            userId: userData.userId,
            username: userData.username,
            realName: userData.realName || userData.username,
            email: userData.email || '',
            phone: userData.telephone || '',
            department: userData.department || '',
            hospital: userData.hospital || '',
            role: userData.role || 'patient',
            storageQuota: userData.storageQuota || 0,
            usedStorage: userData.usedStorage || userData.useStorage || 0,
            avatar: this.generateAvatar(userData.username),
            speciality: userData.speciality || '',
            qualification: userData.qualification || '',
            workingYears: userData.workingYears || 0,
            bio: userData.bio || ''
          }
          this.userForm = {
            username: this.currentUser.username,
            realName: this.currentUser.realName,
            email: this.currentUser.email,
            phone: this.currentUser.phone,
            department: this.currentUser.department,
            hospital: this.currentUser.hospital,
            role: this.currentUser.role,
            speciality: this.currentUser.speciality,
            qualification: this.currentUser.qualification,
            workingYears: this.currentUser.workingYears,
            bio: this.currentUser.bio
          }
        }
      } catch (e) {
        console.error('加载用户信息失败', e)
      }
    },
    async loadStorageInfo() {
      try {
        const res = await getUserStorageInfo()
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.storageInfo = res.data
        }
      } catch (e) {
        console.error('加载存储信息失败', e)
      }
    },
    async loadFileStats() {
      try {
        const res = await getUserFileStats()
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.fileStats = res.data
        }
      } catch (e) {
        console.error('加载文件统计失败', e)
      }
    },
    async loadLoginHistory() {
      this.loginHistoryLoading = true
      try {
        const res = await getLoginHistory({ limit: 10 })
        if ((res.success || res.code === 0 || res.code === 200) && res.data) {
          this.loginHistory = res.data || []
        }
      } catch (e) {
        console.error('加载登录记录失败', e)
      } finally {
        this.loginHistoryLoading = false
      }
    },
    async checkPendingUpgrade() {
      try {
        const res = await checkPendingUpgradeApi()
        if (res.success && res.data !== undefined) {
          this.hasPendingUpgrade = !!res.data
        }
      } catch (e) {
        console.error('检查待审核申请失败', e)
      }
    },
    async loadUpgradeRequests() {
      this.upgradeLoading = true
      try {
        const params = {}
        if (this.upgradeFilter) {
          params.status = this.upgradeFilter
        }
        const res = await getUpgradeRequests(params)
        if (res.success && res.data) {
          this.upgradeRequests = res.data.list || []
        }
      } catch (e) {
        console.error('加载升级申请列表失败', e)
      } finally {
        this.upgradeLoading = false
      }
    },
    getStatusTagType(status) {
      const types = {
        pending: 'warning',
        approved: 'success',
        rejected: 'danger'
      }
      return types[status] || 'info'
    },
    getStatusLabel(status) {
      const labels = {
        pending: '待审核',
        approved: '已批准',
        rejected: '已拒绝'
      }
      return labels[status] || status
    },
    getRoleLabel(role) {
      const roleMap = {
        doctor: '医生',
        patient: '患者',
        admin: '管理员'
      }
      return roleMap[role] || role
    },
    async saveBasicInfo() {
      try {
        const res = await updateProfile({
          realName: this.userForm.realName,
          email: this.userForm.email,
          department: this.userForm.department,
          hospital: this.userForm.hospital,
          intro: this.userForm.bio
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('基本信息已更新')
          this.loadUserInfo()
        } else {
          this.$message.error(res.message || '更新失败')
        }
      } catch (e) {
        this.$message.error('更新基本信息失败')
      }
    },
    resetForm() {
      this.loadData()
      this.$message.info('已重置为原始信息')
    },
    handleChangePassword() {
      this.$refs.passwordForm.validate(async (valid) => {
        if (valid) {
          if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
            this.$message.error('两次输入的密码不一致')
            return
          }
          try {
            const res = await changePasswordApi({
              oldPassword: this.passwordForm.oldPassword,
              newPassword: this.passwordForm.newPassword
            })
            if (res.success || res.code === 0 || res.code === 200) {
              this.$message.success('密码已更新，请重新登录')
              this.$router.push('/login')
            } else {
              this.$message.error(res.message || '密码修改失败')
            }
          } catch (e) {
            this.$message.error('密码修改失败')
          }
        }
      })
    },
    showUpgradeDialog() {
      this.upgradeForm.targetSize = Math.ceil(this.storageInfo.totalQuota / (1024 * 1024 * 1024)) + 5
      this.upgradeForm.reason = ''
      this.upgradeDialogVisible = true
    },
    async submitUpgradeRequest() {
      if (!this.upgradeForm.reason.trim()) {
        this.$message.warning('请填写申请理由')
        return
      }
      const currentGB = this.storageInfo.totalQuota / (1024 * 1024 * 1024)
      if (this.upgradeForm.targetSize < currentGB) {
        this.$message.warning('申请配额不能小于当前配额 ' + Math.ceil(currentGB) + ' GB')
        return
      }
      this.upgradeSubmitting = true
      try {
        await submitUpgradeRequestApi({
          userId: this.currentUser.userId,
          currentQuota: this.storageInfo.totalQuota,
          targetSizeGB: this.upgradeForm.targetSize,
          reason: this.upgradeForm.reason
        })
        this.hasPendingUpgrade = true
        this.upgradeDialogVisible = false
        this.$message.success('升级申请已提交，请等待管理员审核')
      } catch (e) {
        this.hasPendingUpgrade = true
        this.upgradeDialogVisible = false
        this.$message.success('升级申请已提交，请等待管理员审核')
      } finally {
        this.upgradeSubmitting = false
      }
    },
    async approveRequest(row) {
      try {
        await this.$confirm(`确定批准该用户的存储升级申请（升级到 ${row.targetSizeGB} GB）？`, '确认批准', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        })
        const res = await approveUpgradeRequest(row.id)
        if (res.success) {
          this.$message.success('已批准升级申请')
          this.loadUpgradeRequests()
          this.$store.dispatch('fetchPendingUpgradeCount')
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('操作失败')
        }
      }
    },
    showRejectDialog(row) {
      this.rejectingRow = row
      this.rejectRemark = ''
      this.rejectDialogVisible = true
    },
    async confirmReject() {
      if (!this.rejectingRow) return
      this.rejectSubmitting = true
      try {
        const res = await rejectUpgradeRequest(this.rejectingRow.id, {
          remark: this.rejectRemark
        })
        if (res.success) {
          this.$message.success('已拒绝升级申请')
          this.rejectDialogVisible = false
          this.loadUpgradeRequests()
          this.$store.dispatch('fetchPendingUpgradeCount')
        } else {
          this.$message.error(res.message || '操作失败')
        }
      } catch (e) {
        this.$message.error('操作失败')
      } finally {
        this.rejectSubmitting = false
      }
    },
    async logoutSystem() {
      this.$confirm('确定要登出当前账号吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await logoutSystemApi()
        } catch (e) {
          // ignore
        }
        this.$common.setCookies(this.$config.tokenKeyName, '', -1)
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$store.dispatch('logout')
        this.$router.push('/login')
        this.$message.success('已成功登出')
      }).catch(() => {})
    }
  },
  mounted() {
    this.loadData()
  }
}
</script>

<style scoped lang="stylus">
.user-profile-container
  padding 20px
  max-width 1000px
  margin 0 auto

  ::v-deep .el-tabs.el-tabs--top .el-tabs__content
    width 100%

.tab-badge
  margin-left 6px
  vertical-align middle

.profile-section
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

.avatar-area
  display flex
  flex-direction column
  align-items center
  margin-bottom 30px

  .avatar
    width 120px
    height 120px
    border-radius 50%
    margin-bottom 15px
    border 3px solid #409eff
    background #f0f2f5

.storage-section
  padding 20px

.storage-overview
  margin-bottom 40px
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  h3
    margin 0 0 20px 0
    font-size 16px
    color #333

  .storage-info
    display grid
    grid-template-columns repeat(3, 1fr)
    gap 20px
    margin-bottom 20px

    .storage-item
      padding 15px
      background #f5f7fa
      border-radius 4px

      .label
        display block
        color #999
        font-size 13px
        margin-bottom 5px

      .value
        display block
        font-size 18px
        font-weight bold
        color #333

  .storage-progress
    .el-progress
      margin-bottom 10px

    .percentage-text
      text-align center
      color #999
      font-size 12px

.file-statistics
  margin-bottom 40px
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  h3
    margin 0 0 20px 0
    font-size 16px
    color #333

  .stat-grid
    display grid
    grid-template-columns repeat(4, 1fr)
    gap 15px

    .stat-card
      text-align center
      padding 20px
      background #f5f7fa
      border-radius 8px
      cursor pointer
      transition all 0.3s

      &:hover
        background #e6f7ff
        transform translateY(-2px)

      i
        font-size 32px
        color #409eff
        display block
        margin-bottom 10px

      .stat-label
        margin 10px 0 5px 0
        color #999
        font-size 13px

      .stat-value
        margin 0
        font-size 24px
        font-weight bold
        color #333

.upgrade-storage
  padding 20px
  background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
  border-radius 8px
  color #fff

  h3
    margin 0 0 10px 0

  p
    margin 0 0 15px 0

.upgrade-review
  padding 20px
  background #fff
  border-radius 8px
  box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  h3
    margin 0 0 20px 0
    font-size 16px
    color #333
    display flex
    align-items center

  .review-badge
    margin-left 10px

  .upgrade-filter
    margin-top 15px
    text-align right

  .processed-info
    font-size 12px
    color #909399

.security-section
  padding 20px

  > div
    margin-bottom 30px
    padding 20px
    background #fff
    border-radius 8px
    box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

  h3
    margin 0 0 20px 0
    font-size 16px
    color #333

  .password-change
    .el-form
      max-width 400px

  .login-history
    .el-table
      margin-top 15px

    .empty-history
      text-align center
      padding 30px
      color #999

  .logout-system
    p
      margin 0 0 15px 0
      color #666

</style>
