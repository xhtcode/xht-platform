import request from '@/utils/request.ts'
import type { ApiResponse } from 'axios'
import type { UserResponse } from '@/service/model/idp.model.ts'

/**
 * 接口基础路径
 */
const baseURL = import.meta.env.VITE_BASE_API

/**
 * IDP接口
 */
enum Api {
  IDP_USERINFO = '/idp/userinfo',
}

/**
 * 获取用户信息
 */
export const getIdpUserInfo = (): Promise<ApiResponse<UserResponse>> => {
  return request({
    method: 'get',
    baseURL: baseURL,
    url: Api.IDP_USERINFO,
  })
}
