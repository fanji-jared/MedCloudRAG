<template>
  <div class="user-profile-container">
    <el-tabs v-model="activeTab">
      <!-- 基本信息标签 -->
      <el-tab-pane label="基本信息" name="basic">
        <div class="profile-section">
          <div class="avatar-area">
            <img :src="currentUser.avatar" alt="头像" class="avatar">
            <el-button size="small" @click="changeAvatar">更换头像</el-button>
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
              <el-input v-model="userForm.phone"></el-input>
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

            <!-- 医生特定字段 -->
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

      <!-- 储存空间标签 -->
      <el-tab-pane label="存储空间" name="storage">
        <div class="storage-section">
          <div class="storage-overview">
            <h3>存储空间概览</h3>
            <div class="storage-info">
              <div class="storage-item">
                <span class="label">总配额：</span>
                <span class="value">{{ (currentUser.storageQuota / 1024 / 1024 / 1024).toFixed(2) }} GB</span>
              </div>
              <div class="storage-item">
                <span class="label">已用容量：</span>
                <span class="value">{{ (currentUser.usedStorage / 1024 / 1024 / 1024).toFixed(2) }} GB</span>
              </div>
              <div class="storage-item">
                <span class="label">剩余容量：</span>
                <span class="value">{{ ((currentUser.storageQuota - currentUser.usedStorage) / 1024 / 1024 / 1024).toFixed(2) }} GB</span>
              </div>
            </div>

            <!-- 进度条 -->
            <div class="storage-progress">
              <el-progress
                :percentage="getStoragePercentage"
                :color="getStorageColor"
              ></el-progress>
              <p class="percentage-text">{{ getStoragePercentage.toFixed(2) }}% 已使用</p>
            </div>
          </div>

          <!-- 文件统计 -->
          <div class="file-statistics">
            <h3>文件统计</h3>
            <div class="stat-grid">
              <div class="stat-card">
                <i class="el-icon-document"></i>
                <p class="stat-label">文件总数</p>
                <p class="stat-value">48</p>
              </div>
              <div class="stat-card">
                <i class="el-icon-folder"></i>
                <p class="stat-label">文件夹数</p>
                <p class="stat-value">12</p>
              </div>
              <div class="stat-card">
                <i class="el-icon-share"></i>
                <p class="stat-label">分享文件</p>
                <p class="stat-value">5</p>
              </div>
              <div class="stat-card">
                <i class="el-icon-delete"></i>
                <p class="stat-label">回收站文件</p>
                <p class="stat-value">3</p>
              </div>
            </div>
          </div>

          <!-- 升级存储空间 -->
          <div class="upgrade-storage">
            <h3>升级存储空间</h3>
            <p>如需更多存储空间，请联系系统管理员。</p>
            <el-button type="primary">申请升级</el-button>
          </div>
        </div>
      </el-tab-pane>

      <!-- 我的知识库标签 -->
      <el-tab-pane label="我的知识库" name="myKB" v-if="isDoctor">
        <div class="knowledge-base-section">
          <div class="kb-header">
            <h3>我创建的知识库</h3>
            <el-button type="primary" size="small" @click="goCreateKB">创建知识库</el-button>
          </div>
          
          <div v-if="myKnowledgeBases.length > 0" class="kb-list">
            <div v-for="kb in myKnowledgeBases" :key="kb.id" class="kb-item">
              <div class="kb-header-info">
                <h4>{{ kb.name }}</h4>
                <el-tag :type="kb.status === 'ready' ? 'success' : 'warning'">
                  {{ kb.status === 'ready' ? '就绪' : '处理中' }}
                </el-tag>
              </div>
              <p class="kb-description">{{ kb.description }}</p>
              <div class="kb-stats">
                <span><i class="el-icon-document"></i> {{ kb.fileCount }} 个文件</span>
                <span><i class="el-icon-date"></i> {{ kb.createdTime }}</span>
              </div>
              <div class="kb-actions">
                <el-button size="small" type="primary" @click="openKB(kb)">打开</el-button>
                <el-button size="small" @click="editKB(kb)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteKB(kb)">删除</el-button>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <p>暂无知识库，点击上方按钮创建新的知识库</p>
          </div>
        </div>
      </el-tab-pane>

      <!-- 快捷访问标签 -->
      <el-tab-pane label="快捷访问" name="shortcuts">
        <div class="shortcuts-section">
          <div class="shortcut-group">
            <h3>最近访问的文件</h3>
            <div v-if="recentFiles.length > 0" class="file-list">
              <div v-for="file in recentFiles" :key="file.id" class="file-item">
                <i :class="getFileIcon(file.type)"></i>
                <div class="file-info">
                  <p class="file-name">{{ file.name }}</p>
                  <p class="file-meta">{{ file.lastAccessed }} · {{ formatFileSize(file.size) }}</p>
                </div>
                <div class="file-actions">
                  <el-button size="small" type="primary" icon="el-icon-download" @click="downloadFile(file)">下载</el-button>
                  <el-button size="small" icon="el-icon-share" @click="shareFile(file)">分享</el-button>
                </div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>暂无最近访问的文件</p>
            </div>
          </div>

          <div class="shortcut-group">
            <h3>收藏的文件</h3>
            <div v-if="favorites.length > 0" class="file-list">
              <div v-for="file in favorites" :key="file.id" class="file-item">
                <i :class="getFileIcon(file.type)"></i>
                <div class="file-info">
                  <p class="file-name">{{ file.name }}</p>
                  <p class="file-meta">{{ formatFileSize(file.size) }} · {{ file.location }}</p>
                </div>
                <div class="file-actions">
                  <el-button size="small" type="primary" icon="el-icon-download" @click="downloadFile(file)">下载</el-button>
                  <el-button size="small" type="danger" icon="el-icon-delete" @click="removeFavorite(file)">移除</el-button>
                </div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>暂无收藏的文件</p>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- 通知设置标签 -->
      <el-tab-pane label="通知设置" name="notifications">
        <div class="notifications-section">
          <h3>邮件通知</h3>
          <el-form :model="notificationSettings" label-width="200px">
            <el-form-item label="文件分享通知">
              <el-switch v-model="notificationSettings.fileShare" active-text="启用" inactive-text="禁用"></el-switch>
              <span class="setting-tip">当有人分享文件给您时</span>
            </el-form-item>
            <el-form-item label="知识库更新通知">
              <el-switch v-model="notificationSettings.kbUpdate" active-text="启用" inactive-text="禁用"></el-switch>
              <span class="setting-tip">当您的知识库有新文件或更新时</span>
            </el-form-item>
            <el-form-item label="存储空间不足通知">
              <el-switch v-model="notificationSettings.storageWarning" active-text="启用" inactive-text="禁用"></el-switch>
              <span class="setting-tip">当存储空间使用超过 80% 时</span>
            </el-form-item>
            <el-form-item label="系统通知">
              <el-switch v-model="notificationSettings.systemNotice" active-text="启用" inactive-text="禁用"></el-switch>
              <span class="setting-tip">接收系统维护、功能更新等重要通知</span>
            </el-form-item>
            <el-form-item label="问答回复通知">
              <el-switch v-model="notificationSettings.qaReply" active-text="启用" inactive-text="禁用"></el-switch>
              <span class="setting-tip">当有人回复您的问题时</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveNotifications">保存设置</el-button>
              <el-button @click="resetNotifications">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 安全设置标签 -->
      <el-tab-pane label="安全设置" name="security">
        <div class="security-section">
          <!-- 密码修改 -->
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
                <el-button type="primary" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 登录记录 -->
          <div class="login-history">
            <h3>最近登录记录</h3>
            <el-table :data="loginHistory" stripe border>
              <el-table-column prop="time" label="登录时间" width="180"></el-table-column>
              <el-table-column prop="ipAddress" label="IP地址" width="150"></el-table-column>
              <el-table-column prop="device" label="设备" width="150"></el-table-column>
              <el-table-column prop="location" label="位置" width="150"></el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.status === 'success' ? 'success' : 'danger'">
                    {{ scope.row.status === 'success' ? '成功' : '失败' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 登出其他会话 -->
          <div class="logout-sessions">
            <h3>登出其他会话</h3>
            <p>点击下方按钮可登出在其他设备上的所有会话</p>
            <el-button type="danger" @click="logoutOtherSessions">登出其他会话</el-button>
          </div>
        </div>
      </el-tab-pane>

      <!-- 实验室标签 -->
      <el-tab-pane label="实验室" name="lab">
        <div class="lab-section">
          <p style="color: #666; margin-bottom: 20px;">以下是一些实验性功能展示</p>

          <!-- 数据导出 -->
          <div class="feature-card">
            <h4>数据导出</h4>
            <p>导出您的所有数据为CSV或JSON格式</p>
            <div>
              <el-button @click="exportDataCSV">导出为CSV</el-button>
              <el-button @click="exportDataJSON">导出为JSON</el-button>
            </div>
          </div>

          <!-- 主题设置 -->
          <div class="feature-card">
            <h4>主题设置</h4>
            <p>选择您喜欢的界面主题</p>
            <div>
              <el-radio-group v-model="theme">
                <el-radio label="light">浅色</el-radio>
                <el-radio label="dark">深色</el-radio>
                <el-radio label="auto">自动</el-radio>
              </el-radio-group>
            </div>
          </div>

          <!-- 隐私设置 -->
          <div class="feature-card">
            <h4>隐私设置</h4>
            <el-checkbox v-model="privacy.shareProfile">允许其他用户查看我的资料</el-checkbox>
            <el-checkbox v-model="privacy.shareActivity">允许显示我的近期活动</el-checkbox>
            <el-checkbox v-model="privacy.disableWatermark">禁用文件水印</el-checkbox>
            <el-button type="primary" style="margin-top: 15px" @click="savePrivacy">保存隐私设置</el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { checkUserLoginInfo, updateProfile, changePassword as changePasswordApi } from '@/request/user'
import knowledgeApi from '@/request/knowledge'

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
        avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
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
      theme: 'light',
      privacy: {
        shareProfile: true,
        shareActivity: false,
        disableWatermark: false
      },
      myKnowledgeBases: [],
      recentFiles: [],
      favorites: [],
      notificationSettings: {
        fileShare: true,
        kbUpdate: true,
        storageWarning: true,
        systemNotice: true,
        qaReply: true
      }
    }
  },
  computed: {
    getStoragePercentage() {
      if (!this.currentUser.storageQuota || this.currentUser.storageQuota === 0) return 0
      return (this.currentUser.usedStorage / this.currentUser.storageQuota) * 100
    },
    getStorageColor() {
      const percentage = this.getStoragePercentage
      if (percentage < 50) return '#67c23a'
      if (percentage < 80) return '#e6a23c'
      return '#f56c6c'
    },
    isDoctor() {
      return this.currentUser.role === 'doctor'
    }
  },
  methods: {
    async loadData() {
      await this.loadUserInfo()
      await this.loadMyKnowledgeBases()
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
            usedStorage: userData.useStorage || 0,
            avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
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
    async loadMyKnowledgeBases() {
      try {
        const res = await knowledgeApi.getKbList({ currentPage: 1, pageCount: 100 })
        if (res.success || res.code === 0 || res.code === 200) {
          this.myKnowledgeBases = (res.data.list || []).map(kb => ({
            id: kb.kbId,
            name: kb.name,
            description: kb.description || '',
            fileCount: kb.fileCount || 0,
            status: kb.status || 'ready',
            createdTime: kb.createTime ? kb.createTime.split(' ')[0] : '-'
          }))
        }
      } catch (e) {
        console.error('加载知识库列表失败', e)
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
    changeAvatar() {
      this.$message.info('选择头像功能')
    },
    async saveBasicInfo() {
      try {
        const res = await updateProfile({
          realName: this.userInfo.realName,
          email: this.userInfo.email,
          telephone: this.userInfo.phone,
          department: this.userInfo.department,
          hospital: this.userInfo.hospital,
          intro: this.userInfo.bio
        })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('基本信息已更新')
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
    changePassword() {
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
    logoutOtherSessions() {
      this.$confirm('确定登出其他会话吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('已登出其他会话')
      }).catch(() => {})
    },
    exportDataCSV() {
      this.$message.success('数据已导出为CSV格式')
    },
    exportDataJSON() {
      this.$message.success('数据已导出为JSON格式')
    },
    // 知识库相关方法
    goCreateKB() {
      this.$router.push({ name: 'KnowledgeBase' })
    },
    openKB(kb) {
      this.$router.push({ name: 'KnowledgeBase', query: { kbId: kb.id } })
    },
    editKB(kb) {
      this.$message.info(`编辑知识库"${kb.name}"功能`)
    },
    async deleteKB(kb) {
      this.$confirm(`是否确定删除知识库"${kb.name}"?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await knowledgeApi.deleteKb(kb.id)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('知识库已删除')
            this.loadMyKnowledgeBases()
          } else {
            this.$message.error(res.message || '删除失败')
          }
        } catch (e) {
          this.$message.error('删除知识库失败')
        }
      }).catch(() => {})
    },
    // 文件快捷访问方法
    downloadFile(file) {
      this.$message.success(`正在下载 ${file.name}...`)
    },
    shareFile(file) {
      this.$message.info(`正在分享文件"${file.name}"...`)
    },
    removeFavorite(file) {
      const index = this.favorites.indexOf(file)
      if (index > -1) {
        this.favorites.splice(index, 1)
      }
      this.$message.success('已移除收藏')
    },
    getFileIcon(type) {
      const iconMap = {
        pdf: 'el-icon-document-filled',
        doc: 'el-icon-document',
        docx: 'el-icon-document',
        xlsx: 'el-icon-document-fill',
        xls: 'el-icon-document-fill',
        ppt: 'el-icon-document',
        pptx: 'el-icon-document',
        jpg: 'el-icon-picture',
        png: 'el-icon-picture',
        txt: 'el-icon-document',
        zip: 'el-icon-document',
        rar: 'el-icon-document'
      }
      return iconMap[type] || 'el-icon-document'
    },
    formatFileSize(bytes) {
      if (bytes === 0) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + ' ' + sizes[i]
    },
    // 通知设置方法
    saveNotifications() {
      this.$message.success('通知设置已保存')
    },
    resetNotifications() {
      this.notificationSettings = {
        fileShare: true,
        kbUpdate: true,
        storageWarning: true,
        systemNotice: true,
        qaReply: true
      }
      this.$message.info('已重置为默认设置')
    },
    savePrivacy() {
      this.$message.success('隐私设置已保存')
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

// 储存空间区域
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

// 安全设置区域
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

  .logout-sessions
    p
      margin 0 0 15px 0
      color #666

// Lab section
.lab-section
  padding 20px

  .feature-card
    margin-bottom 20px
    padding 20px
    background #fff
    border-radius 8px
    box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

    h4
      margin 0 0 10px 0
      font-size 16px
      color #333

    p
      margin 0 0 15px 0
      color #666
      font-size 14px

    .el-checkbox
      margin-right 20px

// 知识库区域样式
.knowledge-base-section
  padding 20px

  .kb-header
    display flex
    justify-content space-between
    align-items center
    margin-bottom 30px

    h3
      margin 0
      font-size 16px
      color #333

  .kb-list
    display grid
    grid-template-columns repeat(auto-fill, minmax(280px, 1fr))
    gap 20px

    .kb-item
      padding 20px
      background #fff
      border-radius 8px
      border 1px solid #ddd
      transition all 0.3s ease

      &:hover
        box-shadow 0 4px 12px rgba(0, 0, 0, 0.1)

      .kb-header-info
        display flex
        justify-content space-between
        align-items flex-start
        margin-bottom 15px

        h4
          margin 0
          font-size 14px
          color #333
          flex 1

        .el-tag
          margin-left 10px

      .kb-description
        color #666
        margin 10px 0
        font-size 13px
        line-height 1.5
        min-height 32px

      .kb-stats
        display flex
        gap 15px
        margin 15px 0
        font-size 12px
        color #999

        span
          display flex
          align-items center
          gap 5px

        i
          font-size 12px

      .kb-actions
        display flex
        gap 10px
        margin-top 15px
        padding-top 15px
        border-top 1px solid #eee

        .el-button
          flex 1

  .empty-state
    text-align center
    padding 60px 20px
    color #ccc

    p
      font-size 16px

// 快捷访问区域样式
.shortcuts-section
  padding 20px

  .shortcut-group
    margin-bottom 40px
    padding 20px
    background #fff
    border-radius 8px
    box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

    h3
      margin 0 0 20px 0
      font-size 16px
      color #333

    .file-list
      max-height 600px
      overflow-y auto

      .file-item
        display flex
        align-items center
        padding 12px
        background #f9f9f9
        border-radius 4px
        margin-bottom 12px
        gap 12px
        transition all 0.3s

        &:hover
          background #f0f5ff

        i
          font-size 24px
          color #409eff
          flex-shrink 0

        .file-info
          flex 1
          min-width 0

          .file-name
            margin 0 0 5px 0
            font-size 14px
            color #333
            font-weight 500
            text-overflow ellipsis
            white-space nowrap
            overflow hidden

          .file-meta
            margin 0
            font-size 12px
            color #999

        .file-actions
          display flex
          gap 8px
          flex-shrink 0

    .empty-state
      text-align center
      padding 40px 20px
      color #ccc

      p
        font-size 14px

// 通知设置区域样式
.notifications-section
  padding 20px

  > h3
    font-size 16px
    color #333
    margin-bottom 20px

  .el-form
    max-width 600px
    background #fff
    padding 20px
    border-radius 8px
    box-shadow 0 2px 4px rgba(0, 0, 0, 0.1)

    .setting-tip
      color #999
      font-size 12px
      margin-left 10px
</style>
