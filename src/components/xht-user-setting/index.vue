<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { useMessage } from '@/hooks/use-message'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user.store'

defineOptions({
  name: 'XhtUserSetting',
})
const router = useRouter()
const userStore = useUserStore()
const { userInfo } = storeToRefs(userStore)

/**
 * 退出登录
 */
const handleLogout = () => {
  // @ts-ignore
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(() => {
      userStore
        .clearUserInfo()
        .then(() => {
          router.push('/login')
          useMessage().success('退出登录成功')
        })
        .catch(() => {
          useMessage().error('退出登录失败')
        })
    })
    .catch(() => {})
}
</script>

<template>
  <div class="flex items-center gap-2">
    <el-avatar :src="userInfo?.userAvatar || 'https://picsum.photos/48/48'"></el-avatar>
    <span>{{ userInfo?.nickName }}({{ userInfo?.userName }})</span>
    <el-button link type="primary" @click="handleLogout">退出系统</el-button>
  </div>
</template>

<style scoped></style>
