import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

const router = new Router({
	mode: 'history',
	base: process.env.BASE_URL,
	routes: [
		{
			path: '/login',
			name: 'Login',
			component: () => import(/* webpackChunkName: "login" */ '_v/Login.vue'),
			meta: { title: '登录' }
		},
		{
			path: '/register',
			name: 'Register',
			component: () =>
				import(/* webpackChunkName: "register" */ '_v/Register.vue'),
			meta: { title: '注册' }
		},
		{
			path: '/',
			name: 'File',
			component: () => import(/* webpackChunkName: "file" */ '_v/File.vue'),
			meta: {
				requireAuth: true, //  当前路由是否需要登录才可进入
				title: '网盘',
				content: {
					description: '图片 文档 视频 音乐 其他 回收站 我的分享'
				}
			}
		},
		{
			path: '/onlyoffice',
			name: 'Onlyoffice',
			meta: {
				title: '在线编辑预览',
				content: {
					description: 'onlyoffice 文档在线编辑预览，支持 Word Excel PowerPoint'
				}
			},
			component: () =>
				import(/* webpackChunkName: "onlyOffice" */ '_v/OnlyOffice.vue')
		},
		{
			path: '/share/:shareBatchNum',
			name: 'Share',
			component: () => import(/* webpackChunkName: "share" */ '_v/Share.vue'),
			meta: {
				title: '分享',
				content: {
					description: '查看他人分享'
				}
			},
			props: true
		},
		{
			path: '/notice',
			name: 'Notice',
			component: () =>
				import(/* webpackChunkName: "noticeList" */ '_v/notice/NoticeList.vue'),
			meta: {
				title: '公告',
				content: {
					description: '公告列表'
				}
			}
		},
		{
			path: '/notice/:noticeId',
			name: 'NoticeDetail',
			component: () =>
				import(
					/* webpackChunkName: "noticeDetail" */ '_v/notice/NoticeDetail.vue'
				),
			meta: {
				title: '公告详情',
				content: {
					description: '公告详情'
				}
			}
		},
		{
			path: '/knowledge-base',
			name: 'KnowledgeBase',
			component: () =>
				import(/* webpackChunkName: "knowledgeBase" */ '_v/KnowledgeBase.vue'),
			meta: {
				requireAuth: true,
				title: '知识库管理',
				content: {
					description: '管理医学知识库，为智能问答提供知识支持'
				}
			}
		},
		{
			path: '/chat',
			name: 'Chat',
			component: () =>
				import(/* webpackChunkName: "chat" */ '_v/Chat.vue'),
			meta: {
				requireAuth: true,
				title: '智能问答',
				content: {
					description: '基于 RAG 技术的医学知识库智能问答'
				}
			}
		},
		{
			path: '/admin',
			name: 'Admin',
			component: () =>
				import(/* webpackChunkName: "admin" */ '_v/Admin.vue'),
			meta: {
				requireAuth: true,
				title: '系统管理',
				content: {
					description: '用户管理、系统监控、操作日志、系统配置'
				}
			},
			children: [
				{
					path: 'users',
					name: 'AdminUsers',
					component: () =>
						import(/* webpackChunkName: "admin-users" */ '_v/admin/UserManage.vue'),
					meta: {
						requireAuth: true,
						title: '用户管理',
						content: {
							description: '管理用户账号、角色、权限'
						}
					}
				},
				{
					path: 'knowledge',
					name: 'AdminKnowledge',
					component: () =>
						import(/* webpackChunkName: "admin-knowledge" */ '_v/KnowledgeBase.vue'),
					meta: {
						requireAuth: true,
						title: '知识库管理',
						content: {
							description: '管理医学知识库，为智能问答提供知识支持'
						}
					}
				},
				{
					path: 'monitor',
					name: 'AdminMonitor',
					component: () =>
						import(/* webpackChunkName: "admin-monitor" */ '_v/admin/SystemMonitor.vue'),
					meta: {
						requireAuth: true,
						title: '系统监控',
						content: {
							description: '监控系统资源使用情况'
						}
					}
				},
				{
					path: 'logs',
					name: 'AdminLogs',
					component: () =>
						import(/* webpackChunkName: "admin-logs" */ '_v/admin/OperationLog.vue'),
					meta: {
						requireAuth: true,
						title: '操作日志',
						content: {
							description: '查看用户操作日志'
						}
					}
				}
			]
		},
		{
			path: '/profile',
			name: 'UserProfile',
			component: () =>
				import(/* webpackChunkName: "userProfile" */ '_v/UserProfile.vue'),
			meta: {
				requireAuth: true,
				title: '个人中心',
				content: {
					description: '管理个人信息、存储空间、安全设置'
				}
			}
		},
		{
			path: '/model-config',
			name: 'ModelConfig',
			component: () =>
				import(/* webpackChunkName: "modelConfig" */ '_v/ModelConfig.vue'),
			meta: {
				requireAuth: true,
				title: '模型配置',
				content: {
					description: '配置大语言模型和嵌入模型'
				}
			}
		},
		{
			path: '*',
			name: 'Error_404',
			component: () =>
				import(/* webpackChunkName: "error_404" */ '_v/ErrorPage/404.vue'),
			meta: { title: '链接不存在' }
		}
	]
})

// 全局前置路由守卫
router.beforeEach((to, from, next) => {
	// 设置页面标题
	if (to.meta.title) {
		document.title = `${to.meta.title} - ${process.env.VUE_APP_TITLE || '智能医疗网盘'}`
	}
	
	// 检查是否需要登录
	if (to.meta.requireAuth) {
		const token = localStorage.getItem('token')
		const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
		
		if (!token || !userInfo.username) {
			// 未登录，跳转到登录页
			next({
				path: '/login',
				query: { redirect: to.fullPath }
			})
			return
		}
		
		// 检查角色权限
		if (to.path.startsWith('/admin') && userInfo.role !== 'admin') {
			// 非管理员尝试访问管理员页面
			next({ path: '/404' })
			return
		}
		
		// 检查是否已登录，如果已登录则直接访问
		next()
	} else {
		// 不需要登录的页面（如登录页、注册页）
		// 如果已登录，则重定向到对应角色的默认页面
		const token = localStorage.getItem('token')
		const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
		
		if (token && userInfo.username) {
			if (to.path === '/login' || to.path === '/register') {
				// 已登录用户访问登录/注册页，重定向到对应角色页面
				const role = userInfo.role
				switch (role) {
					case 'admin':
						next({ path: '/admin' })
						break
					case 'doctor':
						next({ path: '/' })
						break
					case 'patient':
					default:
						next({ path: '/' })
						break
				}
				return
			}
		}
		next()
	}
})

const originalPush = Router.prototype.push
Router.prototype.push = function push(location) {
	return originalPush.call(this, location).catch((err) => err)
}

export default router
