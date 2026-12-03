<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import PasswordLogin from '@/views/login/components/password-form.vue'
import SmsLogin from '@/views/login/components/phone-form.vue'
import QrCodeLogin from '@/views/login/components/qrcode-form.vue'
import { useMessage } from '@/hooks/use-message'
import logoSrc from '@/assets/svg/logo.svg'

defineOptions({
  name: 'LoginNew',
})

// ========== 状态定义 ==========
// 当前激活的登录方式
type LoginType = 'password' | 'phone' | 'qrcode' | 'wechat' | 'qq' | 'dinging'

// 登录方式对应的卡片标题
const loginTypeTitleMap: Record<LoginType, string> = {
  password: '账号密码登录',
  phone: '手机验证码登录',
  qrcode: '扫码登录',
  wechat: '微信登录',
  qq: 'QQ登录',
  dinging: '钉钉登录',
}

// 其他登录方式图标配置
const otherLoginMethods = [
  { type: 'password', icon: 'i-login-password', label: '密码登录' },
  { type: 'phone', icon: 'i-login-phone', label: '短信登录' },
  { type: 'qrcode', icon: 'i-login-sm', label: '扫码登录' },
  { type: 'wechat', icon: 'i-login-wechat', label: '微信登录' },
  { type: 'qq', icon: 'i-login-qq', label: 'QQ登录' },
  { type: 'dinging', icon: 'i-login-ding-ding', label: '钉钉登录' },
] as const

// 当前激活的登录方式
const activeLoginType = ref<LoginType>('password')

// 服务协议勾选状态
const agreement = ref(false)

const router = useRouter()

// UI状态
const loading = ref(false)

/**
 * 切换登录方式
 * @param type 登录方式
 */
const handleChangeLoginType = (type: LoginType) => {
  if (type === 'password' || type === 'phone' || type === 'qrcode') {
    activeLoginType.value = type
  } else {
    useMessage().error(`暂不支持\`${type}\`第三方登录`)
  }
}

/**
 * 跳转注册页
 */
const goRegister = () => {
  router.push('/sso/register')
}
</script>

<template>
  <div class="login-page select-none">
    <!-- 背景装饰 -->
    <div class="deco-circle deco-circle-1" />
    <div class="deco-circle deco-circle-2" />

    <!-- 顶部品牌栏 -->
    <header class="brand-header flex-y-center">
      <el-image :src="logoSrc" alt="系统Logo" class="brand-logo" />
      <span class="brand-name">小糊涂统一身份认证</span>
    </header>

    <!-- 登录卡片 -->
    <div class="login-card-wrapper">
      <div class="login-card">
        <!-- 动态标题 -->
        <h2 class="card-title">{{ loginTypeTitleMap[activeLoginType] }}</h2>

        <!-- 登录面板区域 -->
        <Transition name="panel-fade" mode="out-in">
          <PasswordLogin v-if="activeLoginType === 'password'" v-model:agreement="agreement" :loading="loading" />
          <SmsLogin v-else-if="activeLoginType === 'phone'" v-model:agreement="agreement" :loading="loading" />
          <QrCodeLogin v-else-if="activeLoginType === 'qrcode'" :loading="loading" />
        </Transition>

        <!-- 服务协议勾选（扫码登录由后端授权页确认，无需勾选） -->
        <div v-if="activeLoginType !== 'qrcode'" class="agreement-row">
          <el-checkbox v-model="agreement" size="small">
            <span class="agreement-text">已阅读并同意</span>
            <el-link class="agreement-link" type="primary" :underline="false">《服务协议》</el-link>
            <span class="agreement-text">和</span>
            <el-link class="agreement-link" type="primary" :underline="false">《隐私政策》</el-link>
          </el-checkbox>
        </div>

        <!-- 其他登录方式 -->
        <el-divider border-style="solid" class="other-divider">
          <span class="divider-text">其他登录方式</span>
        </el-divider>
        <div class="other-methods">
          <div
            v-for="method in otherLoginMethods"
            :key="method.type"
            class="method-item"
            :class="{ active: activeLoginType === method.type }"
            @click="handleChangeLoginType(method.type)"
          >
            <div class="method-icon-wrap flex-center">
              <div class="method-icon" :class="method.icon" />
            </div>
            <span class="method-label">{{ method.label }}</span>
          </div>
        </div>
      </div>

      <!-- 注册入口 -->
      <p class="register-row">
        <span class="register-text">还没有账号？</span>
        <el-link class="register-link" type="primary" :underline="false" @click="goRegister">立即注册</el-link>
      </p>
    </div>
  </div>
</template>

<style lang="scss" scoped>
/* ========== 页面整体：浅蓝渐变背景（参考腾讯统一身份） ========== */
.login-page {
  /* 局部覆盖 Element Plus 主色为腾讯蓝，仅作用于登录页 */
  --el-color-primary: #0052d9;
  --el-color-primary-dark-2: #0042ae;
  --el-color-primary-light-3: #4d81e1;
  --el-color-primary-light-5: #80aaec;
  --el-color-primary-light-7: #b3cef2;
  --el-color-primary-light-8: #ccdef5;
  --el-color-primary-light-9: #e5effa;
  --el-border-radius-base: 6px;

  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  overflow: hidden;
  background: linear-gradient(160deg, #eef4fd 0%, #dbe7f8 45%, #c2d6f2 100%);
}

/* 背景装饰圆 */
.deco-circle {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;

  &.deco-circle-1 {
    width: 420px;
    height: 420px;
    top: -140px;
    right: -100px;
    background: radial-gradient(circle, rgba(0, 82, 217, 0.08) 0%, transparent 70%);
  }

  &.deco-circle-2 {
    width: 520px;
    height: 520px;
    bottom: -200px;
    left: -160px;
    background: radial-gradient(circle, rgba(0, 82, 217, 0.07) 0%, transparent 70%);
  }
}

/* ========== 顶部品牌栏 ========== */
.brand-header {
  position: absolute;
  top: 24px;
  left: 32px;
  gap: 10px;

  .brand-logo {
    width: 34px;
    height: 34px;
  }

  .brand-name {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    letter-spacing: 0.5px;
  }
}

/* ========== 登录卡片区域 ========== */
.login-card-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 430px;
  padding: 0 16px;
}

.login-card {
  padding: 36px 40px 28px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 12px 48px rgba(31, 67, 138, 0.1);
}

.card-title {
  margin: 0 0 26px;
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  text-align: center;
}

/* ========== 服务协议 ========== */
.agreement-row {
  display: flex;
  justify-content: center;
  margin-top: 4px;

  .agreement-text {
    font-size: 12px;
    color: #8a94a6;
  }

  .agreement-link {
    font-size: 12px;
    vertical-align: baseline;
  }

  :deep(.el-checkbox__label) {
    display: inline;
    line-height: normal;
    padding-left: 6px;
  }
}

/* ========== 其他登录方式 ========== */
.other-divider {
  margin: 22px 0 18px;

  .divider-text {
    font-size: 12px;
    color: #a0a8b8;
  }
}

.other-methods {
  display: flex;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;

  .method-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
    cursor: pointer;

    .method-icon-wrap {
      width: 38px;
      height: 38px;
      border-radius: 50%;
      background: #f2f5fa;
      transition: all 0.25s ease;
    }

    .method-icon {
      width: 22px;
      height: 22px;
      color: #5c667e;
      transition: color 0.25s ease;
    }

    .method-label {
      font-size: 11px;
      color: #8a94a6;
      transition: color 0.25s ease;
    }

    &:hover {
      .method-icon-wrap {
        background: var(--el-color-primary-light-8);
        transform: translateY(-2px);
      }

      .method-icon,
      .method-label {
        color: var(--el-color-primary);
      }
    }

    &.active {
      .method-icon-wrap {
        background: var(--el-color-primary);
        box-shadow: 0 6px 16px rgba(0, 82, 217, 0.3);
      }

      .method-icon {
        color: #ffffff;
      }

      .method-label {
        color: var(--el-color-primary);
        font-weight: 500;
      }
    }
  }
}

/* ========== 注册入口 ========== */
.register-row {
  margin: 20px 0 0;
  text-align: center;
  font-size: 14px;

  .register-text {
    color: #8a94a6;
  }
}

/* ========== 响应式 ========== */
@media (max-width: 480px) {
  .login-card {
    padding: 28px 20px 22px;
  }
}
</style>
