<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Document, Grid, Link, Lock, Monitor, Tickets, User } from '@element-plus/icons-vue'

defineOptions({
  name: 'XhtHeaderMenu',
})

const route = useRoute()

/**
 * 当前激活的菜单路径
 * 首页存在 /（布局入口）与 /applications（重定向后的实际路径）两种形态，统一归一化为 / 以高亮「我的应用」
 */
const activeMenu = computed(() => (route.path === '/applications' ? '/' : route.path))
</script>

<template>
  <el-menu class="xht-header-menu" mode="horizontal" router :default-active="activeMenu" :ellipsis="false">
    <el-menu-item index="/">
      <el-icon><Grid /></el-icon>
      <span>我的应用</span>
    </el-menu-item>
    <el-sub-menu index="personal-center">
      <template #title>
        <el-icon><User /></el-icon>
        <span>个人中心</span>
      </template>
      <el-menu-item index="/profile">
        <el-icon><Document /></el-icon>
        <span>我的资料</span>
      </el-menu-item>
      <el-menu-item index="/password">
        <el-icon><Lock /></el-icon>
        <span>密码修改</span>
      </el-menu-item>
      <el-menu-item index="/social">
        <el-icon><Link /></el-icon>
        <span>社交关联</span>
      </el-menu-item>
    </el-sub-menu>
    <el-sub-menu index="audit">
      <template #title>
        <el-icon><Monitor /></el-icon>
        <span>审计</span>
      </template>
      <el-menu-item index="/login-log">
        <el-icon><Tickets /></el-icon>
        <span>登录日志</span>
      </el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<style lang="scss" scoped></style>
