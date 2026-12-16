/**
 * 账号密码登录参数类型
 */
export interface LoginPassWordFromModel {
  username: string // 账号
  password: string // 密码
  rememberMe: boolean // 记住我
  captchaKey: string // 验证码key
  captchaCode: string // 验证码
  agreement: boolean // 是否同意服务协议及隐私政策
}

/**
 * 登录手机号参数类型
 */
export interface LoginPhoneFromModel {
  phone: string // 手机号
  phoneCode: string // 验证码
  rememberMe: boolean // 记住我
  captchaKey?: string // 验证码key
  captchaCode: string // 验证码
  agreement: boolean // 是否同意服务协议及隐私政策
}

/**
 * 二维码状态类型
 * waiting: 等待用户扫码
 * scanned: 用户已扫码
 * confirmed: 用户授权成功
 * expired: 二维码已过期
 */
export type QrCodeStatusType = 'waiting' | 'scanned' | 'confirmed' | 'expired'

/**
 * oauth2 客户端授权范围
 */
export interface SysOauth2ClientScopeResponse {
  /** 授权范围ID */
  scopeId?: number
  /** 授权范围名称 */
  scopeName?: string
  /** 授权范围描述 */
  scopeDesc?: string
  /** 是否禁用 */
  disabled?: boolean
  /** 选择状态 */
  value?: boolean
}

/**
 * 授权确认信息 返回参数
 */
export interface Oauth2ConsentVO {
  /** 账号 */
  username?: string
  /** 客户端id */
  clientId?: string
  /** 客户端名称 */
  clientName?: string
  /** 状态参数 */
  state?: string
  /** 设备码授权流程中的用户码 */
  userCode?: string
  /** 授权范围 */
  scopes?: SysOauth2ClientScopeResponse[]
}
