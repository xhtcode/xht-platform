<script lang="ts" setup>
import { reactive, computed, useTemplateRef } from 'vue'
import type { FormInstance } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import CaptchaImg from '@/views/login/components/captcha-img.vue'
import type { LoginPassWordFromModel } from '@/service/model/system/login.model'
import { loginPassWordFromRules } from '@/views/login/login.data'
import { useRoute, useRouter } from 'vue-router'
import { ssoPassWordLogin } from '@/service/api/auth.api'
import { useUserStore } from '@/stores/modules/user.store'
import { useMessage } from '@/hooks/use-message'
import { confirmAgreement } from '@/views/login/agreement'

defineOptions({ name: 'PasswordForm', inheritAttrs: false })

const loading = defineModel<boolean>('loading', {
  required: true,
  default: false,
})

// 服务协议勾选状态（由登录卡片统一维护）
const agreement = defineModel<boolean>('agreement', {
  required: true,
  default: false,
})

const formData = reactive<LoginPassWordFromModel>({
  username: 'admin',
  password: '123456',
  rememberMe: false,
  captchaKey: '',
  captchaCode: '',
  agreement: false,
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const targetUrl = computed<any>(() => route.query.target)
const ruleFormRef = useTemplateRef<FormInstance>('ruleFormRef')
const captchaRef = useTemplateRef('captchaRef')

/**
 * 提交密码登录表单
 *
 * 功能说明：
 * 1. 验证表单数据的合法性
 * 2. 校验服务协议：未勾选时弹出协议确认弹窗，同意后视为勾选并继续
 * 3. 调用SSO密码登录接口进行用户认证
 * 4. 登录成功后更新用户登录状态并跳转到目标页面
 * 5. 登录失败时刷新验证码以便用户重新输入
 * @returns {void} 该函数无返回值
 */
const submitPasswordForm = () => {
  ruleFormRef.value?.validate((valid: boolean) => {
    if (!valid) {
      useMessage().error('校验未通过！')
      return
    }
    // 表单校验通过后再校验服务协议，未勾选时弹窗确认
    if (!agreement.value) {
      confirmAgreement().then((agreed) => {
        if (!agreed) {
          return
        }
        agreement.value = true
        // defineModel 的赋值是异步回传父组件，立即读取仍为旧值，这里显式传入已同意
        doSubmitPasswordForm(true)
      })
      return
    }
    doSubmitPasswordForm()
  })
}

/**
 * 协议校验通过后执行的密码登录提交
 */
const doSubmitPasswordForm = (agreed: boolean = agreement.value) => {
  // 协议勾选状态随登录请求提交，供后端二次校验
  formData.agreement = agreed
  loading.value = true
  ssoPassWordLogin(formData)
    .then((res: any) => {
      userStore.changeLoginStatus(true)
      // 优先使用后端从 RequestCache 还原的授权请求地址，其次使用显式 target 参数
      const redirectUrl = res.data?.targetUrl || targetUrl.value
      if (redirectUrl) {
        window.location.href = redirectUrl
      } else {
        router.push('/')
      }
    })
    .catch((_) => {
      captchaRef.value?.refreshCaptcha()
    })
    .finally(() => {
      loading.value = false
    })
}
</script>

<template>
  <el-form ref="ruleFormRef" :model="formData" :rules="loginPassWordFromRules" label-position="top" size="large">
    <el-form-item prop="username">
      <el-input v-model="formData.username" placeholder="请输入用户账号" :prefix-icon="User" autocomplete="username" />
    </el-form-item>
    <el-form-item prop="password">
      <el-input
        v-model="formData.password"
        placeholder="请输入用户密码"
        :prefix-icon="Lock"
        type="password"
        show-password
        autocomplete="current-password"
      />
    </el-form-item>
    <el-form-item prop="captchaCode">
      <captcha-img v-model:captcha-key="formData.captchaKey" v-model:captcha-code="formData.captchaCode" ref="captchaRef" />
    </el-form-item>
    <div class="mb-[14px] flex items-center justify-between">
      <el-checkbox v-model="formData.rememberMe" size="default">记住我</el-checkbox>
      <el-link class="text-[13px]" :underline="false">忘记密码？</el-link>
    </div>
    <el-button
      type="primary"
      class="mt-[2px]! h-[44px]! w-full! rounded-[6px]! text-[15px]! font-500! tracking-[6px]!"
      :loading="loading"
      @click="submitPasswordForm"
    >
      登 录
    </el-button>
  </el-form>
</template>

<style scoped lang="scss">
/* 深度穿透：调整 Element Plus 表单项间距，unocss 无法表达 */
:deep(.el-form-item--large) {
  margin-bottom: 18px !important;
}
</style>
