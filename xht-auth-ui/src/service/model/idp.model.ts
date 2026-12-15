/**
 * 用户信息响应模型
 */
export interface UserResponse {
  /**
   * 用户ID
   */
  userId: ModeIdType
  /**
   * 用户类型
   */
  userType: number
  /**
   * 用户名
   */
  username: string
  /**
   * 用户昵称
   */
  nickname: string
  /**
   * 手机号
   */
  userMobile: string
  /**
   * 用户邮箱
   */
  userEmail: string
  /**
   * 账号状态(1-正常,2-锁定,3-禁用,4-过期)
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
