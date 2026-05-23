import axios from 'axios'
import globalConfig from '@/config/index.js'
import common from '@/libs/globalFunction/common.js'
import router from '@/router/router'
import store from '@/store/index.js'
import { Message } from 'element-ui'

let isRedirecting = false

axios.defaults.timeout = 10000 * 5

axios.defaults.baseURL = globalConfig.baseContext

axios.defaults.headers.post['Content-Type'] =
	'application/json'

axios.defaults.withCredentials = true

axios.interceptors.request.use(
	(config) => {
		let token = localStorage.getItem('token')
		if (!token) {
			token = common.getCookies(globalConfig.tokenKeyName)
		}
		if (token && token !== 'undefined' && token !== 'null') {
			config.headers['token'] = token
		}
		return config
	},
	(error) => {
		console.log(error)
		return Promise.reject(error)
	}
)

axios.interceptors.response.use(
	(response) => {
		if (response.status === 200) {
			return Promise.resolve(response)
		}
	},
	(error) => {
		if (error.response && error.response.status) {
			console.log(error.response)
			switch (error.response.status) {
				case 404:
					Message.warning('接口不存在，请刷新重试或联系管理员')
					break
				case 401:
					if (!isRedirecting) {
						const requestUrl = error.config ? error.config.url : ''
						const isCheckLoginRequest = requestUrl.includes('/user/checkuserlogininfo')
						const isPublicRequest = requestUrl.includes('/public')
						if ((isCheckLoginRequest || isPublicRequest) && localStorage.getItem('token')) {
							console.warn('Public or check request returned 401 but token exists, skipping redirect')
							return Promise.reject(error.response)
						}
						isRedirecting = true
						localStorage.removeItem('token')
						localStorage.removeItem('userInfo')
						store.dispatch('logout')
						Message.warning('登录已过期，请重新登录')
						router.push({
							path: '/login',
							query: { redirect: router.currentRoute.fullPath }
						})
						setTimeout(() => {
							isRedirecting = false
						}, 1000)
					}
					break
				case 500:
					Message.error('服务异常，请稍后刷新重试或联系管理员')
					break
				case 502:
					Message.error('服务异常，请稍后刷新重试或联系管理员')
					break
				default:
					Message.warning(error.response.data.message)
					return Promise.reject(error.response)
			}
		}
	}
)

/**
 * 封装 get方法 对应 GET 请求
 * @param {string} url 请求url
 * @param {object} params 查询参数
 * @returns {Promise}
 */
export function get(url, params) {
	return new Promise((resolve, reject) => {
		axios
			.get(url, {
				params: params
			})
			.then((res) => {
				resolve(res.data)
			})
			.catch((err) => {
				reject(err.data)
			})
	})
}
/**
 * 封装 post 方法，对应 POST 请求
 * @param {string} url 请求url
 * @param {object} data 请求体
 * @param {boolean | undefined} info 请求体是否为 FormData 格式
 * @returns {Promise}
 */
export function post(url, data = {}, info) {
	return new Promise((resolve, reject) => {
		let newData = data
		if (info) {
			//  转formData格式
			newData = new FormData()
			for (let i in data) {
				newData.append(i, data[i])
			}
		}
		axios
			.post(url, newData)
			.then((res) => {
				resolve(res.data)
			})
			.catch((err) => {
				reject(err.data)
			})
	})
}

/**
 * 封装 put 方法，对应 PUT 请求
 * @param {string} url 请求url
 * @param {object} params 请求体
 * @returns {Promise}
 */
export function put(url, params = {}) {
	return new Promise((resolve, reject) => {
		axios.put(url, params).then(
			(res) => {
				resolve(res.data)
			},
			(err) => {
				reject(err.data)
			}
		)
	})
}

/**
 * 封装 axiosDelete 方法，对应 DELETE 请求
 * @param {string} url 请求url
 * @param {object} params 请求体
 * @returns {Promise}
 */
export function axiosDelete(url, params = {}) {
	return new Promise((resolve, reject) => {
		axios
			.delete(url, params)
			.then((res) => {
				resolve(res.data)
			})
			.catch((err) => {
				reject(err.data)
			})
	})
}

/**
 * 封装 downloadFile 方法，以Blob方式下载文件（携带Token）
 * @param {string} url 请求url
 * @param {string} filename 保存的文件名
 * @returns {Promise}
 */
export function downloadFile(url, filename) {
	return new Promise((resolve, reject) => {
		axios
			.get(url, {
				responseType: 'blob',
				timeout: 300000
			})
			.then((res) => {
				const blob = new Blob([res.data])
				const link = document.createElement('a')
				link.href = URL.createObjectURL(blob)
				link.download = filename
				link.click()
				URL.revokeObjectURL(link.href)
				resolve()
			})
			.catch((err) => {
				reject(err)
			})
	})
}
