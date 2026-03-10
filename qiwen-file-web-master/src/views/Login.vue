<template>
	<div class="login-wrapper" id="loginBackground">
		<!-- 医疗主题背景装饰 -->
		<div class="medical-bg">
			<div class="bg-circle bg-circle-1"></div>
			<div class="bg-circle bg-circle-2"></div>
			<div class="bg-circle bg-circle-3"></div>
			<div class="medical-icon medical-icon-1">+</div>
			<div class="medical-icon medical-icon-2">+</div>
		</div>
		
		<div class="form-wrapper">
			<!-- Logo 和标题 -->
			<div class="logo-section">
				<div class="logo-icon">
					<i class="el-icon-s-medical"></i>
				</div>
				<h1 class="login-title">智能医疗网盘</h1>
				<p class="login-system">{{ $config.siteName }}</p>
			</div>
			
			<!-- 登录表单 -->
			<el-form
				class="login-form"
				ref="loginForm"
				:model="loginForm"
				:rules="loginFormRules"
				label-width="0px"
				hide-required-asterisk
			>
				<el-form-item prop="username">
					<el-input
						prefix-icon="el-icon-user"
						v-model="loginForm.username"
						placeholder="请输入用户名"
						clearable
					></el-input>
				</el-form-item>
				<el-form-item prop="password">
					<el-input
						prefix-icon="el-icon-lock"
						v-model="loginForm.password"
						type="password"
						placeholder="请输入密码"
						show-password
						@keyup.enter.native="submitForm('loginForm')"
					></el-input>
				</el-form-item>
				
				<!-- 记住我 -->
				<div class="login-options">
					<el-checkbox v-model="rememberMe">记住我</el-checkbox>
					<el-link type="primary" :underline="false" class="forgot-link">忘记密码？</el-link>
				</div>
				
				<!-- 滑动验证（大屏幕上显示） -->
				<el-form-item v-if="screenWidth > 768" class="drag-verify-item">
					<drag-verify
						ref="dragVerifyRef"
						text="请按住滑块拖动解锁"
						successText="验证通过"
						handlerIcon="el-icon-d-arrow-right"
						successIcon="el-icon-circle-check"
						handlerBg="#409EFF"
						:width="375"
						:isPassing.sync="isPassing"
						@update:isPassing="updateIsPassing"
					></drag-verify>
				</el-form-item>
				
				<!-- 登录按钮 -->
				<el-form-item class="login-btn-form-item">
					<el-button
						class="login-btn"
						type="primary"
						:disabled="loginBtnDisabled"
						:loading="loginBtnLoading"
						@click="submitForm('loginForm')"
						>登 录</el-button
					>
				</el-form-item>
				
				<!-- 注册引导 -->
				<div class="register-tip">
					<span>还没有账号？</span>
					<el-link type="primary" :underline="false" @click="goToRegister">立即注册</el-link>
				</div>
			</el-form>
		</div>
		
		<!-- 移动端滑动验证遮罩 -->
		<div
			class="drag-verify-modal"
			v-show="isShowDragVerify"
			v-if="screenWidth <= 768"
			@click.self="isShowDragVerify = false"
		>
			<drag-verify
				ref="dragVerifyRef"
				text="请按住滑块拖动解锁"
				successText="验证通过"
				handlerIcon="el-icon-d-arrow-right"
				successIcon="el-icon-circle-check"
				handlerBg="#409EFF"
				:width="300"
				:isPassing.sync="isPassing"
				@update:isPassing="updateIsPassing"
			></drag-verify>
		</div>
	</div>
</template>

<script>
import CanvasNest from 'canvas-nest.js'
import DragVerify from '_c/common/DragVerify.vue'
import { USER_ROLES } from '@/data/user'
import { login } from '@/request/user.js'

const config = {
	color: '64, 158, 255',
	pointColor: '64, 158, 255',
	opacity: 0.5,
	count: 99,
	zIndex: -1
}

export default {
	name: 'Login',
	components: { DragVerify },
	data() {
		return {
			loginForm: {
				username: '',
				password: ''
			},
			loginFormRules: {
				username: [
					{ required: true, message: '请输入用户名', trigger: 'blur' },
					{
						min: 3,
						max: 50,
						message: '长度在 3 到 50 个字符',
						trigger: 'blur'
					}
				],
				password: [
					{ required: true, message: '请输入密码', trigger: 'blur' },
					{
						min: 5,
						max: 20,
						message: '长度在 5 到 20 个字符',
						trigger: 'blur'
					}
				]
			},
			rememberMe: false,
			isShowDragVerify: false,
			isPassing: false,
			loginBtnDisabled: true,
			loginBtnLoading: false
		}
	},
	computed: {
		url() {
			let _url = this.$route.query.Rurl
			return _url ? { path: _url } : null
		},
		screenWidth() {
			return this.$store.state.common.screenWidth
		}
	},
	watch: {
		//  滑动解锁验证通过时，若重新输入用户名或密码，滑动解锁恢复原样
		'loginForm.username'() {
			this.resetVerifyPassing()
		},
		'loginForm.password'() {
			this.resetVerifyPassing()
		}
	},
	created() {
		// 检查是否记住用户名
		const rememberedUsername = localStorage.getItem('rememberedUsername')
		if (rememberedUsername) {
			this.loginForm.username = rememberedUsername
			this.rememberMe = true
		}
		
		// 用户若已登录，自动跳转到首页
		if (this.$store.getters.isLogin) {
			let username = this.$store.getters.username
			this.$message({
				message: `${username} 您已登录！已跳转到首页`,
				center: true,
				type: 'success'
			})
			this.redirectByRole(this.$store.getters.role)
		}
		//  绘制背景图
		this.$nextTick(() => {
			let element = document.getElementById('loginBackground')
			new CanvasNest(element, config)
		})
	},
	mounted() {
		if (this.screenWidth <= 768) {
			this.loginBtnDisabled = false
		}
	},
	methods: {
		/**
		 * 重置滑动解锁至未解锁状态
		 * 注册按钮禁用
		 */
		resetVerifyPassing() {
			this.isPassing = false
			this.$refs.dragVerifyRef.reset()
			if (this.screenWidth > 768) {
				this.loginBtnDisabled = true
			}
		},
		/**
		 * 滑动解锁完成 回调函数
		 * @param {boolean} isPassing 解锁是否通过
		 */
		updateIsPassing(isPassing) {
			if (isPassing) {
				if (this.screenWidth > 768) {
					this.loginBtnDisabled = false
				} else {
					this.handleUserLogin('loginForm')
				}
			} else {
				if (this.screenWidth > 768) {
					this.loginBtnDisabled = true
				}
			}
		},
		/**
		 * 登录按钮点击事件 表单验证&用户登录
		 * @param {boolean} formName 表单ref值
		 */
		submitForm(formName) {
			this.loginBtnLoading = true
			this.$refs[formName].validate((valid) => {
				if (valid) {
					// 表单各项校验通过
					if (this.screenWidth > 768) {
						this.handleUserLogin(formName)
					} else {
						this.isShowDragVerify = true
						this.loginBtnLoading = false
					}
				} else {
					this.$message.error('请完善信息！')
					this.loginBtnLoading = false
					return false
				}
			})
		},
		/**
		 * 用户登录
		 */
		handleUserLogin(formName) {
			this.loginBtnLoading = true
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					try {
						// 使用真实后端登录
						const res = await login({
							telephone: this.loginForm.username,
							password: this.loginForm.password
						})
						this.loginBtnLoading = false
						if (this.screenWidth <= 768) {
							this.isShowDragVerify = false
						}
						if (res.code === 200001 || res.success) {
							// 后端返回的 token 格式为 "Bearer xxx"，需要提取
							const token = res.data.token.replace('Bearer ', '')
							this.$common.setCookies(this.$config.tokenKeyName, token)
							localStorage.setItem('token', token)
							
							// 将后端用户信息转换为前端需要的格式
							const userInfo = {
								userId: res.data.userId,
								username: res.data.userName || res.data.username,
								realName: res.data.realName,
								telephone: res.data.telephone,
								email: res.data.email,
								role: this.determineUserRole(res.data), // 根据后端数据确定角色
								storageQuota: res.data.storageQuota || 10737418240,
								usedStorage: res.data.usedStorage || 0,
								status: res.data.available === 0 ? 'inactive' : 'active',
								createdTime: res.data.createDate,
								lastLoginTime: res.data.lastLoginDate
							}
							
							localStorage.setItem('userInfo', JSON.stringify(userInfo))
							this.$store.dispatch('loginSuccess', userInfo)
							
							// 记住用户名
							if (this.rememberMe) {
								localStorage.setItem('rememberedUsername', this.loginForm.username)
							} else {
								localStorage.removeItem('rememberedUsername')
							}
							
							this.$message.success('登录成功！')
							this.$refs[formName].resetFields()
							this.redirectByRole(userInfo.role)
						} else {
							this.$message.error(res.message || '用户名或密码错误！')
							this.isPassing = false
							this.$refs.dragVerifyRef.reset()
						}
					} catch (e) {
						this.loginBtnLoading = false
						if (this.screenWidth <= 768) {
							this.isShowDragVerify = false
						}
						this.$message.error('登录失败，请稍后重试')
					}
				} else {
					this.$message.error('请完善信息！')
					this.loginBtnLoading = false
					return false
				}
			})
		},
		/**
		 * 根据后端数据确定用户角色
		 * 这里可以根据用户的部门、职位等字段来判断角色
		 */
		determineUserRole(userData) {
			// 优先使用后端返回的角色
			if (userData.role) {
				return userData.role
			}
			// 管理员判断：可以根据用户名、邮箱或其他标识
			if (userData.username === 'admin' || userData.userName === 'admin' || userData.email?.includes('admin')) {
				return 'admin'
			}
			// 医生判断：可以根据部门字段
			if (userData.department) {
				return 'doctor'
			}
			// 默认为患者
			return 'patient'
		},
		/**
		 * 跳转到注册页面
		 */
		goToRegister() {
			this.$router.push('/register')
		},
		redirectByRole(role) {
			// 如果有 redirect 参数，优先跳转
			if (this.url) {
				this.$router.replace(this.url)
				return
			}
			// 使用 Vuex 中的角色默认路由
			const defaultRoute = this.$store.getters.defaultRoute
			if (defaultRoute && defaultRoute !== '/login') {
				this.$router.replace(defaultRoute)
			} else {
				// 降级处理
				switch (role) {
					case USER_ROLES.ADMIN:
						this.$router.replace({ path: '/admin' })
						break
					case USER_ROLES.DOCTOR:
					case USER_ROLES.PATIENT:
					default:
						this.$router.replace({ name: 'File', query: { fileType: 0, filePath: '/' } })
						break
				}
			}
		}
	}
}
</script>
<style lang="stylus" scoped>
.login-wrapper {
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
    width: 420px;
    margin: 0 auto;
    padding: 40px;
    background: rgba(255, 255, 255, 0.95);
    border-radius: 16px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    backdrop-filter: blur(10px);
    
    .logo-section {
      text-align: center;
      margin-bottom: 30px;
      
      .logo-icon {
        font-size: 60px;
        color: #409EFF;
        margin-bottom: 15px;
        animation: pulse 2s ease-in-out infinite;
      }
      
      .login-title {
        margin: 10px 0;
        font-weight: 600;
        font-size: 28px;
        color: #303133;
        letter-spacing: 2px;
      }
      
      .login-system {
        font-weight: 400;
        color: #909399;
        font-size: 14px;
      }
    }

    .login-form {
      width: 100%;
      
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
      
      .login-options {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin: 15px 0;
        
        .forgot-link {
          font-size: 14px;
        }
      }
      
      .drag-verify-item {
        margin: 20px 0;
      }

      .login-btn-form-item {
        margin-top: 25px;
        
        .login-btn {
          width: 100%;
          height: 45px;
          font-size: 16px;
          font-weight: 600;
          letter-spacing: 2px;
          border-radius: 8px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border: none;
          transition: all 0.3s;
          
          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
          }
          
          &:active {
            transform: translateY(0);
          }
        }

        &>>> .el-button {
          padding: 0;
        }
      }
      
      .register-tip {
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
@media screen and (max-width: 768px) {
  .login-wrapper {
    .form-wrapper {
      width: 90%;
      padding: 30px 20px;
      
      .logo-section {
        .logo-icon {
          font-size: 50px;
        }
        
        .login-title {
          font-size: 24px;
        }
      }
    }
  }
}
</style>
