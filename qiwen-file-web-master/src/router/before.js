import router from '@/router/router'
import store from '@/store/index.js'
import config from '@/config/index.js'
import { USER_ROLES } from '@/data/user'

const ROLE_HOME_ROUTES = {
	[USER_ROLES.ADMIN]: '/admin',
	[USER_ROLES.DOCTOR]: '/',
	[USER_ROLES.PATIENT]: '/'
}

const ROLE_ALLOWED_ROUTES = {
	[USER_ROLES.ADMIN]: ['Admin', 'File', 'KnowledgeBase', 'Chat', 'UserProfile', 'Onlyoffice', 'ModelConfig'],
	[USER_ROLES.DOCTOR]: ['File', 'KnowledgeBase', 'Chat', 'UserProfile', 'Onlyoffice', 'ModelConfig'],
	[USER_ROLES.PATIENT]: ['File', 'Chat', 'UserProfile', 'Onlyoffice']
}

function checkRoutePermission(role, routeName) {
	if (!role) return true
	if (role === USER_ROLES.ADMIN) return true
	const allowedRoutes = ROLE_ALLOWED_ROUTES[role] || []
	return allowedRoutes.includes(routeName)
}

let isRefreshing = false
let failedQueue = []

function processQueue(error) {
	failedQueue.forEach(prom => {
		if (error) {
			prom.reject(error)
		} else {
			prom.resolve()
		}
	})
	failedQueue = []
}

router.beforeEach((to, from, next) => {
	if (to.meta.title) {
		document.title =
			to.name === 'File'
				? `${config.siteName} - ${to.meta.title}`
				: `${to.meta.title} - ${config.siteName}`
	}
	if (to.meta.content) {
		let head = document.getElementsByTagName('head')
		let meta = document.createElement('meta')
		document
			.querySelector('meta[name="description"]')
			.setAttribute('content', to.meta.content.description)
		meta.content = to.meta.content
		head[0].appendChild(meta)
	}

	if (to.matched.some((m) => m.meta.requireAuth)) {
		const token = localStorage.getItem('token')
		const savedUser = localStorage.getItem('userInfo')

		if (!token || token === 'undefined' || token === 'null') {
			next({
				path: '/login',
				query: { redirect: to.fullPath }
			})
			return
		}

		if (!savedUser || savedUser === 'undefined') {
			next({
				path: '/login',
				query: { redirect: to.fullPath }
			})
			return
		}

		if (process.env.NODE_ENV === 'development') {
			try {
				const userData = JSON.parse(savedUser)
				if (!store.getters.isLogin) {
					store.dispatch('loginSuccess', userData)
				}
			} catch (e) {
				console.error('Parse user info error:', e)
			}
			const role = store.getters.role || (JSON.parse(savedUser) || {}).role
			if (!checkRoutePermission(role, to.name)) {
				const homeRoute = ROLE_HOME_ROUTES[role] || '/'
				next(homeRoute)
			} else {
				next()
			}
		} else {
			if (!store.getters.isLogin) {
				if (!isRefreshing) {
					isRefreshing = true
					store.dispatch('getUserInfo').then(() => {
						isRefreshing = false
						processQueue(null)
						const role = store.getters.role
						if (!checkRoutePermission(role, to.name)) {
							const homeRoute = ROLE_HOME_ROUTES[role] || '/'
							next(homeRoute)
						} else {
							next()
						}
					}).catch(() => {
						isRefreshing = false
						processQueue(new Error('getUserInfo failed'))
						localStorage.removeItem('token')
						localStorage.removeItem('userInfo')
						next({
							path: '/login',
							query: { redirect: to.fullPath }
						})
					})
				} else {
					failedQueue.push({
						resolve: () => {
							const role = store.getters.role
							if (!checkRoutePermission(role, to.name)) {
								const homeRoute = ROLE_HOME_ROUTES[role] || '/'
								next(homeRoute)
							} else {
								next()
							}
						},
						reject: () => {
							next({
								path: '/login',
								query: { redirect: to.fullPath }
							})
						}
					})
				}
			} else {
				const role = store.getters.role
				if (!checkRoutePermission(role, to.name)) {
					const homeRoute = ROLE_HOME_ROUTES[role] || '/'
					next(homeRoute)
				} else {
					next()
				}
			}
		}
	} else {
		const token = localStorage.getItem('token')
		const savedUser = localStorage.getItem('userInfo')
		if (token && savedUser && token !== 'undefined' && token !== 'null') {
			if (to.path === '/login' || to.path === '/register') {
				try {
					const userData = JSON.parse(savedUser)
					const role = userData.role || store.getters.role
					const homeRoute = ROLE_HOME_ROUTES[role] || '/'
					next(homeRoute)
					return
				} catch (e) {
					// ignore parse error, proceed normally
				}
			}
		}
		next()
	}
})
