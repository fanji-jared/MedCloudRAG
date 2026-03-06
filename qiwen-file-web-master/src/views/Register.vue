<template>
  <div class="register-wrapper" id="registerBackground">
    <!-- 医疗主题背景装饰 -->
    <div class="medical-bg">
      <div class="bg-circle bg-circle-1"></div>
      <div class="bg-circle bg-circle-2"></div>
      <div class="bg-circle bg-circle-3"></div>
      <div class="medical-icon medical-icon-1">+</div>
      <div class="medical-icon medical-icon-2">+</div>
    </div>
    
    <div class="form-wrapper">
      <!-- 返回登录 -->
      <div class="back-login">
        <el-button type="text" icon="el-icon-arrow-left" @click="goToLogin">返回登录</el-button>
      </div>
      
      <!-- Logo 和标题 -->
      <div class="logo-section">
        <div class="logo-icon">
          <i class="el-icon-user-solid"></i>
        </div>
        <h1 class="register-title">用户注册</h1>
        <p class="register-subtitle">加入智能医疗网盘，享受安全便捷的医疗文档管理</p>
      </div>
      
      <!-- 注册表单 -->
      <el-form
        class="register-form"
        ref="registerForm"
        :model="registerForm"
        :rules="registerFormRules"
        label-width="0px"
        hide-required-asterisk
      >
        <el-form-item prop="username">
          <el-input
            prefix-icon="el-icon-user"
            v-model="registerForm.username"
            placeholder="请输入用户名（3-50个字符）"
            clearable
            @blur="checkUsernameUnique"
          ></el-input>
          <!-- 用户名可用性提示 -->
          <div class="validation-info" v-if="usernameCheckResult.show">
            <i :class="usernameCheckResult.type === 'success' ? 'el-icon-circle-check' : 'el-icon-circle-close'"
               :style="{color: usernameCheckResult.type === 'success' ? '#67C23A' : '#F56C6C'}"></i>
            <span :style="{color: usernameCheckResult.type === 'success' ? '#67C23A' : '#F56C6C'}">
              {{ usernameCheckResult.message }}
            </span>
          </div>
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            prefix-icon="el-icon-lock"
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            @input="checkPasswordStrength"
          ></el-input>
          <!-- 密码强度指示器 -->
          <div class="password-strength" v-if="registerForm.password">
            <div class="strength-bar">
              <div class="strength-fill" :class="passwordStrength.level" :style="{width: passwordStrength.width}"></div>
            </div>
            <div class="strength-text" :class="passwordStrength.textClass">{{ passwordStrength.text }}</div>
          </div>
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input
            prefix-icon="el-icon-lock"
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="realName">
          <el-input
            prefix-icon="el-icon-user"
            v-model="registerForm.realName"
            placeholder="请输入真实姓名"
            clearable
          ></el-input>
        </el-form-item>
        
        <el-form-item prop="contact">
          <el-input
            prefix-icon="el-icon-phone"
            v-model="registerForm.contact"
            placeholder="请输入手机号或邮箱"
            clearable
          ></el-input>
        </el-form-item>
        
        <!-- 注册按钮 -->
        <el-form-item class="register-btn-form-item">
          <el-button
            class="register-btn"
            type="primary"
            :disabled="!isFormValid"
            :loading="registerBtnLoading"
            @click="submitForm('registerForm')"
          >注 册</el-button>
        </el-form-item>
        
        <!-- 登录引导 -->
        <div class="login-tip">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="goToLogin">立即登录</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import CanvasNest from 'canvas-nest.js'
import { mock } from '@/mock'
import { debounce } from 'lodash'

const config = {
  color: '64, 158, 255',
  pointColor: '64, 158, 255',
  opacity: 0.5,
  count: 99,
  zIndex: -1
}

export default {
  name: 'Register',
  data() {
    // 自定义确认密码验证规则
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    // 自定义联系信息验证规则（手机号或邮箱）
    const validateContact = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入手机号或邮箱'))
      } else {
        // 手机号正则表达式
        const phoneRegex = /^1[3-9]\d{9}$/
        // 邮箱正则表达式
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
        
        if (phoneRegex.test(value) || emailRegex.test(value)) {
          callback()
        } else {
          callback(new Error('请输入有效的手机号或邮箱'))
        }
      }
    }
    
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        realName: '',
        contact: ''
      },
      registerFormRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' },
          { pattern: /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/, message: '用户名只能包含字母、数字、下划线和中文', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' },
          { pattern: /^[\u4e00-\u9fa5a-zA-Z\s]+$/, message: '真实姓名只能包含中文、英文字母和空格', trigger: 'blur' }
        ],
        contact: [
          { required: true, message: '请输入手机号或邮箱', trigger: 'blur' },
          { validator: validateContact, trigger: 'blur' }
        ]
      },
      registerBtnLoading: false,
      usernameCheckResult: {
        show: false,
        type: '', // 'success' or 'error'
        message: ''
      },
      passwordStrength: {
        level: '', // 'weak', 'medium', 'strong'
        width: '0%',
        text: '',
        textClass: ''
      },
      // 防抖函数，用于用户名唯一性检查
      debouncedCheckUsername: null
    }
  },
  computed: {
    // 检查表单是否有效
    isFormValid() {
      return this.registerForm.username &&
             this.registerForm.password &&
             this.registerForm.confirmPassword &&
             this.registerForm.realName &&
             this.registerForm.contact &&
             this.passwordStrength.level === 'strong' &&
             this.usernameCheckResult.type === 'success'
    }
  },
  created() {
    // 初始化防抖函数
    this.debouncedCheckUsername = debounce(this.checkUsernameUnique, 500)
  },
  mounted() {
    // 绘制背景效果
    this.$nextTick(() => {
      let element = document.getElementById('registerBackground')
      new CanvasNest(element, config)
    })
  },
  methods: {
    /**
     * 提交注册表单
     */
    submitForm(formName) {
      this.$refs[formName].validate(async (valid) => {
        if (valid) {
          this.registerBtnLoading = true
          try {
            const res = await mock.user.mockRegister({
              username: this.registerForm.username,
              password: this.registerForm.password,
              realName: this.registerForm.realName,
              email: this.isEmail(this.registerForm.contact) ? this.registerForm.contact : undefined,
              phone: this.isPhone(this.registerForm.contact) ? this.registerForm.contact : undefined
            })
            
            this.registerBtnLoading = false
            if (res.code === 200) {
              this.$message.success('注册成功！请登录您的账号')
              // 跳转到登录页面
              setTimeout(() => {
                this.$router.push('/login')
              }, 1500)
            } else {
              this.$message.error(res.message || '注册失败')
            }
          } catch (e) {
            this.registerBtnLoading = false
            this.$message.error('注册失败，请稍后重试')
          }
        } else {
          this.$message.error('请完善信息！')
          return false
        }
      })
    },
    
    /**
     * 检查用户名是否唯一
     */
    async checkUsernameUnique() {
      if (!this.registerForm.username) {
        this.usernameCheckResult = { show: false, type: '', message: '' }
        return
      }
      
      // 验证用户名格式
      const usernamePattern = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/
      if (!usernamePattern.test(this.registerForm.username)) {
        this.usernameCheckResult = {
          show: true,
          type: 'error',
          message: '用户名只能包含字母、数字、下划线和中文'
        }
        return
      }
      
      try {
        // 模拟检查用户名是否已存在
        const res = await mock.user.mockCheckUsername({ username: this.registerForm.username })
        if (res.code === 200) {
          this.usernameCheckResult = {
            show: true,
            type: 'success',
            message: '用户名可用'
          }
        } else {
          this.usernameCheckResult = {
            show: true,
            type: 'error',
            message: res.message || '用户名已存在'
          }
        }
      } catch (e) {
        this.usernameCheckResult = {
          show: true,
          type: 'error',
          message: '网络错误，请稍后重试'
        }
      }
    },
    
    /**
     * 检查密码强度
     */
    checkPasswordStrength() {
      const password = this.registerForm.password
      
      if (!password) {
        this.passwordStrength = {
          level: '',
          width: '0%',
          text: '',
          textClass: ''
        }
        return
      }
      
      // 密码强度检查逻辑
      let score = 0
      let level = ''
      let width = ''
      let text = ''
      let textClass = ''
      
      // 长度检查
      if (password.length >= 8) score += 1
      if (password.length >= 12) score += 1
      
      // 包含小写字母
      if (/[a-z]/.test(password)) score += 1
      
      // 包含大写字母
      if (/[A-Z]/.test(password)) score += 1
      
      // 包含数字
      if (/\d/.test(password)) score += 1
      
      // 包含特殊字符
      if (/[!@#$%^&*(),.?":{}|<>]/.test(password)) score += 1
      
      if (score <= 2) {
        level = 'weak'
        width = '33%'
        text = '弱'
        textClass = 'weak-text'
      } else if (score <= 4) {
        level = 'medium'
        width = '66%'
        text = '中等'
        textClass = 'medium-text'
      } else {
        level = 'strong'
        width = '100%'
        text = '强'
        textClass = 'strong-text'
      }
      
      this.passwordStrength = {
        level,
        width,
        text,
        textClass
      }
    },
    
    /**
     * 判断是否为邮箱
     */
    isEmail(str) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      return emailRegex.test(str)
    },
    
    /**
     * 判断是否为手机号
     */
    isPhone(str) {
      const phoneRegex = /^1[3-9]\d{9}$/
      return phoneRegex.test(str)
    },
    
    /**
     * 跳转到登录页面
     */
    goToLogin() {
      this.$router.push('/login')
    }
  }
}
</script>

<style lang="stylus" scoped>
.register-wrapper {
  position: relative;
  min-height: calc(100vh - 189px) !important;
  padding-top: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
  
  // 医疗主题背景装饰
  .medical-bg {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
    overflow: hidden;
    
    .bg-circle {
      position: absolute;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.1);
      animation: float 6s ease-in-out infinite;
    }
    
    .bg-circle-1 {
      width: 200px;
      height: 200px;
      top: 10%;
      left: 5%;
      animation-delay: 0s;
    }
    
    .bg-circle-2 {
      width: 300px;
      height: 300px;
      bottom: 20%;
      right: 10%;
      animation-delay: 2s;
    }
    
    .bg-circle-3 {
      width: 150px;
      height: 150px;
      top: 50%;
      right: 20%;
      animation-delay: 4s;
    }
    
    .medical-icon {
      position: absolute;
      font-size: 40px;
      color: rgba(255, 255, 255, 0.15);
      font-weight: bold;
      animation: rotate 10s linear infinite;
    }
    
    .medical-icon-1 {
      top: 30%;
      left: 15%;
      transform-origin: center;
    }
    
    .medical-icon-2 {
      bottom: 30%;
      left: 20%;
      font-size: 30px;
      transform-origin: center;
      animation-delay: 3s;
    }
  }

  .form-wrapper {
    position: relative;
    z-index: 10;
    width: 800px;
    margin: 0 auto;
    padding: 40px;
    background: rgba(255, 255, 255, 0.95);
    border-radius: 16px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    backdrop-filter: blur(10px);
    display: flex;
    
    .back-login {
      position: absolute;
      top: 20px;
      left: 20px;
      
      .el-button {
        color: #909399;
        font-size: 14px;
        
        &:hover {
          color: #409EFF;
        }
      }
    }
    
    .logo-section {
      text-align: center;
      margin-bottom: 30px;
      flex: 1;
      max-width: 400px;
      
      .logo-icon {
        font-size: 60px;
        color: #67C23A;
        margin-bottom: 15px;
        animation: pulse 2s ease-in-out infinite;
      }
      
      .register-title {
        margin: 10px 0;
        font-weight: 600;
        font-size: 28px;
        color: #303133;
        letter-spacing: 2px;
      }
      
      .register-subtitle {
        font-weight: 400;
        color: #909399;
        font-size: 14px;
        line-height: 1.6;
      }
    }

    .register-form {
      width: 100%;
      flex: 1;
      padding-left: 40px;
      border-left: 1px solid #ebeef5;
      
      >>> .el-form-item__content {
        margin-left: 0 !important;
      }

      &>>> .el-input__inner {
        font-size: 15px;
        height: 45px;
        border-radius: 8px;
        border: 1px solid #DCDFE6;
        transition: all 0.3s;
        
        &:focus {
          border-color: #409EFF;
          box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
        }
      }
      
      .validation-info {
        display: flex;
        align-items: center;
        margin-top: 5px;
        font-size: 12px;
        
        i {
          margin-right: 5px;
          font-size: 14px;
        }
      }
      
      .password-strength {
        margin-top: 5px;
        
        .strength-bar {
          width: 100%;
          height: 4px;
          background: #ebeef5;
          border-radius: 2px;
          overflow: hidden;
          margin-bottom: 5px;
          
          .strength-fill {
            height: 100%;
            width: 0%;
            border-radius: 2px;
            transition: all 0.3s;
            
            &.weak {
              background: #F56C6C;
              width: 33%;
            }
            
            &.medium {
              background: #E6A23C;
              width: 66%;
            }
            
            &.strong {
              background: #67C23A;
              width: 100%;
            }
          }
        }
        
        .strength-text {
          font-size: 12px;
          
          &.weak-text {
            color: #F56C6C;
          }
          
          &.medium-text {
            color: #E6A23C;
          }
          
          &.strong-text {
            color: #67C23A;
          }
        }
      }

      .register-btn-form-item {
        margin-top: 30px;
        
        .register-btn {
          width: 100%;
          height: 45px;
          font-size: 16px;
          font-weight: 600;
          letter-spacing: 2px;
          border-radius: 8px;
          background: linear-gradient(135deg, #67C23A 0%, #409EFF 100%);
          border: none;
          transition: all 0.3s;
          
          &:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(103, 194, 58, 0.4);
          }
          
          &:active {
            transform: translateY(0);
          }
          
          &:disabled {
            background: #C0C4CC;
            cursor: not-allowed;
          }
        }

        &>>> .el-button {
          padding: 0;
        }
      }
      
      .login-tip {
        text-align: center;
        margin-top: 20px;
        font-size: 14px;
        color: #606266;
        
        span {
          margin-right: 8px;
        }
        
        .el-link {
          font-weight: 600;
        }
      }
    }
  }
}

// 动画
@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

// 响应式
@media screen and (max-width: 992px) {
  .register-wrapper {
    .form-wrapper {
      flex-direction: column;
      width: 90%;
      padding: 30px 20px;
      
      .logo-section {
        max-width: 100%;
        margin-bottom: 20px;
      }
      
      .register-form {
        padding-left: 0;
        border-left: none;
        padding-top: 20px;
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .register-wrapper {
    .form-wrapper {
      width: 95%;
      padding: 20px 15px;
    }
  }
}
</style>