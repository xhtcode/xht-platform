/**
 * 验证码返回类型
 */
export interface CaptchaResponseType {
  key: string
  code: string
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
 * 发送短信参数类型
 */
export interface SendSmsRequestType {
  phone: string // 手机号
  captchaKey: string // 图形验证码key
  captchaCode: string // 图形验证码
}
