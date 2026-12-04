<script setup lang="ts">
import logImage from '@/assets/svg/logo.svg'
import { useRouter } from 'vue-router'

const router = useRouter()
const pushUrl = (path: string) => {
  router.push(path)
}
</script>

<template>
  <el-container class="xht-layout">
    <el-header class="xht-header">
      <div class="flex cursor-pointer items-center pl-5" @click="pushUrl('/')">
        <el-image :src="logImage" alt="" fit="fill" class="h-28px w-28px" :scale="1" />
        <h3>小糊涂统一身份认证</h3>
      </div>
      <!--   顶部导航菜单   -->
      <div class="flex flex-1 items-center justify-start pl-10">
        <xht-header-menu />
      </div>
      <!--   个人设置   -->
      <div class="flex items-center pr-5">
        <xht-user-setting />
      </div>
    </el-header>
    <el-container class="h-full w-full overflow-hidden">
      <el-main class="flex-[1] p-4!">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
