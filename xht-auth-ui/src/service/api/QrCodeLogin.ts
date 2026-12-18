import request from '@/utils/request'
import { ApiResponse } from 'axios'

/**
 * 生成二维码
 */
export function generateQrCode(): Promise<ApiResponse<Record<string, any>>> {
  return request({
    method: 'get',
    url: '/sso/qrCode/login/generate',
  })
}

/**
 * 获取二维码信息
 * @param qrCodeId 二维码id
 */
export function queryQrCodeByID(qrCodeId: string): Promise<ApiResponse<Record<string, any>>> {
  return request({
    method: 'POST',
    url: `/qrcode/query`,
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data: {
      qrCodeId: qrCodeId,
    },
  })
}
