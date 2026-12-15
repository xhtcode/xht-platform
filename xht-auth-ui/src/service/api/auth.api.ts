import request from '@/utils/request'
import type { CaptchaResponseType, RegisterRequestType, SendSmsRequestType } from '@/service/model/api.model'
import type { LoginPassWordFromModel, LoginPhoneFromModel } from '@/service/model/system/login.model'
import type { ApiResponse } from 'axios'
import { UserResponse } from '@/service/model/idp.model.ts'

/**
 * 接口基础路径
 * 取值来自环境变量：开发/测试经 Vite 代理（/api），单 jar 部署为空串（同源直连）
 */
const baseURL = import.meta.env.VITE_BASE_API

enum Api {
  GENERATE_CAPTCHA = '/sso/login/captcha',
  SSO_LOGIN = '/sso/unLogin',
  OAUTH2_AUTHORIZE = '/oauth2/authorize',
  SSO_REGISTER = '/sso/register',
  SMS_SEND_CODE = '/sso/login/smsCode',
  SMS_LOGIN = '/sso/phoneLogin',
  TOKEN_USER_INFO = '/token/info',
  CONFIRM_ACCESS = '/consent/info',
}

/**
 * 获取验证码信息
 */
export const generateCaptcha = (captchaKey?: string | null | undefined): Promise<ApiResponse<CaptchaResponseType>> => {
  return request({
    method: 'post',
    url: Api.GENERATE_CAPTCHA,
    baseURL: baseURL,
    headers: {
      skipToken: true,
    },
    params: {
      captcha_key: captchaKey,
    },
  })
}

/**
 * 登录
 */
export const ssoPassWordLogin = (data: LoginPassWordFromModel) => {
  return request({
    method: 'post',
    url: Api.SSO_LOGIN,
    baseURL: baseURL,
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data,
  })
}

/**
 * 注册
 */
export const ssoRegister = (data: RegisterRequestType) => {
  return request({
    method: 'post',
    url: Api.SSO_REGISTER,
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data,
  })
}

/**
 * 发送短信验证码
 */
export const sendSmsCode = (data: SendSmsRequestType) => {
  return request({
    method: 'post',
    url: Api.SMS_SEND_CODE,
    headers: {
      skipToken: true,
    },
    params: {
      phone: data.phone,
      captcha_key: data.captchaKey,
      captcha_code: data.captchaCode,
    },
  })
}

/**
 * 短信登录
 */
export const ssoPhoneLogin = (data: LoginPhoneFromModel) => {
  return request({
    method: 'post',
    url: Api.SMS_LOGIN,
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data,
  })
}

/**
 * 退出登录 /sso/lout
 */
export const ssoLogout = () => {
  return request({
    method: 'post',
    url: '/sso/logout',
    baseURL: baseURL,
  })
}

/**
 * 获取授权确认信息
 */
export const findConsentByParameters = (data: any) => {
  return request({
    method: 'get',
    baseURL: baseURL,
    url: Api.CONFIRM_ACCESS,
    params: { ...data },
  })
}

/**
 * 获取用户信息
 */
export const getTokenUserInfo = (): Promise<ApiResponse<UserResponse>> => {
  return request({
    method: 'get',
    baseURL: baseURL,
    url: Api.TOKEN_USER_INFO,
  })
}

/**
 * 提交授权
 * @param data 授权参数
 */
export const submitOauth2Authorize = (data: FormData) => {
  return request({
    method: 'post',
    url: Api.OAUTH2_AUTHORIZE,
    baseURL: baseURL,
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    data,
  })
}
