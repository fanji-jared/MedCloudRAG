import { checkUserLoginInfo } from '_r/user.js'
import { getPendingUpgradeCount } from '_r/admin.js'
import { USER_ROLES, ROLE_PERMISSIONS, ROLE_NAMES } from '@/data/user'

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
		permissions: [],
		pendingUpgradeCount: 0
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
		defaultRoute: (state) => {
			return ROLE_ROUTES[state.role] || '/login'
		},
		username: (state) => {
			return state.userInfoObj.username || state.userInfoObj.realName || ''
		},
		pendingUpgradeCount: (state) => state.pendingUpgradeCount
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
		setPendingUpgradeCount(state, count) {
			state.pendingUpgradeCount = count
		},
		clearUserState(state) {
			state.isLogin = false
			state.userInfoObj = {}
			state.role = null
			state.permissions = []
			state.pendingUpgradeCount = 0
		}
	},
	actions: {
		getUserInfo(context) {
			return checkUserLoginInfo().then((res) => {
				if (res.success || res.code === 200001 || res.code === 200) {
					const userData = res.data || res
					context.commit('changeIsLogin', true)
					
					let role = userData.role
					if (!role) {
						if (userData.username === 'admin' || userData.userName === 'admin' || userData.email?.includes('admin')) {
							role = 'admin'
						} else if (userData.department) {
							role = 'doctor'
						} else {
							role = 'patient'
						}
					}
					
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

					if (role === 'admin') {
						context.dispatch('fetchPendingUpgradeCount')
					}
				} else {
					context.commit('changeIsLogin', false)
				}
			}).catch(() => {
				context.commit('changeIsLogin', false)
			})
		},
		fetchPendingUpgradeCount(context) {
			if (context.state.role !== 'admin') return
			getPendingUpgradeCount().then(res => {
				if (res.success && res.data) {
					context.commit('setPendingUpgradeCount', res.data.count || 0)
				}
			}).catch(() => {})
		},
		loginSuccess(context, userData) {
			context.commit('changeIsLogin', true)
			context.commit('changeUserInfoObj', userData)
			if (userData.role) {
				context.commit('setUserRole', userData.role)
			}
			if (userData.role === 'admin') {
				context.dispatch('fetchPendingUpgradeCount')
			}
		},
		logout(context) {
			context.commit('clearUserState')
			localStorage.removeItem('token')
			localStorage.removeItem('userInfo')
		}
	}
}
