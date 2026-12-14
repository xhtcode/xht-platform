<script setup lang="ts">
import { useRouter } from 'vue-router'

defineOptions({
  name: 'NotFoundIndex',
})

const router = useRouter()

/**
 * 返回首页
 */
const backHome = () => {
  router.push('/')
}
</script>

<template>
  <div class="not-found-page">
    <el-result icon="error" title="404" sub-title="抱歉，你访问的页面不存在">
      <template #extra>
        <el-button type="primary" @click="backHome">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<style lang="scss" scoped>
.not-found-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
}
</style>
