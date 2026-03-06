import Cookies from 'js-cookie'
import config from '@/config/index.js'

function calculateFileSize(size, isInteger = false) {
  if (size === 0) return '0 B'
  if (!size) return '-'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB', 'PB']
  const i = Math.floor(Math.log(size) / Math.log(k))
  const val = size / Math.pow(k, i)
  return (isInteger ? val.toFixed(0) : val.toFixed(2)) + ' ' + sizes[i]
}

// 全局函数 - 公共操作相关
const commonFunction = {
	/**
	 * 计算文件大小
	 * @param {number} size 字节数
	 * @param {boolean} isInteger 是否返回整数
	 * @returns {string} 格式化后的大小
	 */
	calculateFileSize,
	/**
	 * 设置 Cookies
	 * @param {string} name 名称
	 * @param {string} value 值
	 * @param {object} others 域名、路径、有效期等，封装到对象中
	 */
	setCookies(name, value, others = null) {
		Cookies.set(name, value, { domain: config.domain, ...others })
	},
	/**
	 * 获取 Cookies
	 * @param {string} name 名称
	 * @param {object} others 域名、路径等，封装到对象中
	 * @returns {string} Cookies 值
	 */
	getCookies(name, others = null) {
		return Cookies.get(name, { domain: config.domain, ...others })
	},
	/**
	 * 移除 Cookies
	 * @param {string} name 名称
	 * @param {object} others 域名、路径等，封装到对象中
	 */
	removeCookies(name, others = null) {
		Cookies.remove(name, { domain: config.domain, ...others })
	}
}
export default commonFunction
