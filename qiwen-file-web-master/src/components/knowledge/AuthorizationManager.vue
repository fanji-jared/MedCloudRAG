<template>
  <el-dialog
    title="授权管理"
    :visible.sync="visible"
    width="700px"
    custom-class="authorization-dialog"
    @close="handleClose"
  >
    <div class="authorization-content">
      <div class="kb-info" v-if="knowledgeBase">
        <div class="kb-name">{{ knowledgeBase.name }}</div>
        <div class="kb-desc">{{ knowledgeBase.description }}</div>
      </div>

      <div class="authorize-section">
        <div class="section-title">
          <i class="el-icon-plus"></i>
          添加授权
        </div>
        <el-form ref="authorizeForm" :model="authorizeForm" :rules="rules" label-width="80px" size="small">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="用户" prop="userId">
                <el-select
                  v-model="authorizeForm.userId"
                  filterable
                  remote
                  reserve-keyword
                  placeholder="搜索用户"
                  :remote-method="searchUsers"
                  :loading="searching"
                  style="width: 100%"
                >
                  <el-option
                    v-for="user in userOptions"
                    :key="user.userId"
                    :label="user.username"
                    :value="user.userId"
                  >
                    <span>{{ user.username }}</span>
                    <span style="float: right; color: #8492a6; font-size: 12px">{{ user.role }}</span>
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="权限级别" prop="permission">
                <el-select v-model="authorizeForm.permission" style="width: 100%">
                  <el-option label="仅提问 - 只能进行问答" value="query_only"></el-option>
                  <el-option label="标准访问 - 可提问+查看原文" value="read"></el-option>
                  <el-option label="完整访问 - 可提问+查看+编辑配置" value="full"></el-option>
                  <el-option label="协作管理 - 可提问+查看+编辑+管理文件" value="collaborate"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="过期时间">
                <el-radio-group v-model="expireType" style="margin-bottom: 10px">
                  <el-radio label="permanent">永久有效</el-radio>
                  <el-radio label="custom">指定时间</el-radio>
                </el-radio-group>
                <el-date-picker
                  v-if="expireType === 'custom'"
                  v-model="authorizeForm.expireTime"
                  type="datetime"
                  placeholder="选择过期时间"
                  style="width: 100%"
                  :picker-options="expireTimeOptions"
                ></el-date-picker>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="授权说明">
                <el-input v-model="authorizeForm.remark" placeholder="可选备注"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item>
            <el-button type="primary" @click="handleAuthorize" :loading="authorizing">确认授权</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="authorized-list-section">
        <div class="section-title">
          <i class="el-icon-user"></i>
          已授权用户 ({{ authorizedList.length }})
        </div>
        <el-table :data="authorizedList" size="small" v-loading="loading" max-height="300">
          <el-table-column prop="userName" label="用户" width="120">
            <template slot-scope="scope">
              <span>{{ scope.row.userName || scope.row.userId }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="permissionName" label="权限级别" width="100"></el-table-column>
          <el-table-column label="过期时间" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.isPermanent" class="permanent-tag">永久有效</span>
              <span v-else :class="{ 'expired-tag': scope.row.isExpired }">
                {{ formatTime(scope.row.expireTime) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" show-overflow-tooltip></el-table-column>
          <el-table-column prop="createTime" label="授权时间" width="100">
            <template slot-scope="scope">
              {{ formatDate(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template slot-scope="scope">
              <el-button type="text" size="mini" @click="handleEdit(scope.row)">修改</el-button>
              <el-button type="text" size="mini" class="danger-btn" @click="handleRevoke(scope.row)">撤销</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog
      title="修改授权"
      :visible.sync="editDialogVisible"
      width="500px"
      append-to-body
    >
      <el-form ref="editForm" :model="editForm" label-width="80px" size="small">
        <el-form-item label="权限级别">
          <el-select v-model="editForm.permission" style="width: 100%">
            <el-option label="仅提问 - 只能进行问答" value="query_only"></el-option>
            <el-option label="标准访问 - 可提问+查看原文" value="read"></el-option>
            <el-option label="完整访问 - 可提问+查看+编辑配置" value="full"></el-option>
            <el-option label="协作管理 - 可提问+查看+编辑+管理文件" value="collaborate"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="过期时间">
          <el-radio-group v-model="editExpireType" style="margin-bottom: 10px">
            <el-radio label="permanent">永久有效</el-radio>
            <el-radio label="custom">指定时间</el-radio>
          </el-radio-group>
          <el-date-picker
            v-if="editExpireType === 'custom'"
            v-model="editForm.expireTime"
            type="datetime"
            placeholder="选择过期时间"
            style="width: 100%"
            :picker-options="expireTimeOptions"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="授权说明">
          <el-input v-model="editForm.remark"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit" :loading="editing">确认</el-button>
      </span>
    </el-dialog>
  </el-dialog>
</template>

<script>
import knowledgeApi from '@/request/knowledge'
import { getUserList } from '@/request/user'

export default {
  name: 'AuthorizationManager',
  props: {
    knowledgeBase: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      visible: false,
      loading: false,
      authorizing: false,
      editing: false,
      searching: false,
      authorizedList: [],
      userOptions: [],
      expireType: 'permanent',
      editExpireType: 'permanent',
      authorizeForm: {
        userId: '',
        permission: 'read',
        expireTime: null,
        remark: ''
      },
      editForm: {
        userId: '',
        permission: 'read',
        expireTime: null,
        remark: ''
      },
      editDialogVisible: false,
      rules: {
        userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
        permission: [{ required: true, message: '请选择权限级别', trigger: 'change' }]
      },
      expireTimeOptions: {
        disabledDate(time) {
          return time.getTime() < Date.now() - 8.64e7
        }
      }
    }
  },
  methods: {
    show() {
      this.visible = true
      this.resetForm()
      this.loadAuthorizations()
      this.$nextTick(() => {
        if (this.$refs.authorizeForm) {
          this.$refs.authorizeForm.clearValidate()
        }
      })
    },
    handleClose() {
      this.visible = false
      this.resetForm()
    },
    resetForm() {
      this.authorizeForm = {
        userId: '',
        permission: 'read',
        expireTime: null,
        remark: ''
      }
      this.expireType = 'permanent'
      this.userOptions = []
    },
    async loadAuthorizations() {
      if (!this.knowledgeBase) return
      this.loading = true
      try {
        const res = await knowledgeApi.getAuthorizations(this.knowledgeBase.kbId || this.knowledgeBase.id)
        if (res.success || res.code === 0 || res.code === 200) {
          this.authorizedList = res.data || []
        }
      } catch (e) {
        console.error('加载授权列表失败:', e)
      } finally {
        this.loading = false
      }
    },
    async searchUsers(query) {
      if (!query) {
        this.userOptions = []
        return
      }
      this.searching = true
      try {
        const res = await getUserList({ keyword: query, currentPage: 1, pageCount: 20 })
        if (res.success || res.code === 0 || res.code === 200) {
          this.userOptions = (res.data?.list || res.data || []).map(u => ({
            userId: String(u.userId || u.id),
            username: u.realName || u.username || u.telephone,
            role: u.role
          }))
        }
      } catch (e) {
        console.error('搜索用户失败:', e)
      } finally {
        this.searching = false
      }
    },
    async handleAuthorize() {
      this.$refs.authorizeForm.validate(async (valid) => {
        if (valid) {
          this.authorizing = true
          try {
            const data = {
              userId: this.authorizeForm.userId,
              permission: this.authorizeForm.permission,
              expireTime: this.expireType === 'custom' ? this.authorizeForm.expireTime : null,
              remark: this.authorizeForm.remark
            }
            const res = await knowledgeApi.authorizeUser(this.knowledgeBase.kbId || this.knowledgeBase.id, data)
            if (res.success || res.code === 0 || res.code === 200) {
              this.$message.success('授权成功')
              this.resetForm()
              this.loadAuthorizations()
            } else {
              this.$message.error(res.message || '授权失败')
            }
          } catch (e) {
            this.$message.error('授权失败')
          } finally {
            this.authorizing = false
          }
        }
      })
    },
    handleEdit(row) {
      this.editForm = {
        userId: row.userId,
        permission: row.permission,
        expireTime: row.expireTime ? new Date(row.expireTime) : null,
        remark: row.remark || ''
      }
      this.editExpireType = row.isPermanent ? 'permanent' : 'custom'
      this.editDialogVisible = true
    },
    async confirmEdit() {
      this.editing = true
      try {
        const data = {
          userId: this.editForm.userId,
          permission: this.editForm.permission,
          expireTime: this.editExpireType === 'custom' ? this.editForm.expireTime : null,
          remark: this.editForm.remark
        }
        const res = await knowledgeApi.updateAuthorization(
          this.knowledgeBase.kbId || this.knowledgeBase.id,
          this.editForm.userId,
          data
        )
        if (res.success || res.code === 0 || res.code === 200) {
          this.$message.success('修改成功')
          this.editDialogVisible = false
          this.loadAuthorizations()
        } else {
          this.$message.error(res.message || '修改失败')
        }
      } catch (e) {
        this.$message.error('修改失败')
      } finally {
        this.editing = false
      }
    },
    handleRevoke(row) {
      this.$confirm(`确定撤销用户 "${row.userName || row.userId}" 的授权吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await knowledgeApi.revokeAuthorization(
            this.knowledgeBase.kbId || this.knowledgeBase.id,
            row.userId
          )
          if (res.success || res.code === 0 || res.code === 200) {
            this.$message.success('撤销成功')
            this.loadAuthorizations()
          }
        } catch (e) {
          this.$message.error('撤销失败')
        }
      }).catch(() => {})
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return dateStr.split(' ')[0]
    }
  }
}
</script>

<style scoped lang="stylus">
.authorization-content
  .kb-info
    background linear-gradient(135deg, #667eea 0%, #764ba2 100%)
    border-radius 12px
    padding 16px
    margin-bottom 20px
    color #fff
    
    .kb-name
      font-size 18px
      font-weight 600
      margin-bottom 8px
    
    .kb-desc
      font-size 13px
      opacity 0.9
  
  .section-title
    font-size 14px
    font-weight 500
    color #303133
    margin-bottom 12px
    display flex
    align-items center
    
    i
      margin-right 6px
      color #409eff
  
  .authorize-section
    background #f5f7fa
    border-radius 8px
    padding 16px
    margin-bottom 20px
  
  .authorized-list-section
    .permanent-tag
      color #67c23a
      font-weight 500
    
    .expired-tag
      color #f56c6c
    
    .danger-btn
      color #f56c6c
      
      &:hover
        color #f78989
</style>
