import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import pInIaPersistConfig from '@/stores/pinia-persist'
import { ssoLogout } from '@/service/api/auth.api'
import { getCurrentUserInfo } from '@/service/api/idp.user.api.ts'
import type { UserResponse } from '@/service/model/idp.user.model.ts'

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
    const userInfo = ref<UserResponse>()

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
      return avatar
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
        getCurrentUserInfo()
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
