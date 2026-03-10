import { checkUserLoginInfo } from '_r/user.js'
import { USER_ROLES, ROLE_PERMISSIONS, ROLE_NAMES } from '@/data/user'

// 角色对应的默认路由
const ROLE_ROUTES = {
  [USER_ROLES.ADMIN]: '/admin',
  [USER_ROLES.DOCTOR]: '/',
  [USER_ROLES.PATIENT]: '/'
}

export default {
	state: {
		isLogin: false,
		userInfoObj: {},
		role: null,
		permissions: []
	},
	getters: {
		isLogin: (state) => state.isLogin,
		userInfo: (state) => state.userInfoObj,
		role: (state) => state.role,
		roleName: (state) => ROLE_NAMES[state.role] || '未知',
		permissions: (state) => state.permissions,
		isAdmin: (state) => state.role === USER_ROLES.ADMIN,
		isDoctor: (state) => state.role === USER_ROLES.DOCTOR,
		isPatient: (state) => state.role === USER_ROLES.PATIENT,
		hasPermission: (state) => (permission) => {
			if (state.permissions.includes('*')) return true
			return state.permissions.includes(permission)
		},
		// 获取角色默认路由
		defaultRoute: (state) => {
			return ROLE_ROUTES[state.role] || '/login'
		},
		// 获取用户名
		username: (state) => {
			return state.userInfoObj.username || state.userInfoObj.realName || ''
		}
	},
	mutations: {
		changeIsLogin(state, data) {
			state.isLogin = data
		},
		changeUserInfoObj(state, data) {
			state.userInfoObj = Object.assign({}, state.userInfoObj, data)
		},
		setUserRole(state, role) {
			state.role = role
			state.permissions = ROLE_PERMISSIONS[role] || []
		},
		clearUserState(state) {
			state.isLogin = false
			state.userInfoObj = {}
			state.role = null
			state.permissions = []
		}
	},
	actions: {
		getUserInfo(context) {
			return checkUserLoginInfo().then((res) => {
				if (res.success || res.code === 200001 || res.code === 200) {
					const userData = res.data || res
					context.commit('changeIsLogin', true)
					
					// 优先使用后端返回的角色
					let role = userData.role
					if (!role) {
						// 管理员判断
						if (userData.username === 'admin' || userData.userName === 'admin' || userData.email?.includes('admin')) {
							role = 'admin'
						} else if (userData.department) {
							role = 'doctor'
						} else {
							role = 'patient'
						}
					}
					
					// 将后端用户信息转换为前端格式
					const userInfo = {
						userId: userData.userId,
						username: userData.userName || userData.username,
						realName: userData.realName,
						telephone: userData.telephone,
						email: userData.email,
						department: userData.department,
						role: role,
						storageQuota: userData.storageQuota || 10737418240,
						usedStorage: userData.usedStorage || 0,
						status: userData.available === 0 ? 'inactive' : 'active'
					}
					
					context.commit('changeUserInfoObj', userInfo)
					if (userInfo.role) {
						context.commit('setUserRole', userInfo.role)
					}
				} else {
					context.commit('changeIsLogin', false)
				}
			}).catch(() => {
				context.commit('changeIsLogin', false)
			})
		},
		loginSuccess(context, userData) {
			context.commit('changeIsLogin', true)
			context.commit('changeUserInfoObj', userData)
			if (userData.role) {
				context.commit('setUserRole', userData.role)
			}
		},
		logout(context) {
			context.commit('clearUserState')
			localStorage.removeItem('token')
			localStorage.removeItem('userInfo')
		}
	}
}
