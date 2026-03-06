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
	[USER_ROLES.ADMIN]: ['Admin', 'File', 'KnowledgeBase', 'Chat', 'UserProfile'],
	[USER_ROLES.DOCTOR]: ['File', 'KnowledgeBase', 'Chat', 'UserProfile'],
	[USER_ROLES.PATIENT]: ['File', 'Chat', 'UserProfile']
}

function checkRoutePermission(role, routeName) {
	if (!role) return true
	if (role === USER_ROLES.ADMIN) return true
	const allowedRoutes = ROLE_ALLOWED_ROUTES[role] || []
	return allowedRoutes.includes(routeName)
}

router.beforeEach((to, from, next) => {
	if (to.matched.some((m) => m.meta.requireAuth)) {
		if (process.env.NODE_ENV === 'development') {
			const savedUser = localStorage.getItem('userInfo')
			if (savedUser) {
				try {
					const userData = JSON.parse(savedUser)
					store.dispatch('loginSuccess', userData)
				} catch (e) {
					console.error('Parse user info error:', e)
				}
			}
			next()
		} else {
			store.dispatch('getUserInfo').then(() => {
				if (!store.getters.isLogin) {
					next({
						path: '/login',
						query: { Rurl: to.fullPath }
					})
				} else {
					const role = store.getters.role
					if (!checkRoutePermission(role, to.name)) {
						const homeRoute = ROLE_HOME_ROUTES[role] || '/'
						next(homeRoute)
					} else {
						next()
					}
				}
			})
		}
	} else {
		next()
		store.dispatch('getUserInfo')
	}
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
})
