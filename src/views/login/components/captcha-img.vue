<script setup lang="ts">
import { onMounted, ref, useAttrs } from 'vue'
import { generateCaptcha } from '@/service/api/auth.api'

defineOptions({
  name: 'CaptchaImg',
  inheritAttrs: false,
})
const attrs = useAttrs()
const captchaCode = defineModel<string>('captchaCode')
const captchaKey = defineModel<string>('captchaKey')
const captchaImage = ref<string>()
const captchaLoading = ref<boolean>(false)
/**
 * 获取验证码
 */
const refreshCaptcha = async () => {
  captchaLoading.value = true
  try {
    const res = await generateCaptcha(captchaKey.value)
    if (res.data) {
      captchaKey.value = res.data.key
      captchaImage.value = `data:image/png;base64,${res.data.code}`
    }
  } finally {
    captchaLoading.value = false
  }
}
onMounted(() => {
  refreshCaptcha()
})
defineExpose({
  refreshCaptcha,
})
</script>

<template>
  <div class="w-full flex items-center gap-3">
    <el-input v-model="captchaCode" placeholder="图形验证码" class="flex-1" v-bind="{ ...attrs }">
      <template #prefix>
        <div class="i-login-code h-1rem w-1rem color-[var(--color)]" />
      </template>
    </el-input>
    <div
      class="h-[40px] w-[120px] flex-center shrink-0 cursor-pointer overflow-hidden border border-[#e2e8f0] rounded-[6px] border-solid bg-[#f1f5f9] p-px transition-all duration-250 hover:border-[color:var(--el-text-color-disabled)]"
      v-loading="captchaLoading"
      @click="refreshCaptcha"
    >
      <el-image :src="captchaImage" alt="验证码" fit="fill" class="h-full w-full object-cover" />
    </div>
  </div>
</template>
