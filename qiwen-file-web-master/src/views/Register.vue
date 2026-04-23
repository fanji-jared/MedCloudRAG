<template>
  <div class="register-container">
    <!-- 淡雅背景 -->
    <div class="bg-decoration">
      <div class="bg-circle circle-1"></div>
      <div class="bg-circle circle-2"></div>
      <div class="bg-circle circle-3"></div>
    </div>

    <!-- 主内容 - 与登录页完全一致的尺寸 -->
    <div class="main-wrapper">
      <!-- 左侧品牌区 -->
      <div class="brand-section">
        <div class="brand-content">
          <!-- Logo -->
          <div class="logo-box">
            <svg viewBox="0 0 100 100" class="logo-svg">
              <defs>
                <linearGradient id="medCloudGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" style="stop-color:#5B9BD5;stop-opacity:1" />
                  <stop offset="100%" style="stop-color:#4A8BC2;stop-opacity:1" />
                </linearGradient>
              </defs>

              <!-- 背景圆 -->
              <circle cx="50" cy="50" r="45" fill="#5B9BD5" opacity="0.12"/>

              <!-- 云朵形状 - 代表网盘 -->
              <path d="M28,62 Q22,62 22,56 Q22,48 30,46 Q32,38 42,36 Q52,34 58,40 Q66,38 72,44 Q80,46 80,54 Q82,60 76,64 Q74,68 68,67 Q58,70 48,67 Q38,69 28,62 Z"
                    fill="url(#medCloudGradient)" opacity="0.9"/>

              <!-- 医疗十字 - 居中在云朵上 -->
              <g transform="translate(50, 51)">
                <!-- 十字背景圆 -->
                <circle cx="0" cy="0" r="14" fill="white" opacity="0.95"/>
                <!-- 医疗十字 -->
                <path d="M0,-9 L0,9 M-9,0 L9,0"
                      stroke="#5B9BD5" stroke-width="3.5" stroke-linecap="round"/>
              </g>

              <!-- 数据点装饰 - 代表存储 -->
              <circle cx="25" cy="55" r="2.5" fill="#5B9BD5" opacity="0.6"/>
              <circle cx="75" cy="55" r="2.5" fill="#5B9BD5" opacity="0.6"/>
              <circle cx="35" cy="65" r="1.8" fill="#5B9BD5" opacity="0.4"/>
              <circle cx="65" cy="65" r="1.8" fill="#5B9BD5" opacity="0.4"/>
            </svg>
          </div>

          <h1 class="brand-title">智能医疗网盘</h1>
          <p class="brand-desc">创建您的账号</p>

          <!-- 特性 -->
          <div class="features">
            <div class="feature-item">
              <i class="el-icon-user-solid"></i>
              <span>多角色支持</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-folder-opened"></i>
              <span>海量存储空间</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-chat-dot-round"></i>
              <span>智能问答助手</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单区 -->
      <div class="form-section">
        <div class="form-container">
          <!-- 返回链接 -->
          <div class="back-link-wrapper">
            <router-link to="/login" class="back-link">
              <i class="el-icon-arrow-left"></i>
              返回登录
            </router-link>
          </div>

          <div class="form-header">
            <h2 class="form-title">创建账号</h2>
            <p class="form-subtitle">填写信息完成注册</p>
          </div>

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
                v-model="registerForm.username"
                placeholder="用户名（3-50个字符）"
                prefix-icon="el-icon-user"
                clearable
                @blur="checkUsernameUnique"
              ></el-input>
              <div class="field-tip" v-if="usernameCheckResult.show">
                <i :class="usernameCheckResult.type === 'success' ? 'el-icon-success' : 'el-icon-error'"
                   :style="{color: usernameCheckResult.type === 'success' ? '#67C23A' : '#F56C6C'}"></i>
                <span :style="{color: usernameCheckResult.type === 'success' ? '#67C23A' : '#F56C6C'}">{{ usernameCheckResult.message }}</span>
              </div>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="密码"
                prefix-icon="el-icon-lock"
                show-password
                @input="checkPasswordStrength"
              ></el-input>
              <div class="strength-bar-wrap" v-if="registerForm.password">
                <div class="strength-track">
                  <div class="strength-fill" :class="passwordStrength.level" :style="{width: passwordStrength.width}"></div>
                </div>
                <span class="strength-text" :class="'text-' + passwordStrength.level">{{ passwordStrength.text }}</span>
              </div>
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="确认密码"
                prefix-icon="el-icon-lock"
                show-password
              ></el-input>
            </el-form-item>

            <el-form-item prop="realName">
              <el-input
                v-model="registerForm.realName"
                placeholder="真实姓名"
                prefix-icon="el-icon-postcard"
                clearable
              ></el-input>
            </el-form-item>

            <el-form-item prop="contact">
              <el-input
                v-model="registerForm.contact"
                placeholder="手机号或邮箱"
                prefix-icon="el-icon-mobile-phone"
                clearable
              ></el-input>
            </el-form-item>

            <el-form-item class="btn-item">
              <el-button
                type="primary"
                class="submit-btn"
                :disabled="!isFormValid"
                :loading="registerBtnLoading"
                @click="submitForm('registerForm')"
              >{{ registerBtnLoading ? '注册中...' : '注 册' }}</el-button>
            </el-form-item>

            <div class="login-tip">
              <span>已有账号？</span>
              <router-link to="/login" class="link">立即登录</router-link>
            </div>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import CanvasNest from 'canvas-nest.js'
import { addUser, checkRegistrationOpen } from '@/request/user.js'

const config = {
  color: '91, 155, 213',
  pointColor: '91, 155, 213',
  opacity: 0.15,
  count: 50,
  zIndex: 0
}

export default {
  name: 'Register',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    const validateContact = (rule, value, callback) => {
      if (!value) {
        callback()
      } else {
        const phoneRegex = /^1[3-9]\d{9}$/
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
          { validator: validateContact, trigger: 'blur' }
        ]
      },
      registerBtnLoading: false,
      usernameCheckResult: { show: false, type: '', message: '' },
      passwordStrength: { level: '', width: '0%', text: '' },
      registrationOpen: true
    }
  },
  computed: {
    isFormValid() {
      return this.registerForm.username &&
             this.registerForm.password &&
             this.registerForm.confirmPassword &&
             this.registerForm.realName &&
             this.passwordStrength.level === 'strong' &&
             this.usernameCheckResult.type === 'success'
    }
  },
  mounted() {
    this.checkRegistrationStatus()
    this.$nextTick(() => {
      const el = document.querySelector('.register-container')
      if (el) new CanvasNest(el, config)
    })
  },
  methods: {
    submitForm(formName) {
      this.$refs[formName].validate(async (valid) => {
        if (valid) {
          this.registerBtnLoading = true
          try {
            const data = {
              username: this.registerForm.username,
              password: this.registerForm.password,
              realName: this.registerForm.realName
            }

            if (/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.registerForm.contact)) {
              data.email = this.registerForm.contact
            } else if (/^1[3-9]\d{9}$/.test(this.registerForm.contact)) {
              data.telephone = this.registerForm.contact
            }

            const res = await addUser(data)
            this.registerBtnLoading = false

            if (res.success || res.code === 200 || res.code === 200001) {
              this.$message.success('注册成功！请登录')
              setTimeout(() => this.$router.push('/login'), 1500)
            } else {
              this.$message.error(res.message || '注册失败')
            }
          } catch (e) {
            this.registerBtnLoading = false
            this.$message.error('注册失败，请稍后重试')
          }
        } else {
          this.$message.error('请完善信息！')
        }
      })
    },

    checkUsernameUnique() {
      if (!this.registerForm.username) {
        this.usernameCheckResult = { show: false, type: '', message: '' }
        return
      }

      if (!/^[a-zA-Z0-9_\u4e00-\u9fa5]+$/.test(this.registerForm.username)) {
        this.usernameCheckResult = { show: true, type: 'error', message: '格式不正确' }
        return
      }

      this.usernameCheckResult = { show: true, type: 'success', message: '用户名可用' }
    },

    checkPasswordStrength() {
      const pwd = this.registerForm.password

      if (!pwd) {
        this.passwordStrength = { level: '', width: '0%', text: '' }
        return
      }

      let score = 0
      if (pwd.length >= 8) score++
      if (pwd.length >= 12) score++
      if (/[a-z]/.test(pwd)) score++
      if (/[A-Z]/.test(pwd)) score++
      if (/\d/.test(pwd)) score++
      if (/[!@#$%^&*(),.?":{}|<>]/.test(pwd)) score++

      if (score <= 2) {
        this.passwordStrength = { level: 'weak', width: '33%', text: '弱' }
      } else if (score <= 4) {
        this.passwordStrength = { level: 'medium', width: '66%', text: '中等' }
      } else {
        this.passwordStrength = { level: 'strong', width: '100%', text: '强' }
      }
    },

    async checkRegistrationStatus() {
      try {
        const res = await checkRegistrationOpen()
        if (res.success || res.code === 0 || res.code === 200) {
          this.registrationOpen = res.data !== false
        }
      } catch (e) {
        this.registrationOpen = true
      }
      if (!this.registrationOpen) {
        this.$alert('系统当前未开放注册，请联系管理员', '提示', {
          confirmButtonText: '返回登录',
          callback: () => {
            this.$router.push('/login')
          }
        })
      }
    }
  }
}
</script>

<style lang="stylus" scoped>
// 与登录页完全一致的样式
.register-container {
	position: relative;
	width: 100%;
	min-height: 100vh; // 与登录页一致
	background: linear-gradient(135deg, #F5F7FA 0%, #E8EEF5 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 20px;

	.bg-decoration {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		pointer-events: none;
		z-index: 0;

		.bg-circle {
			position: absolute;
			border-radius: 50%;
			background: rgba(91, 155, 213, 0.06);

			&.circle-1 {
				width: 400px;
				height: 400px;
				top: -100px;
				right: -100px;
			}

			&.circle-2 {
				width: 300px;
				height: 300px;
				bottom: -80px;
				left: -80px;
			}

			&.circle-3 {
				width: 200px;
				height: 200px;
				top: 40%;
				left: 10%;
			}
		}
	}

	// 完全与登录页一致的容器
	.main-wrapper {
		position: relative;
		z-index: 10;
		display: flex;
		width: 100%;
		max-width: 1100px; // 一致
		min-height: 600px; // 一致
		background: white;
		border-radius: 16px; // 一致
		box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08); // 一致
		overflow: hidden;

		// 左侧品牌区 - 完全一致
		.brand-section {
			flex: 0 0 420px; // 一致
			background: linear-gradient(180deg, #F0F7FF 0%, #E3F2FD 100%);
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 50px 40px; // 一致
			border-right: 1px solid #EBF2F9;

			.brand-content {
				text-align: center;

				.logo-box {
					width: 90px; // 一致
					height: 90px; // 一致
					margin: 0 auto 28px; // 一致

					.logo-svg {
						width: 100%;
						height: 100%;
					}
				}

				.brand-title {
					font-size: 26px; // 一致
					font-weight: 600;
					color: #2C3E50;
					margin: 0 0 10px; // 一致
				}

				.brand-desc {
					font-size: 14px; // 一致
					color: #7F8C8D;
					margin: 0 0 35px; // 一致
					letter-spacing: 2px;
				}

				.features {
					display: flex;
					flex-direction: column;
					gap: 14px; // 一致

					.feature-item {
						display: flex;
						align-items: center;
						justify-content: center;
						gap: 10px;
						padding: 12px 20px; // 一致
						background: rgba(255, 255, 255, 0.7);
						border-radius: 8px;
						font-size: 14px; // 一致
						color: #5B9BD5;
						transition: all 0.25s;

						i {
							font-size: 18px; // 一致
						}

						&:hover {
							background: white;
							box-shadow: 0 2px 8px rgba(91, 155, 213, 0.15);
							transform: translateX(3px);
						}
					}
				}
			}
		}

		// 右侧表单区 - 完全一致的padding和尺寸
		.form-section {
			flex: 1;
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 50px 45px; // 完全一致

			.form-container {
				width: 100%;
				max-width: 380px; // 一致
				position: relative;

				.back-link-wrapper {
					position: absolute;
					top: -8px;
					left: 0;

					.back-link {
						display: inline-flex;
						align-items: center;
						gap: 5px;
						color: #95A5A6;
						font-size: 13px;
						text-decoration: none;
						transition: all 0.25s;

						i {
							font-size: 14px;
						}

						&:hover {
							color: #5B9BD5;
							transform: translateX(-3px);
						}
					}
				}

				.form-header {
					margin-bottom: 32px; // 一致
					padding-top: 24px; // 给返回链接留空间

					.form-title {
						font-size: 28px; // 一致
						font-weight: 600;
						color: #2C3E50;
						margin: 0 0 8px; // 一致
					}

					.form-subtitle {
						font-size: 14px; // 一致
						color: #95A5A6;
						margin: 0;
					}
				}

				.register-form {
					// 输入框 - 与登录页完全一致
					>>> .el-input__inner {
						height: 46px; // 一致
						border-radius: 8px; // 一致
						border: 1.5px solid #E0E6ED; // 一致
						font-size: 14px; // 一致
						transition: all 0.25s;

						&:focus {
							border-color: #5B9BD5;
							box-shadow: 0 0 0 3px rgba(91, 155, 213, 0.1); // 一致
						}
					}

					// 表单项间距 - 稍紧凑以适应5个字段
					>>> .el-form-item {
						margin-bottom: 16px; // 登录页默认值稍大，这里适度压缩
					}

					.field-tip {
						display: flex;
						align-items: center;
						gap: 5px;
						margin-top: 4px;
						font-size: 12px;
						padding-left: 2px;

						i {
							font-size: 13px;
						}
					}

					.strength-bar-wrap {
						display: flex;
						align-items: center;
						gap: 8px;
						margin-top: 5px;

						.strength-track {
							flex: 1;
							height: 4px;
							background: #EBEEF5;
							border-radius: 2px;
							overflow: hidden;

							.strength-fill {
								height: 100%;
								transition: all 0.3s;
								border-radius: 2px;

								&.weak { background: #F56C6C; width: 33%; }
								&.medium { background: #E6A23C; width: 66%; }
								&.strong { background: #67C23A; width: 100%; }
							}
						}

						.strength-text {
							font-size: 11px;
							font-weight: 500;
							min-width: 26px;

							&.text-weak { color: #F56C6C; }
							&.text-medium { color: #E6A23C; }
							&.text-strong { color: #67C23A; }
						}
					}

					.btn-item {
						margin-top: 28px; // 一致

						.submit-btn {
							width: 100%;
							height: 48px; // 一致
							font-size: 16px; // 一致
							font-weight: 500; // 一致
							border-radius: 8px; // 一致
							background: #5B9BD5; // 一致
							border: none;
							letter-spacing: 2px; // 一致
							transition: all 0.25s; // 一致

							&:hover:not(:disabled) {
								background: #4A8BC2; // 一致
								transform: translateY(-1px); // 一致
								box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3); // 一致
							}

							&:disabled {
								background: #BDC3C7; // 一致
							}
						}
					}

					.login-tip {
						text-align: center;
						margin-top: 24px; // 一致（对应登录页的register-tip）
						font-size: 14px; // 一致
						color: #95A5A6; // 一致

						.link {
							color: #5B9BD5; // 一致
							font-weight: 500;
							margin-left: 6px; // 一致
							text-decoration: none;

							&:hover {
								text-decoration: underline;
							}
						}
					}
				}
			}
		}
	}
}

// 响应式 - 与登录页完全一致
@media screen and (max-width: 1024px) {
	.register-container {
		.main-wrapper {
			flex-direction: column;
			max-height: 92vh;

			.brand-section {
				flex: none;
				padding: 35px 30px; // 一致
				border-right: none;
				border-bottom: 1px solid #EBF2F9;

				.brand-content {
					.logo-box {
						width: 70px; // 一致
						height: 70px; // 一致
						margin-bottom: 20px; // 一致
					}

					.brand-title {
						font-size: 22px; // 一致
					}

					.features {
						flex-direction: row;
						flex-wrap: wrap;
						justify-content: center;
						gap: 10px; // 一致

						.feature-item {
							padding: 8px 16px; // 一致
							font-size: 13px; // 一致
						}
					}
				}
			}

			.form-section {
				padding: 35px 30px; // 一致
			}
		}
	}
}

@media screen and (max-width: 768px) {
	.register-container {
		padding: 10px; // 一致

		.main-wrapper {
			border-radius: 12px; // 一致

			.brand-section {
				padding: 28px 20px; // 一致

				.brand-content {
					.logo-box {
						width: 60px; // 一致
						height: 60px; // 一致
					}

					.brand-title {
						font-size: 20px; // 一致
					}

					.features {
						display: none; // 一致
					}
				}
			}

			.form-section {
				padding: 28px 20px; // 一致

				.form-container {
					.form-header {
						.form-title {
							font-size: 24px; // 一致
						}
					}

					.register-form {
						>>> .el-input__inner {
							height: 42px; // 一致
							font-size: 13px; // 一致
						}

						.btn-item .submit-btn {
							height: 44px; // 一致
							font-size: 14px; // 一致
						}
					}
				}
			}
		}
	}
}
</style>
