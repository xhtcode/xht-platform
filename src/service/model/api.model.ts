/**
 * 验证码返回类型
 */
export interface CaptchaResponseType {
  key: string
  code: string
}

/**
 * 账号密码登录参数类型
 */
export interface LoginRequestType {
  username: string // 账号
  password: string // 密码
  rememberMe: boolean // 记住我
  captchaKey: string // 验证码key
  captchaCode: string // 验证码
}

/**
 * 注册参数类型
 */
export interface RegisterRequestType {
  username: string // 用户名
  password: string // 密码
  nickName: string // 昵称
}

/**
 * 短信登录参数类型
 */
export interface SmsLoginRequestType {
  phone: string // 手机号
  smsCode: string // 短信验证码
}

/**
 * 发送短信参数类型
 */
export interface SendSmsRequestType {
  phone: string // 手机号
  captchaKey: string // 图形验证码key
  captchaCode: string // 图形验证码
}

/**
 * token 用户信息
 */
export interface TokenUserInfoResponse {
  userType: string
  userName: string
  nickName: string
  userStatus: string | number
  userPhone: string
  userAvatar: string
  deptId: number
  deptName: string
  registerDate: string
}

/**
 * 登录日志返回类型
 */
export interface LoginLogResponseType {
  id: number // 主键ID
  userName: string // 登录账号
  loginType: string // 登录类型
  loginIp: string // 登录IP地址
  userAgent: string // 浏览器/客户端标识
  loginTime: string // 登录时间
  loginStatus: number // 登录状态：0-其他 1-正常 2-错误
  loginFailReason: string // 登录失败原因
}
