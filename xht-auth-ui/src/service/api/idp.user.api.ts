import request from '@/utils/request.ts'
import type { ApiResponse } from 'axios'
import { IdpAuthorizationConsentResponse, UserResponse } from '@/service/model/idp.user.model.ts'
import type { IdpLoginLogQueryRequest, IdpLoginLogResponse } from '@/service/model/idp.user.model.ts'

/**
 * 接口基础路径
 */
const baseURL = import.meta.env.VITE_BASE_API

/**
 * IDP接口
 */
enum Api {
  IDP_USERINFO = '/idp/user/current',
  IDP_LOGIN_LOG = '/idp/user/login_log',
  IDP_AUTHORIZATION_CURRENT = '/idp/authorization/current',
}

/**
 * 获取当前登录用户信息
 *
 * @returns 当前登录用户信息
 */
export const getCurrentUserInfo = (): Promise<ApiResponse<UserResponse>> => {
  return request({
    method: 'get',
    baseURL: baseURL,
    url: Api.IDP_USERINFO,
  })
}

/**
 * 获取当前登录用户 的登录日志
 * @param query 分页查询参数
 * @returns 登录日志分页信息
 */
export const getCurrentUserLoginLogs = (query: IdpLoginLogQueryRequest): Promise<ApiResponse<PageResponse<IdpLoginLogResponse>>> => {
  return request({
    url: Api.IDP_LOGIN_LOG,
    method: 'POST',
    baseURL,
    data: query,
  })
}

/**
 * 获取当前登录用户 的授权同意信息
 *
 * @returns 授权同意信息列表
 */
export const getCurrentAuthorizationConsent = (): Promise<ApiResponse<IdpAuthorizationConsentResponse[]>> => {
  return request({
    method: 'get',
    baseURL: baseURL,
    url: Api.IDP_AUTHORIZATION_CURRENT,
  })
}

/**
 * 取消当前登录用户对授权记录的授权
 *
 * @param id 授权记录id
 */
export const revokeCurrentAuthorizationConsent = (id: ModeIdType): Promise<ApiResponse<void>> => {
  return request({
    method: 'delete',
    baseURL: baseURL,
    url: `${Api.IDP_AUTHORIZATION_CURRENT}/${id}`,
  })
}
