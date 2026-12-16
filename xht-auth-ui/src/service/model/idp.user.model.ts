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
   * id
   * */
  id?: ModeIdType
  /**
   * 登录账号
   * */
  userName?: string
  /**
   * 登录类型：PASSWORD-密码登录 PHONE-手机号登录
   * */
  loginType?: string
  /**
   * 登录IP地址
   * */
  loginIp?: string
  /**
   * 浏览器/客户端标识
   * */
  userAgent?: string
  /**
   * 登录时间
   * */
  loginTime?: string
  /**
   * 登录状态：0-其他 1-正常 2-错误
   * */
  loginStatus?: 0 | 1 | 2
  /**
   * 登录失败原因
   * */
  loginFailReason?: string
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
