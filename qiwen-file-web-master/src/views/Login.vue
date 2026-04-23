<template>
	<div class="login-container">
		<!-- 淡雅背景 -->
		<div class="bg-decoration">
			<div class="bg-circle circle-1"></div>
			<div class="bg-circle circle-2"></div>
			<div class="bg-circle circle-3"></div>
		</div>

		<!-- 主内容 -->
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
					<p class="brand-desc">安全 · 智能 · 高效</p>

					<!-- 特性 -->
					<div class="features">
						<div class="feature-item">
							<i class="el-icon-lock"></i>
							<span>数据加密存储</span>
						</div>
						<div class="feature-item">
							<i class="el-icon-search"></i>
							<span>智能文档检索</span>
						</div>
						<div class="feature-item">
							<i class="el-icon-user"></i>
							<span>多角色权限管理</span>
						</div>
					</div>
				</div>
			</div>

			<!-- 右侧表单区 -->
			<div class="form-section">
				<div class="form-container">
					<div class="form-header">
						<h2 class="form-title">欢迎登录</h2>
						<p class="form-subtitle">请输入您的账号信息</p>
					</div>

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
								v-model="loginForm.username"
								placeholder="用户名/手机号"
								prefix-icon="el-icon-user"
								clearable
							></el-input>
						</el-form-item>

						<el-form-item prop="password">
							<el-input
								v-model="loginForm.password"
								type="password"
								placeholder="密码"
								prefix-icon="el-icon-lock"
								show-password
								@keyup.enter.native="submitForm('loginForm')"
							></el-input>
						</el-form-item>

						<div class="form-options">
							<el-checkbox v-model="rememberMe">记住密码</el-checkbox>
							<el-link type="primary" :underline="false">忘记密码？</el-link>
						</div>

						<!-- 滑动验证 -->
						<el-form-item v-if="screenWidth > 768" class="verify-item">
							<drag-verify
								ref="dragVerifyRef"
								text="拖动滑块验证"
								successText="验证成功"
								handlerBg="#5B9BD5"
								:width="380"
								:isPassing.sync="isPassing"
								@update:isPassing="updateIsPassing"
							></drag-verify>
						</el-form-item>

						<el-form-item class="btn-item">
							<el-button
								type="primary"
								class="submit-btn"
								:disabled="loginBtnDisabled"
								:loading="loginBtnLoading"
								@click="submitForm('loginForm')"
							>{{ loginBtnLoading ? '登录中...' : '登 录' }}</el-button>
						</el-form-item>

						<div class="register-tip">
							<span>还没有账号？</span>
							<router-link to="/register" class="link">立即注册</router-link>
						</div>
					</el-form>
				</div>
			</div>
		</div>

		<!-- 移动端验证弹窗 -->
		<div
			class="mobile-verify-modal"
			v-show="isShowDragVerify"
			v-if="screenWidth <= 768"
			@click.self="isShowDragVerify = false"
		>
			<div class="modal-box">
				<p class="modal-title">安全验证</p>
				<drag-verify
					ref="dragVerifyRef"
					text="拖动滑块验证"
					successText="验证成功"
					handlerBg="#5B9BD5"
					:width="280"
					:isPassing.sync="isPassing"
					@update:isPassing="updateIsPassing"
				></drag-verify>
			</div>
		</div>
	</div>
</template>

<script>
import CanvasNest from 'canvas-nest.js'
import DragVerify from '_c/common/DragVerify.vue'
import { USER_ROLES } from '@/data/user'
import { login } from '@/request/user.js'

const config = {
	color: '91, 155, 213',
	pointColor: '91, 155, 213',
	opacity: 0.15,
	count: 50,
	zIndex: 0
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
					{ min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
				],
				password: [
					{ required: true, message: '请输入密码', trigger: 'blur' },
					{ min: 5, max: 20, message: '长度在 5 到 20 个字符', trigger: 'blur' }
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
		'loginForm.username'() {
			this.resetVerifyPassing()
		},
		'loginForm.password'() {
			this.resetVerifyPassing()
		}
	},
	created() {
		const rememberedUsername = localStorage.getItem('rememberedUsername')
		if (rememberedUsername) {
			this.loginForm.username = rememberedUsername
			this.rememberMe = true
		}

		if (this.$store.getters.isLogin) {
			let username = this.$store.getters.username
			this.$message({
				message: `${username} 您已登录！`,
				center: true,
				type: 'success'
			})
			this.redirectByRole(this.$store.getters.role)
		}
	},
	mounted() {
		this.$nextTick(() => {
			const el = document.querySelector('.login-container')
			if (el) new CanvasNest(el, config)
		})

		if (this.screenWidth <= 768) {
			this.loginBtnDisabled = false
		}
	},
	methods: {
		resetVerifyPassing() {
			this.isPassing = false
			if (this.$refs.dragVerifyRef) {
				this.$refs.dragVerifyRef.reset()
			}
			if (this.screenWidth > 768) {
				this.loginBtnDisabled = true
			}
		},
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
		submitForm(formName) {
			this.loginBtnLoading = true
			this.$refs[formName].validate((valid) => {
				if (valid) {
					if (this.screenWidth > 768) {
						this.handleUserLogin(formName)
					} else {
						this.isShowDragVerify = true
						this.loginBtnLoading = false
					}
				} else {
					this.$message.error('请完善信息！')
					this.loginBtnLoading = false
				}
			})
		},
		handleUserLogin(formName) {
			this.loginBtnLoading = true
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					try {
						const res = await login({
							telephone: this.loginForm.username,
							password: this.loginForm.password
						})
						this.loginBtnLoading = false
						if (this.screenWidth <= 768) {
							this.isShowDragVerify = false
						}
						if (res.code === 200001 || res.success) {
							const token = res.data.token.replace('Bearer ', '')
							this.$common.setCookies(this.$config.tokenKeyName, token)
							localStorage.setItem('token', token)

							const userInfo = {
								userId: res.data.userId,
								username: res.data.userName || res.data.username,
								realName: res.data.realName,
								telephone: res.data.telephone,
								email: res.data.email,
								role: this.determineUserRole(res.data),
								storageQuota: res.data.storageQuota || 10737418240,
								usedStorage: res.data.usedStorage || 0,
								status: res.data.available === 0 ? 'inactive' : 'active',
								createdTime: res.data.createDate,
								lastLoginTime: res.data.lastLoginDate
							}

							localStorage.setItem('userInfo', JSON.stringify(userInfo))
							this.$store.dispatch('loginSuccess', userInfo)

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
							this.resetVerifyPassing()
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
				}
			})
		},
		determineUserRole(userData) {
			if (userData.role) return userData.role
			if (userData.username === 'admin' || userData.userName === 'admin' || userData.email?.includes('admin')) return 'admin'
			if (userData.department) return 'doctor'
			return 'patient'
		},
		redirectByRole(role) {
			if (this.url) {
				this.$router.replace(this.url)
				return
			}
			const defaultRoute = this.$store.getters.defaultRoute
			if (defaultRoute && defaultRoute !== '/login') {
				this.$router.replace(defaultRoute)
			} else {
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
.login-container {
	position: relative;
	width: 100%;
	min-height: 100vh;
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

	.main-wrapper {
		position: relative;
		z-index: 10;
		display: flex;
		width: 100%;
		max-width: 1100px;
		min-height: 600px;
		background: white;
		border-radius: 16px;
		box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
		overflow: hidden;

		.brand-section {
			flex: 0 0 420px;
			background: linear-gradient(180deg, #F0F7FF 0%, #E3F2FD 100%);
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 50px 40px;
			border-right: 1px solid #EBF2F9;

			.brand-content {
				text-align: center;

				.logo-box {
					width: 90px;
					height: 90px;
					margin: 0 auto 28px;

					.logo-svg {
						width: 100%;
						height: 100%;
					}
				}

				.brand-title {
					font-size: 26px;
					font-weight: 600;
					color: #2C3E50;
					margin: 0 0 10px;
				}

				.brand-desc {
					font-size: 14px;
					color: #7F8C8D;
					margin: 0 0 35px;
					letter-spacing: 2px;
				}

				.features {
					display: flex;
					flex-direction: column;
					gap: 14px;

					.feature-item {
						display: flex;
						align-items: center;
						justify-content: center;
						gap: 10px;
						padding: 12px 20px;
						background: rgba(255, 255, 255, 0.7);
						border-radius: 8px;
						font-size: 14px;
						color: #5B9BD5;
						transition: all 0.25s;

						i {
							font-size: 18px;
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

		.form-section {
			flex: 1;
			display: flex;
			align-items: center;
			justify-content: center;
			padding: 50px 45px;

			.form-container {
				width: 100%;
				max-width: 380px;

				.form-header {
					margin-bottom: 32px;

					.form-title {
						font-size: 28px;
						font-weight: 600;
						color: #2C3E50;
						margin: 0 0 8px;
					}

					.form-subtitle {
						font-size: 14px;
						color: #95A5A6;
						margin: 0;
					}
				}

				.login-form {
					>>> .el-input__inner {
						height: 46px;
						border-radius: 8px;
						border: 1.5px solid #E0E6ED;
						font-size: 14px;
						transition: all 0.25s;

						&:focus {
							border-color: #5B9BD5;
							box-shadow: 0 0 0 3px rgba(91, 155, 213, 0.1);
						}
					}

					.form-options {
						display: flex;
						justify-content: space-between;
						align-items: center;
						margin: 20px 0;

						>>> .el-checkbox__label {
							color: #7F8C8D;
							font-size: 13px;
						}
					}

					.verify-item {
						margin: 24px 0;
					}

					.btn-item {
						margin-top: 28px;

						.submit-btn {
							width: 100%;
							height: 48px;
							font-size: 16px;
							font-weight: 500;
							border-radius: 8px;
							background: #5B9BD5;
							border: none;
							letter-spacing: 2px;
							transition: all 0.25s;

							&:hover:not(:disabled) {
								background: #4A8BC2;
								transform: translateY(-1px);
								box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3);
							}

							&:disabled {
								background: #BDC3C7;
							}
						}
					}

					.register-tip {
						text-align: center;
						margin-top: 24px;
						font-size: 14px;
						color: #95A5A6;

						.link {
							color: #5B9BD5;
							font-weight: 500;
							margin-left: 6px;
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

	.mobile-verify-modal {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		height: 100%;
		background: rgba(0, 0, 0, 0.5);
		z-index: 9999;
		display: flex;
		align-items: center;
		justify-content: center;

		.modal-box {
			background: white;
			padding: 32px 24px;
			border-radius: 12px;
			text-align: center;

			.modal-title {
				font-size: 17px;
				font-weight: 500;
				color: #2C3E50;
				margin: 0 0 20px;
			}
		}
	}
}

@media screen and (max-width: 1024px) {
	.login-container {
		.main-wrapper {
			flex-direction: column;
			max-height: 92vh;

			.brand-section {
				flex: none;
				padding: 35px 30px;
				border-right: none;
				border-bottom: 1px solid #EBF2F9;

				.brand-content {
					.logo-box {
						width: 70px;
						height: 70px;
						margin-bottom: 20px;
					}

					.brand-title {
						font-size: 22px;
					}

					.features {
						flex-direction: row;
						flex-wrap: wrap;
						justify-content: center;
						gap: 10px;

						.feature-item {
							padding: 8px 16px;
							font-size: 13px;
						}
					}
				}
			}

			.form-section {
				padding: 35px 30px;
			}
		}
	}
}

@media screen and (max-width: 768px) {
	.login-container {
		padding: 10px;

		.main-wrapper {
			border-radius: 12px;

			.brand-section {
				padding: 28px 20px;

				.brand-content {
					.logo-box {
						width: 60px;
						height: 60px;
					}

					.brand-title {
						font-size: 20px;
					}

					.features {
						display: none;
					}
				}
			}

			.form-section {
				padding: 28px 20px;

				.form-container {
					.form-header {
						.form-title {
							font-size: 24px;
						}
					}

					.login-form {
						>>> .el-input__inner {
							height: 42px;
						}

						.btn-item .submit-btn {
							height: 44px;
						}
					}
				}
			}
		}
	}
}
</style>
