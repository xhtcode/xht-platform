<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import PasswordLogin from '@/views/login/components/password-form.vue'
import PhoneLogin from '@/views/login/components/phone-form.vue'
import QrCodeLogin from '@/views/login/components/qrcode-form.vue'
import { useMessage } from '@/hooks/use-message'
import logoSrc from '@/assets/svg/logo.svg'

defineOptions({
  name: 'LoginNew',
})

// ========== 状态定义 ==========
// 第三方登录图标配置
const thirdPartyMethods = [
  { type: 'wechat', icon: 'i-login-wechat', label: '微信登录' },
  { type: 'qq', icon: 'i-login-qq', label: 'QQ登录' },
  { type: 'dinging', icon: 'i-login-ding-ding', label: '钉钉登录' },
] as const

// 右侧登录方式切换：账号密码 / 短信（手机号）
const loginTabs = [
  { key: 'password', label: '账号密码登录' },
  { key: 'phone', label: '短信登录' },
] as const
const activeTab = ref<'password' | 'phone'>('password')

// 服务协议勾选状态
const agreement = ref(false)

const router = useRouter()

// UI状态
const loading = ref(false)

/**
 * 点击第三方登录图标（功能预留，仅给出提示）
 * @param label 登录方式名称
 */
const handleLoginMethod = (label: string) => {
  useMessage().info(`${label}功能开发中`)
}

/**
 * 跳转注册页
 */
const goRegister = () => {
  router.push('/sso/register')
}
</script>

<template>
  <div class="login-page relative box-border min-h-screen flex flex-col select-none bg-white">
    <!-- 顶部品牌横幅（通栏吸顶，非卡片） -->
    <header class="brand-banner sticky top-0 z-5 box-border h-[52px] w-full flex items-center bg-white px-9">
      <div class="banner-inner w-full flex-y-center gap-3">
        <el-image :src="logoSrc" alt="系统Logo" class="h-[30px] w-[30px]" />
        <span class="text-[17px] text-[#1f2d3d] font-600 tracking-[0.5px]">小糊涂统一身份认证</span>
        <span class="banner-slogan ml-8 text-[13px] text-[color:var(--el-color-primary)] tracking-[1px]">安全 · 便捷 · 高效的一站式身份服务</span>
      </div>
    </header>

    <!-- 登录主体：左右分栏 -->
    <main class="login-main box-border min-h-[calc(100vh-52px)] w-full flex flex-1 items-center justify-center bg-white p-[40px_32px]">
      <div class="login-layout max-w-[860px] w-full flex items-stretch">
        <!-- ========== 左侧：二维码 + 第三方登录（大屏显示，小屏整块隐藏） ========== -->
        <aside class="left-panel box-border w-[320px] flex flex-none flex-col items-center justify-center gap-5 p-[20px_28px]">
          <div class="text-center">
            <h2 class="m-0 text-[22px] text-[#1f2d3d] font-600 tracking-[1px]">统一身份认证</h2>
          </div>

          <!-- 二维码常驻 -->
          <div class="w-full flex-center">
            <QrCodeLogin />
          </div>

          <!-- 第三方登录（大屏在左侧） -->
          <div class="third-party w-full">
            <div class="third-party-divider mb-4 flex items-center gap-3">
              <span class="whitespace-nowrap text-[12px] text-[#a0a8b8]">第三方登录</span>
            </div>
            <div class="flex-center gap-6">
              <div
                v-for="method in thirdPartyMethods"
                :key="method.type"
                class="third-party-item flex flex-col cursor-pointer items-center gap-1.5"
                :title="method.label"
                @click="handleLoginMethod(method.label)"
              >
                <div class="third-party-icon h-9 w-9 flex-center rounded-full bg-white text-[19px] text-[#8a94a6]"><div :class="method.icon" /></div>
                <span class="third-party-label text-[11px] text-[#a0a8b8]">{{ method.label }}</span>
              </div>
            </div>
          </div>
        </aside>

        <!-- 中间分隔线 -->
        <div class="layout-divider w-px self-stretch bg-[var(--el-color-primary-light-8)]" />

        <!-- ========== 右侧：欢迎语 + 登录方式切换 + 表单 + 协议 ========== -->
        <section class="right-panel box-border flex flex-1 flex-col p-[20px_40px]">
          <div class="mb-5 flex items-start justify-between">
            <h1 class="m-0 text-[28px] text-[#1f2d3d] font-700 tracking-[2px]">欢迎登录</h1>
            <el-link class="mt-1 text-[13px]" type="primary" :underline="false" @click="goRegister">去注册</el-link>
          </div>

          <!-- 登录方式切换：账号密码 / 短信登录 -->
          <div class="login-tabs mb-6 flex">
            <div
              v-for="tab in loginTabs"
              :key="tab.key"
              class="login-tab relative flex-1 cursor-pointer pb-3 text-center text-[15px] text-[#7c8a99]"
              :class="{ active: activeTab === tab.key }"
              @click="activeTab = tab.key"
            >
              {{ tab.label }}
            </div>
          </div>

          <!-- 表单区：按登录方式切换渲染，随面板高度垂直分布 -->
          <div class="form-area flex flex-1 flex-col justify-center">
            <PasswordLogin v-if="activeTab === 'password'" v-model:agreement="agreement" v-model:loading="loading" />
            <PhoneLogin v-else v-model:agreement="agreement" v-model:loading="loading" />

            <!-- 服务协议勾选 -->
            <div class="agreement-row mt-[2px] flex-center">
              <el-checkbox v-model="agreement" size="small">
                <span class="agreement-text text-[12px] text-[#8a94a6]">已阅读并同意</span>
                <el-link class="agreement-link align-baseline text-[12px]" type="primary" :underline="false">《服务协议》</el-link>
                <span class="agreement-text text-[12px] text-[#8a94a6]">和</span>
                <el-link class="agreement-link align-baseline text-[12px]" type="primary" :underline="false">《隐私政策》</el-link>
              </el-checkbox>
            </div>

            <!-- 第三方登录（仅小屏：登录按钮下方显示；大屏隐藏，用左侧那份） -->
            <div class="third-party third-party-in-form mt-7 hidden w-full">
              <div class="third-party-divider mb-4 flex items-center gap-3">
                <span class="whitespace-nowrap text-[12px] text-[#a0a8b8]">第三方登录</span>
              </div>
              <div class="flex-center gap-6">
                <div
                  v-for="method in thirdPartyMethods"
                  :key="method.type"
                  class="third-party-item flex flex-col cursor-pointer items-center gap-1.5"
                  :title="method.label"
                  @click="handleLoginMethod(method.label)"
                >
                  <div class="third-party-icon h-9 w-9 flex-center rounded-full bg-white text-[19px] text-[#8a94a6]">
                    <div :class="method.icon" />
                  </div>
                  <span class="third-party-label text-[11px] text-[#a0a8b8]">{{ method.label }}</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- 底部版权 -->
    <footer
      class="page-footer w-full bg-[color:var(--el-color-info-light-8)] py-5 text-center text-[12px] text-[color:var(--el-text-color-secondary)] tracking-[0.5px]"
    >
      Copyright © 2099-永久 · 小糊涂统一身份认证
    </footer>
  </div>
</template>

<style lang="scss" scoped>
/* ========== 页面整体：主题变量（主色跟随全局，不在登录页另设） ========== */
.login-page {
  --el-border-radius-base: 8px;
  --el-text-color-primary: #1f2d3d;
  --el-text-color-regular: #4a5568;
}

/* ========== 第三方登录：图标内阴影 + hover 联动 ========== */
.third-party-icon {
  box-shadow: 0 0 0 1px rgba(124, 138, 153, 0.15) inset;
  transition: all 0.25s ease;
}

.third-party-label {
  transition: color 0.25s ease;
}

.third-party-item:hover {
  .third-party-icon {
    background: var(--el-color-primary-light-8);
    color: var(--el-color-primary);
    transform: translateY(-2px);
  }

  .third-party-label {
    color: var(--el-color-primary);
  }
}

/* ========== 横幅/底栏细线（CSS 变量颜色，unocss 不便表达） ========== */
.brand-banner {
  border-bottom: 1px solid var(--el-color-primary-light-8);
}

.page-footer {
  border-top: 1px solid var(--el-color-primary-light-8);
}

/* ========== 分隔线伪元素（两侧细线，unocss 无法表达） ========== */
.third-party-divider {
  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: rgba(124, 138, 153, 0.2);
  }
}

/* ========== 登录方式切换：容器底边 + 下划线伪元素 + hover/active ========== */
.login-tabs {
  border-bottom: 1px solid rgba(124, 138, 153, 0.2);
}

.login-tab {
  &::after {
    content: '';
    position: absolute;
    left: 0;
    right: 0;
    bottom: -1px;
    height: 2px;
    background: transparent;
    transition: background 0.25s ease;
  }

  &:hover {
    color: var(--el-color-primary);
  }

  &.active {
    color: var(--el-color-primary);
    font-weight: 600;

    &::after {
      background: var(--el-color-primary);
    }
  }
}

/* ========== 输入框：深度穿透 + 内阴影，unocss 无法表达 ========== */
:deep(.el-input__wrapper) {
  background: #ffffff;
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.1) inset;
  border-radius: 8px;
  transition:
    box-shadow 0.25s ease,
    background 0.25s ease;

  &:hover {
    box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.22) inset;
  }

  &.is-focus {
    box-shadow: 0 0 0 1px var(--el-color-primary) inset;
  }
}

/* ========== 服务协议：深度穿透复选框标签 ========== */
.agreement-row :deep(.el-checkbox__label) {
  display: inline;
  line-height: normal;
  padding-left: 6px;
}

/* ========== 响应式：unocss 默认只支持 min-width，max-width 断点保留原生 ========== */
@media (max-width: 900px) {
  .login-layout {
    flex-direction: column;
    max-width: 420px;
  }

  .left-panel,
  .layout-divider {
    display: none;
  }

  .third-party-in-form {
    display: block;
  }

  .right-panel {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .brand-banner {
    height: 48px;
    padding: 0 20px;

    .banner-slogan {
      display: none;
    }
  }

  .login-main {
    padding: 24px 16px;
  }
}
</style>
