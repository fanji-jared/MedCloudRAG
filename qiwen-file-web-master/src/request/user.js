// 用户信息相关接口
import { get, post, put } from './http'

/**
 * 以登录接口为例
 * export const login = p => get('/user/login', p);
 *
 * login ---------- 接口名称
 * p -------------- 传参，若需要在url中拼接其他信息，传参可以改为(p, other)
 * get ------------ 接口调用的方法，来自 http.js 中封装好的四个axios方法 get/post/put/axiosDelete
 * '/user/login' -- 接口url，若需要在url中拼接其他信息：
 *                  首先需要在传参处改为(p, other1, other2)
 *                  然后将url改为`/user/${other1}/login/${other2}`
 * p -------------- 传递给 get/post/put/axiosDelete 中的查询参数/请求体
 *
 *
 *
 * 除此之外，POST 请求支持请求体格式为 FormData，那么就需要多传递一个参数，true，如下示例：
 * export const example = p => post('/test/example', p, true);
 */

// 用户登录
export const login = (p) => get('/user/login', p)
// 获取登录状态及用户信息
export const checkUserLoginInfo = (p) => get('/user/checkuserlogininfo', p)
// 用户注册
export const addUser = (p) => post('/user/register', p)
// 检查注册是否开放
export const checkRegistrationOpen = (p) => get('/user/registration-open', p)
// 获取微信订阅号认证状态
export const getWeChatAuthState = (p) => get('/user/checkWxAuth', p)
// 获取用户列表（管理员/医生可用）
export const getUserList = (p) => get('/user/list', p)
// 修改用户信息
export const updateProfile = (p) => put('/user/profile', p)
// 修改密码
export const changePassword = (p) => put('/user/password', p)
// 获取用户存储信息
export const getUserStorageInfo = (p) => get('/user/storage-info', p)
// 获取用户文件统计
export const getUserFileStats = (p) => get('/user/file-stats', p)
// 获取登录记录
export const getLoginHistory = (p) => get('/user/login-history', p)
// 登出系统
export const logoutSystem = (p) => post('/user/logout', p)
// 提交升级申请
export const submitUpgradeRequest = (p) => post('/user/upgrade-request', p)
// 检查是否有待处理的升级申请
export const checkPendingUpgrade = (p) => get('/user/upgrade-request/pending', p)
