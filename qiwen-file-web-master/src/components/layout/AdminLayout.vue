<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="220px" class="admin-aside">
        <div class="logo-container">
          <img src="@/assets/images/common/logo_header.png" alt="Logo" class="logo" />
          <span class="logo-text">系统管理</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="admin-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >
          <el-menu-item index="/admin">
            <i class="el-icon-s-home"></i>
            <span slot="title">控制台</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <i class="el-icon-user"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/knowledge">
            <i class="el-icon-reading"></i>
            <span slot="title">知识库管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/monitor">
            <i class="el-icon-data-line"></i>
            <span slot="title">系统监控</span>
          </el-menu-item>
          <el-menu-item index="/admin/logs">
            <i class="el-icon-document"></i>
            <span slot="title">操作日志</span>
          </el-menu-item>
        </el-menu>
        <div class="storage-info">
          <div class="storage-label">系统存储</div>
          <el-progress 
            :percentage="storagePercentage" 
            :color="storageColor"
            :stroke-width="8"
          ></el-progress>
          <div class="storage-text">{{ usedStorageText }} / {{ totalStorageText }}</div>
        </div>
      </el-aside>
      <el-container>
        <el-header class="admin-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-badge :value="pendingUpgradeCount" :hidden="pendingUpgradeCount === 0" class="avatar-badge">
                  <el-avatar :size="32" icon="el-icon-user-solid"></el-avatar>
                </el-badge>
                <span class="username">{{ userName }}</span>
                <el-tag size="mini" type="danger">{{ roleName }}</el-tag>
                <i class="el-icon-arrow-down el-icon--right"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile">
                  个人中心
                  <el-badge :value="pendingUpgradeCount" :hidden="pendingUpgradeCount === 0" class="menu-badge" />
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="admin-main">
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import common from '@/libs/globalFunction/common.js'

export default {
  name: 'AdminLayout',
  computed: {
    ...mapGetters(['userInfo', 'roleName', 'pendingUpgradeCount']),
    activeMenu() {
      return this.$route.path
    },
    userName() {
      return this.userInfo?.realName || this.userInfo?.username || '管理员'
    },
    storagePercentage() {
      // 这里可以计算所有用户的总存储使用量
      const used = this.userInfo?.usedStorage || 0
      const total = this.userInfo?.storageQuota || 1
      return Math.min(Math.round((used / total) * 100), 100)
    },
    storageColor() {
      if (this.storagePercentage > 90) return '#F56C6C'
      if (this.storagePercentage > 70) return '#E6A23C'
      return '#409EFF'
    },
    usedStorageText() {
      return common.calculateFileSize(this.userInfo?.usedStorage || 0)
    },
    totalStorageText() {
      return common.calculateFileSize(this.userInfo?.storageQuota || 0)
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'profile') {
        this.$router.push('/profile')
      } else if (command === 'logout') {
        this.$store.dispatch('logout')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
.admin-layout
  height 100vh
  .el-container
    height 100%
  .admin-aside
    background-color #304156
    display flex
    flex-direction column
    .logo-container
      height 60px
      display flex
      align-items center
      justify-content center
      background-color #263445
      .logo
        width 32px
        height 32px
      .logo-text
        color #fff
        font-size 16px
        font-weight bold
        margin-left 10px
    .admin-menu
      flex 1
      border-right none
    .storage-info
      padding 15px
      color #bfcbd9
      .storage-label
        font-size 12px
        margin-bottom 8px
      .storage-text
        font-size 12px
        margin-top 5px
        text-align center
  .admin-header
    background #fff
    box-shadow 0 1px 4px rgba(0, 21, 41, 0.08)
    display flex
    align-items center
    justify-content space-between
    padding 0 20px
    .header-left
      display flex
      align-items center
    .header-right
      .user-dropdown
        display flex
        align-items center
        cursor pointer
        .avatar-badge
          line-height normal
        .username
          margin 0 8px
          font-size 14px
        .el-tag
          margin-right 5px
      .menu-badge
        margin-left 8px
        vertical-align middle
  .admin-main
    background #f0f2f5
    padding 20px
    overflow auto
</style>
