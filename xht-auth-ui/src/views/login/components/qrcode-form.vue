<script lang="ts" setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { QrCodeStatusType } from '@/service/model/system/login.model'
import { useUserStore } from '@/stores/modules/user.store'
import { useRouter } from 'vue-router'
import { generateQrCode, queryQrCodeByID } from '@/service/api/QrCodeLogin'

defineOptions({
  name: 'QrCodeForm',
  inheritAttrs: false,
})
const router = useRouter()
const userStore = useUserStore()
const qrCodeId = ref<string>()
const qrCodeImage = ref<string>()
const qrStatus = ref<QrCodeStatusType>('expired')
// 轮询定时器句柄，用于登录成功或组件卸载时取消轮询
let pollTimer: ReturnType<typeof setTimeout> | undefined

/**
 * 取消二维码轮询定时器
 */
const stopPolling = () => {
  if (pollTimer !== undefined) {
    clearTimeout(pollTimer)
    pollTimer = undefined
  }
}

/**
 * 生成二维码
 */
const refreshQrCode = () => {
  if (qrStatus.value === 'expired') {
    generateQrCode().then((res) => {
      qrCodeId.value = res.data.qrCodeId
      qrCodeImage.value = res.data.imageData
      qrStatus.value = 'waiting'
      // 开始轮询获取二维码信息
      fetchQrCodeInfo(res.data.qrCodeId)
    })
  }
}

/**
 * 处理二维码登录成功：停止轮询、更新登录状态并跳转
 * @param targetUrl 后端返回的目标跳转地址
 */
const handleLoginSuccess = (targetUrl?: string) => {
  // 登录已确认，立即取消轮询，避免继续请求
  stopPolling()
  qrStatus.value = 'confirmed'
  userStore.changeLoginStatus(true)
  if (targetUrl) {
    window.location.href = targetUrl
  } else {
    router.push('/')
  }
}

/**
 * 根据二维码id轮询二维码信息
 * @param qrCodeId 二维码id
 */
const fetchQrCodeInfo = (qrCodeId: string) => {
  queryQrCodeByID(qrCodeId)
    .then((res) => {
      const { qrCodeStatus, targetUrl } = res.data
      // confirmed 为登录成功终态，后端已完成认证，前端停止轮询并跳转
      if (qrCodeStatus === 'confirmed') {
        handleLoginSuccess(targetUrl)
        return
      }
      qrStatus.value = qrCodeStatus
      if (qrCodeStatus === 'waiting' || qrCodeStatus === 'scanned') {
        // 每 3 秒轮询一次，避免请求过于频繁
        pollTimer = setTimeout(() => fetchQrCodeInfo(qrCodeId), 3000)
      }
    })
    .catch((err) => {
      qrStatus.value = err?.data?.qrCodeStatus || 'expired'
    })
}
onMounted(() => {
  qrStatus.value = 'expired'
  // refreshQrCode()
})
onUnmounted(() => {
  // 组件卸载时清理定时器，避免离开登录页后仍继续轮询
  stopPolling()
})
</script>

<template>
  <div class="box-border h-[260px] w-full flex flex-col items-center">
    <div class="relative h-[220px] w-[220px] flex-center overflow-hidden border border-[#cbd5e1] rounded-[14px] border-dashed bg-[#fafbfc]">
      <div v-if="qrCodeImage" class="relative h-[220px] w-[220px] cursor-pointer overflow-hidden rounded-[8px] p-[5px]">
        <img :src="qrCodeImage" alt="扫码登录" class="h-full w-full rounded-[8px] object-contain" />
        <div v-if="qrStatus !== 'waiting'" class="qr-overlay absolute inset-0 flex-center rounded-[10px]" @click="refreshQrCode">
          <div v-if="qrStatus === 'scanned'" class="text-center">
            <div class="m-[0_auto_10px] h-9 w-9 flex-center rounded-full bg-[#dbeafe] text-[20px] text-[#3b82f6] font-700">&#10003;</div>
            <p class="m-[0_0_4px] text-[13px] text-[#1e293b] font-600">已扫描</p>
            <span class="text-[12px] text-[#94a3b8]">请在手机上确认登录</span>
          </div>
          <div v-else-if="qrStatus === 'expired'" class="text-center">
            <div class="m-[0_auto_10px] h-9 w-9 flex-center rounded-full bg-[#fef2f2] text-[20px] text-[#ef4444] font-700">&#x2718;</div>
            <p class="m-[0_0_4px] text-[13px] text-[#1e293b] font-600">已过期</p>
            <span class="text-[12px] text-[#94a3b8]">点击刷新</span>
          </div>
        </div>
      </div>
      <div v-else class="qr-loading flex flex-col items-center gap-3 text-[13px] text-[#94a3b8]">
        <div class="qr-spinner" />
        <span>二维码生成中...</span>
      </div>
    </div>
    <p class="mt-6 text-center text-[12px] text-[#64748b]">
      <template v-if="qrStatus === 'waiting'">打开对应App，扫描二维码登录</template>
      <template v-else-if="qrStatus === 'scanned'">扫描成功，请在手机确认</template>
      <template v-else-if="qrStatus === 'confirmed'">登录成功，正在跳转...</template>
      <template v-else-if="qrStatus === 'expired'">二维码已过期，请点击刷新</template>
    </p>
  </div>
</template>

<style lang="scss" scoped>
/* 遮罩毛玻璃 + spinner 旋转动画：unocss 不便表达，保留原生 */
.qr-overlay {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(4px);
}

.qr-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #e2e8f0;
  border-top-color: #3b82f6;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
