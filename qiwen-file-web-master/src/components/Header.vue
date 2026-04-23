<template>
  <div class="header-wrapper">
    <img class="logo" :src="logoUrl" @click="$router.push({ name: 'Home' })" />
    <img class="logo-xs" :src="logoUrlXs"
      @click="$router.push({ name: 'Home' })" />
    <el-menu :default-active="activeIndex" class="top-menu-list"
      mode="horizontal" @select="menuItemClick">
      <el-menu-item index="File" v-if="isLogin">网盘</el-menu-item>
      <el-menu-item index="KnowledgeBase" v-if="isLogin">知识库</el-menu-item>
      <el-menu-item index="Chat" v-if="isLogin">智能问答</el-menu-item>
      <el-menu-item index="Admin" v-if="isLogin && isAdmin">系统管理</el-menu-item>
      <template v-if="isLogin">
        <el-dropdown class="user-dropdown" @command="handleUserCommand" v-if="screenWidth > 768">
          <span class="user-info">
            <el-badge :value="pendingUpgradeCount" :hidden="pendingUpgradeCount === 0" class="avatar-badge">
              <el-avatar :size="28" icon="el-icon-user-solid"></el-avatar>
            </el-badge>
            <span class="username">{{ username }}</span>
            <el-tag size="mini" :type="roleTagType">{{ roleName }}</el-tag>
            <i class="el-icon-arrow-down el-icon--right"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="profile">
              <i class="el-icon-user"></i> 个人中心
              <el-badge :value="pendingUpgradeCount" :hidden="pendingUpgradeCount === 0" class="tab-badge" />
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <i class="el-icon-switch-button"></i> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <el-submenu class="user-exit-submenu" index="User" v-else>
          <template slot="title">
            <i class="el-icon-user-solid"></i>
            <span>{{ username }}</span>
          </template>
          <el-menu-item index="profile">个人中心</el-menu-item>
          <el-menu-item @click="exitButton()">退出</el-menu-item>
        </el-submenu>
      </template>

      <el-menu-item class="login" index="Login"
        v-show="!isLogin">登录</el-menu-item>

      <el-menu-item class="register" v-show="!isLogin"
        index="Register">注册</el-menu-item>
    </el-menu>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Header',
  data() {
    return {
      logoUrl: require('_a/images/common/logo_header.png'),
      logoUrlXs: require('_a/images/common/logo_header_xs.png')
    }
  },
  computed: {
    ...mapGetters(['isLogin', 'username', 'roleName', 'pendingUpgradeCount']),
    activeIndex() {
      const routeName = this.$route.name
      return routeName || 'File'
    },
    screenWidth() {
      return this.$store.state.common.screenWidth
    },
    isAdmin() {
      const user = this.$store.state.user
      return user && user.role === 'admin'
    },
    roleTagType() {
      const role = this.$store.state.user.role
      const types = {
        admin: 'danger',
        doctor: 'warning',
        patient: 'info'
      }
      return types[role] || 'info'
    }
  },
  methods: {
    handleUserCommand(command) {
      if (command === 'profile') {
        this.$router.push({ name: 'UserProfile' })
      } else if (command === 'logout') {
        this.exitButton()
      }
    },
    exitButton() {
      this.$message.success('退出登录成功！')
      this.$common.removeCookies(this.$config.tokenKeyName)
      this.$store.dispatch('logout')
      this.$router.push({ name: 'File' })
    },
    menuItemClick(key) {
      if (key === 'Login') {
        this.$router.push({ name: key })
      } else if (key === 'Register') {
        this.$router.push({ name: key })
      } else if (key === 'File') {
        this.$router.push({ name: key, query: { fileType: 0, filePath: '/' } })
      } else if (key === 'Admin') {
        this.$router.push('/admin')
      } else if (key === 'profile') {
        this.$router.push({ name: 'UserProfile' })
      } else {
        this.$router.push({ name: key })
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
@import '~_a/styles/varibles.styl';

.header-wrapper {
  width: 100%;
  padding: 0 20px;
  box-shadow: $tabBoxShadow;
  display: flex;

  .logo {
    margin: 14px 24px 0 24px;
    display: inline-block;
    height: 40px;
    cursor: pointer;
  }

  .logo-xs {
    display: none;
  }

  >>> .el-menu--horizontal {
    .el-menu-item:not(.is-disabled):hover {
      border-bottom-color: $Primary !important;
      background: $tabBackColor;
    }

    .external-link {
      padding: 0;
      a {
        display: inline-block;
        padding: 0 20px;
      }
      .beta-link {
        .beta-text {
          margin-right: 8px;
        }
      }
    }
  }

  .top-menu-list {
    flex: 1;

    .login, .register, .user-dropdown, .user-exit-submenu {
      float: right;
    }

    .user-dropdown {
      margin-top: 14px;
      margin-left: 20px;
      
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;
        padding: 5px 10px;
        border-radius: 4px;
        transition: background-color 0.3s;
        
        &:hover {
          background-color: rgba(0, 0, 0, 0.025);
        }
        
        .avatar-badge {
          line-height: normal;
        }
        
        .username {
          margin: 0 8px;
          font-size: 14px;
          color: #303133;
        }
        
        .el-tag {
          margin-right: 5px;
        }
      }
    }

    .tab-badge {
      margin-left: 8px;
      vertical-align: middle;
    }
  }
}
</style>
