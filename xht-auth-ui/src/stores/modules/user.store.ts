import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import pInIaPersistConfig from '@/stores/pinia-persist'
import type { TokenUserInfoResponse } from '@/service/model/api.model'
import { getTokenUserInfo, ssoLogout } from '@/service/api/auth.api'

/**
 * 文件资源基础地址（头像等静态资源由管理服务提供，需拼接后才能访问）
 */
const fileBaseUrl: string = import.meta.env.VITE_FILE_BASE_URL || ''

export const useUserStore = defineStore(
  'login',
  () => {
    /**
     * 登录状态
     */
    const loginStatus = ref<boolean>(false)

    /**
     * 用户信息
     */
    const userInfo = ref<TokenUserInfoResponse>()

    /**
     * 头像完整访问地址
     *
     * 后端返回的是相对路径（如 /img/user-avatar/xxx），需拼接文件资源服务地址；
     * 若已是完整 http(s) 地址则原样返回。
     */
    const avatarUrl = computed<string>(() => {
      const avatar = userInfo.value?.userAvatar
      if (!avatar) {
        return ''
      }
      return /^https?:\/\//i.test(avatar) ? avatar : `${fileBaseUrl}${avatar}`
    })

    /**
     * 修改登录状态
     *
     * @param status 登录状态
     */
    function changeLoginStatus(status: boolean) {
      loginStatus.value = status
    }

    /**
     * 获取用户信息
     */
    async function fetchUserInfo(): Promise<boolean> {
      return new Promise((resolve, reject) => {
        getTokenUserInfo()
          .then((res) => {
            userInfo.value = res.data
            resolve(true)
          })
          .catch(() => {
            reject(false)
          })
      })
    }

    /**
     * 退出登录
     */
    function clearUserInfo() {
      return new Promise((resolve, reject) => {
        ssoLogout()
          .then((res) => {
            loginStatus.value = false
            userInfo.value = undefined
            resolve(res)
          })
          .catch((err) => {
            reject(err)
          })
      })
    }

    return {
      loginStatus,
      userInfo,
      avatarUrl,
      changeLoginStatus,
      fetchUserInfo,
      clearUserInfo,
    }
  },
  {
    persist: pInIaPersistConfig('sso', ['loginStatus']),
  }
)
