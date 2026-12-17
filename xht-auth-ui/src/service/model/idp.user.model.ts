/**
 * 用户信息响应模型（对应后端认证域 BasicUserDetails）
 */
export interface UserResponse {
  /**
   * 用户ID
   */
  userId: ModeIdType
  /**
   * 用户类型（1-管理员用户 2-商家用户 3-普通用户）
   */
  userType: number
  /**
   * 用户名
   */
  username: string
  /**
   * 用户昵称
   */
  nickName: string
  /**
   * 手机号
   */
  userMobile: string
  /**
   * 用户邮箱
   */
  userEmail: string
  /**
   * 账号状态(0-正常,1-未激活,2-禁用,3-锁定,4-过期)
   */
  userStatus: number
  /**
   * 身份证号
   */
  idCard: string
  /**
   * 真实姓名
   */
  realName: string
  /**
   * 账号来源
   */
  dataSource: string
  /**
   * 头像地址
   */
  userAvatar: string
}

/**
 * 登录日志查询参数类型
 */
export interface IdpLoginLogQueryRequest extends PageQueryRequest {}

/**
 * 登录日志返回类型
 */
export interface IdpLoginLogResponse extends MetaResponse {
  /**
   * 主键ID
   * */
  id?: ModeIdType
  /**
   * 链路追踪ID
   * */
  traceId?: string
  /**
   * 应用名称（中文名称）
   * */
  appName?: string
  /**
   * 登录状态：0-失败 1-成功 2-登出
   * */
  loginStatus?: 0 | 1 | 2
  /**
   * 登录账号
   * */
  userName?: string
  /**
   * 登录类型：password-密码登录 phone-手机号登录
   * */
  loginType?: string
  /**
   * 客户端IP
   * */
  clientIp?: string
  /**
   * 登录IP地址
   * */
  loginIp?: string
  /**
   * 登录IP归属地（城市/运营商）
   * */
  loginIpRegion?: string
  /**
   * 浏览器/客户端标识
   * */
  userAgent?: string
  /**
   * 操作系统
   * */
  os?: string
  /**
   * 浏览器
   * */
  browser?: string
  /**
   * 登录令牌Token
   * */
  tokenValue?: string
  /**
   * 登录时间
   * */
  loginTime?: string
  /**
   * 登录结果信息（失败原因）
   * */
  resultMsg?: string
}

/**
 * 授权信息响应信息
 */
export interface IdpAuthorizationConsentResponse extends MetaResponse {
  id: ModeIdType
  /**
   * 客户端id
   * */
  registeredClientId: string
  /**
   * 客户端名称
   */
  registeredClientName: string
  /**
   * 权限名称
   */
  principalName: string
  /**
   * 授权信息
   */
  authorities: string[]
}
