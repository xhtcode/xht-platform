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
