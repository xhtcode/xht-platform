import request from '@/utils/request.ts'
import type { ApiResponse } from 'axios'
import type { IdpLoginLogQueryRequest, IdpLoginLogResponse } from '@/service/model/login.log.model.ts'

/**
 * 接口基础路径
 * 取值来自环境变量：开发/测试经 Vite 代理（/api），单 jar 部署为空串（同源直连）
 */
const baseURL = import.meta.env.VITE_BASE_API

enum Api {
  QUERY_PAGE = '/idp/login_log/page',
}

/**
 * 分页查询用户登录日志
 * @param query
 * @returns
 */
export const getUserLoginLog = (query: IdpLoginLogQueryRequest): Promise<ApiResponse<PageResponse<IdpLoginLogResponse>>> => {
  return request({
    url: Api.QUERY_PAGE,
    method: 'POST',
    baseURL,
    data: query,
  })
}
