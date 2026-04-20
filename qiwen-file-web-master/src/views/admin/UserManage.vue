<template>
  <div class="user-manage-container">
    <el-card class="user-manage-card">
      <div slot="header" class="card-header">
        <span class="header-title">用户管理</span>
        <el-button type="primary" icon="el-icon-plus" @click="handleAddUser">添加用户</el-button>
      </div>
      
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchForm.username"
          placeholder="搜索用户名"
          clearable
          style="width: 200px"
          @keyup.enter.native="handleSearch"
        >
          <i slot="prefix" class="el-input__icon el-icon-search"></i>
        </el-input>
        <el-select
          v-model="searchForm.role"
          placeholder="选择角色"
          clearable
          style="width: 150px; margin-left: 10px"
        >
          <el-option label="管理员" value="admin"></el-option>
          <el-option label="医生" value="doctor"></el-option>
          <el-option label="患者" value="patient"></el-option>
        </el-select>
        <el-select
          v-model="searchForm.status"
          placeholder="选择状态"
          clearable
          style="width: 120px; margin-left: 10px"
        >
          <el-option label="正常" value="active"></el-option>
          <el-option label="禁用" value="inactive"></el-option>
        </el-select>
        <el-button type="primary" @click="handleSearch" style="margin-left: 10px">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
      
      <!-- 用户列表表格 -->
      <el-table
        :data="userList"
        v-loading="loading"
        style="width: 100%"
        border
      >
        <el-table-column prop="userId" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="150"></el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="120"></el-table-column>
        <el-table-column prop="role" label="角色" width="100">
          <template slot-scope="scope">
            <el-tag :type="getRoleTagType(scope.row.role)">
              {{ getRoleName(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" width="180"></el-table-column>
        <el-table-column prop="telephone" label="手机号" width="130"></el-table-column>
        <el-table-column label="存储空间" width="150">
          <template slot-scope="scope">
            <div class="storage-info">
              <el-progress
                :percentage="getStoragePercentage(scope.row)"
                :color="getStorageColor(scope.row)"
                :stroke-width="10"
              ></el-progress>
              <div class="storage-text">{{ formatFileSize(scope.row.useStorage) }} / {{ formatFileSize(scope.row.storageQuota) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="available" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.available === 1 ? 'success' : 'danger'">
              {{ scope.row.available === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registerTime" label="注册时间" width="180"></el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template slot-scope="scope">
            <el-button
              type="text"
              size="small"
              @click="handleEditUser(scope.row)"
            >编辑</el-button>
            <el-button
              type="text"
              size="small"
              @click="handleToggleStatus(scope.row)"
            >{{ scope.row.available === 1 ? '禁用' : '启用' }}</el-button>
            <el-button
              type="text"
              size="small"
              style="color: #F56C6C"
              @click="handleDeleteUser(scope.row)"
            >删除</el-button>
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
    
    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      :title="dialog.type === 'add' ? '添加用户' : '编辑用户'"
      :visible.sync="dialog.visible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="userForm"
        :model="userForm"
        :rules="userFormRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialog.type === 'add'">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          ></el-input>
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="admin"></el-option>
            <el-option label="医生" value="doctor"></el-option>
            <el-option label="患者" value="patient"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="telephone">
          <el-input v-model="userForm.telephone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="存储配额" prop="storageQuota">
          <el-input-number
            v-model="userForm.storageQuota"
            :min="1073741824"
            :max="1099511627776"
            :step="1073741824"
            placeholder="字节"
            style="width: 100%"
          ></el-input-number>
          <div class="form-tip">单位：字节（1GB = 1073741824 字节）</div>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialog.visible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmitUser" :loading="submitLoading">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import adminApi from '@/request/admin'
import common from '@/libs/globalFunction/common.js'

export default {
  name: 'UserManage',
  data() {
    return {
      loading: false,
      submitLoading: false,
      userList: [],
      searchForm: {
        username: '',
        role: '',
        status: ''
      },
      pagination: {
        page: 1,
        pageSize: 20,
        total: 0
      },
      dialog: {
        visible: false,
        type: 'add',
        userId: null
      },
      userForm: {
        username: '',
        password: '',
        realName: '',
        role: 'patient',
        email: '',
        telephone: '',
        storageQuota: 5368709120
      },
      userFormRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ],
        email: [
          { type: 'email', message: '请输入有效的邮箱', trigger: 'blur' }
        ],
        telephone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.loadUserList()
  },
  methods: {
    async loadUserList() {
      this.loading = true
      try {
        const params = {
          currentPage: this.pagination.page,
          pageCount: this.pagination.pageSize
        }
        if (this.searchForm.role) {
          params.role = this.searchForm.role
        }
        if (this.searchForm.status) {
          params.status = this.searchForm.status
        }
        if (this.searchForm.username) {
          params.keyword = this.searchForm.username
        }
        const res = await adminApi.getUserList(params)
        if (res.success || res.code === 0 || res.code === 200) {
          this.userList = res.data.list
          this.pagination.total = res.data.total
        }
      } catch (e) {
        this.$message.error('加载用户列表失败')
      } finally {
        this.loading = false
      }
    },
    
    handleSearch() {
      this.pagination.page = 1
      this.loadUserList()
    },
    
    handleReset() {
      this.searchForm = {
        username: '',
        role: '',
        status: ''
      }
      this.pagination.page = 1
      this.loadUserList()
    },
    
    handleAddUser() {
      this.dialog.type = 'add'
      this.dialog.userId = null
      this.userForm = {
        username: '',
        password: '',
        realName: '',
        role: 'patient',
        email: '',
        telephone: '',
        storageQuota: 5368709120
      }
      this.dialog.visible = true
      this.$nextTick(() => {
        this.$refs.userForm?.clearValidate()
      })
    },
    
    handleEditUser(row) {
      this.dialog.type = 'edit'
      this.dialog.userId = row.userId
      this.userForm = {
        username: row.username,
        realName: row.realName,
        role: row.role,
        email: row.email || '',
        telephone: row.telephone || '',
        storageQuota: row.storageQuota || 5368709120
      }
      this.dialog.visible = true
      this.$nextTick(() => {
        this.$refs.userForm?.clearValidate()
      })
    },
    
    async handleSubmitUser() {
      if (!this.$refs.userForm) return
      
      await this.$refs.userForm.validate(async (valid) => {
        if (!valid) return
        
        this.submitLoading = true
        try {
          if (this.dialog.type === 'add') {
            const res = await adminApi.createUser({
              username: this.userForm.username,
              password: this.userForm.password,
              realName: this.userForm.realName,
              role: this.userForm.role,
              email: this.userForm.email,
              telephone: this.userForm.telephone
            })
            if (res.success || res.code === 0 || res.code === 200) {
              this.$message.success('添加用户成功')
              this.dialog.visible = false
              this.loadUserList()
            } else {
              this.$message.error(res.message || '添加失败')
            }
          } else {
            const updatePromises = []
            updatePromises.push(adminApi.updateUser(this.dialog.userId, {
              realName: this.userForm.realName,
              email: this.userForm.email,
              telephone: this.userForm.telephone
            }))
            updatePromises.push(adminApi.updateUserRole(this.dialog.userId, {
              role: this.userForm.role
            }))
            updatePromises.push(adminApi.updateUserQuota(this.dialog.userId, {
              totalQuota: this.userForm.storageQuota
            }))
            const results = await Promise.all(updatePromises)
            const failed = results.find(r => !r.success && r.code !== 0 && r.code !== 200)
            if (failed) {
              this.$message.error(failed.message || '更新失败')
            } else {
              this.$message.success('更新用户成功')
              this.dialog.visible = false
              this.loadUserList()
            }
          }
        } catch (e) {
          this.$message.error('操作失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    
    async handleToggleStatus(row) {
      const newAvailable = row.available === 1 ? 0 : 1
      const action = newAvailable === 1 ? '启用' : '禁用'
      
      try {
        const res = await adminApi.updateUser(row.userId, { available: newAvailable })
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success(`${action}成功`)
          this.loadUserList()
        } else {
          this.$message.error(res.message || `${action}失败`)
        }
      } catch (e) {
        this.$message.error(`${action}失败`)
      }
    },
    
    async handleDeleteUser(row) {
      try {
        const confirm = await this.$confirm('确定要删除该用户吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        if (confirm) {
          const res = await adminApi.deleteUser(row.userId)
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('删除成功')
            this.loadUserList()
          } else {
            this.$message.error(res.message || '删除失败')
          }
        }
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    
    handleSizeChange(size) {
      this.pagination.pageSize = size
      this.pagination.page = 1
      this.loadUserList()
    },
    
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadUserList()
    },
    
    getRoleTagType(role) {
      const types = {
        admin: 'danger',
        doctor: 'warning',
        patient: 'info'
      }
      return types[role] || 'info'
    },
    
    getRoleName(role) {
      const names = {
        admin: '管理员',
        doctor: '医生',
        patient: '患者'
      }
      return names[role] || '未知'
    },
    
    getStoragePercentage(row) {
      const used = row.useStorage || 0
      const total = row.storageQuota || 1
      return Math.min(Math.round((used / total) * 100), 100)
    },
    
    getStorageColor(row) {
      const percentage = this.getStoragePercentage(row)
      if (percentage > 90) return '#F56C6C'
      if (percentage > 70) return '#E6A23C'
      return '#409EFF'
    },
    
    formatFileSize(bytes) {
      return common.calculateFileSize(bytes)
    }
  }
}
</script>

<style lang="stylus" scoped>
.user-manage-container
  .user-manage-card
    .card-header
      display flex
      justify-content space-between
      align-items center
      .header-title
        font-size 18px
        font-weight bold
    
    .search-bar
      margin-bottom 20px
    
    .storage-info
      .storage-text
        font-size 12px
        color #909399
        margin-top 5px
        text-align center
    
    .form-tip
      font-size 12px
      color #909399
      margin-top 5px
</style>
