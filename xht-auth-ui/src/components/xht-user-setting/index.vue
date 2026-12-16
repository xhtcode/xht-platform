<script setup lang="ts">
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useMessage } from '@/hooks/use-message'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user.store'

defineOptions({
  name: 'XhtUserSetting',
})
const router = useRouter()
const userStore = useUserStore()
const { userInfo, avatarUrl } = storeToRefs(userStore)

/**
 * 展示名称：昵称为空时回退用户账号
 */
const displayName = computed<string>(() => userInfo.value?.nickName || userInfo.value?.username || '未登录')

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
    <!-- 头像加载失败时展示昵称首字，避免出现裂图 -->
    <el-avatar :src="avatarUrl">{{ displayName.slice(0, 1) }}</el-avatar>
    <span>{{ userInfo?.username && displayName !== userInfo.username ? `${displayName}(${userInfo.username})` : displayName }}</span>
    <el-button link type="primary" @click="handleLogout">退出系统</el-button>
  </div>
</template>

<style lang="scss" scoped></style>
