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
  <div class="login-page select-none">
    <!-- 顶部品牌横幅（通栏吸顶，非卡片） -->
    <header class="brand-banner">
      <div class="banner-inner flex-y-center">
        <el-image :src="logoSrc" alt="系统Logo" class="brand-logo" />
        <span class="brand-name">小糊涂统一身份认证</span>
        <span class="banner-slogan">安全 · 便捷 · 高效的一站式身份服务</span>
      </div>
    </header>

    <!-- 登录主体：左右分栏 -->
    <main class="login-main">
      <div class="login-layout">
        <!-- ========== 左侧：二维码 + 第三方登录（大屏显示，小屏整块隐藏） ========== -->
        <aside class="left-panel">
          <div class="left-desc">
            <h2 class="desc-title">统一身份认证</h2>
          </div>

          <!-- 二维码常驻 -->
          <div class="qr-area">
            <QrCodeLogin />
          </div>

          <!-- 第三方登录（大屏在左侧） -->
          <div class="third-party">
            <div class="third-party-divider"><span>第三方登录</span></div>
            <div class="third-party-icons">
              <div
                v-for="method in thirdPartyMethods"
                :key="method.type"
                class="third-party-item"
                :title="method.label"
                @click="handleLoginMethod(method.label)"
              >
                <div class="third-party-icon flex-center"><div :class="method.icon" /></div>
                <span class="third-party-label">{{ method.label }}</span>
              </div>
            </div>
          </div>
        </aside>

        <!-- 中间分隔线 -->
        <div class="layout-divider" />

        <!-- ========== 右侧：欢迎语 + 登录方式切换 + 表单 + 协议 ========== -->
        <section class="right-panel">
          <div class="right-head">
            <h1 class="welcome-title">欢迎登录</h1>
            <el-link class="go-register" type="primary" :underline="false" @click="goRegister">去注册</el-link>
          </div>

          <!-- 登录方式切换：账号密码 / 短信登录 -->
          <div class="login-tabs">
            <div v-for="tab in loginTabs" :key="tab.key" class="login-tab" :class="{ active: activeTab === tab.key }" @click="activeTab = tab.key">
              {{ tab.label }}
            </div>
          </div>

          <!-- 表单区：按登录方式切换渲染，随面板高度垂直分布 -->
          <div class="form-area">
            <PasswordLogin v-if="activeTab === 'password'" v-model:agreement="agreement" v-model:loading="loading" />
            <PhoneLogin v-else v-model:agreement="agreement" v-model:loading="loading" />

            <!-- 服务协议勾选 -->
            <div class="agreement-row">
              <el-checkbox v-model="agreement" size="small">
                <span class="agreement-text">已阅读并同意</span>
                <el-link class="agreement-link" type="primary" :underline="false">《服务协议》</el-link>
                <span class="agreement-text">和</span>
                <el-link class="agreement-link" type="primary" :underline="false">《隐私政策》</el-link>
              </el-checkbox>
            </div>

            <!-- 第三方登录（仅小屏：登录按钮下方显示；大屏隐藏，用左侧那份） -->
            <div class="third-party third-party-in-form">
              <div class="third-party-divider"><span>第三方登录</span></div>
              <div class="third-party-icons">
                <div
                  v-for="method in thirdPartyMethods"
                  :key="method.type"
                  class="third-party-item"
                  :title="method.label"
                  @click="handleLoginMethod(method.label)"
                >
                  <div class="third-party-icon flex-center"><div :class="method.icon" /></div>
                  <span class="third-party-label">{{ method.label }}</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- 底部版权 -->
    <footer class="page-footer">Copyright © 2099-永久 · 小糊涂统一身份认证</footer>
  </div>
</template>

<style lang="scss" scoped>
/* ========== 页面整体：纯色背景，顶部横幅 + 左右分栏 ========== */
.login-page {
  /* 主色跟随项目全局主题（var(--el-color-primary)），不在登录页另设 */
  --el-border-radius-base: 8px;
  --el-text-color-primary: #1f2d3d;
  --el-text-color-regular: #4a5568;

  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  box-sizing: border-box;
  background: #ffffff;
}

/* ========== 顶部品牌横幅：通栏吸顶 + 底部细线，不做成卡片 ========== */
.brand-banner {
  position: sticky;
  top: 0;
  z-index: 5;
  width: 100%;
  height: 52px;
  box-sizing: border-box;
  padding: 0 36px;
  display: flex;
  align-items: center;
  background: #ffffff;
  border-bottom: 1px solid var(--el-color-primary-light-8);

  .banner-inner {
    width: 100%;
    gap: 12px;
  }

  .brand-logo {
    width: 30px;
    height: 30px;
  }

  .brand-name {
    font-size: 17px;
    font-weight: 600;
    color: #1f2d3d;
    letter-spacing: 0.5px;
  }

  .banner-slogan {
    margin-left: 32px;
    font-size: 13px;
    color: var(--el-color-primary);
    letter-spacing: 1px;
  }
}

/* ========== 登录主体：左右分栏居中 ========== */
.login-main {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  /* 首屏（视口 - 横幅 52px）内登录区域正好居中；底栏落在首屏之外，需下拉才能看到 */
  min-height: calc(100vh - 52px);
  padding: 40px 32px;
  box-sizing: border-box;
  background: #ffffff;
}

.login-layout {
  display: flex;
  align-items: stretch;
  width: 100%;
  max-width: 860px;
}

/* ========== 左侧面板 ========== */
.left-panel {
  flex: 0 0 320px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 20px;
  padding: 20px 28px;
  box-sizing: border-box;
}

.left-desc {
  text-align: center;

  .desc-title {
    margin: 0;
    font-size: 22px;
    font-weight: 600;
    color: #1f2d3d;
    letter-spacing: 1px;
  }
}

.qr-area {
  width: 100%;
  display: flex;
  justify-content: center;
}

.third-party {
  width: 100%;
}

/* 右侧那份默认隐藏（大屏用左侧那份），仅小屏显示 */
.third-party-in-form {
  display: none;
  margin-top: 28px;
}

.third-party-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;

  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: rgba(124, 138, 153, 0.2);
  }

  span {
    font-size: 12px;
    color: #a0a8b8;
    white-space: nowrap;
  }
}

.third-party-icons {
  display: flex;
  justify-content: center;
  gap: 24px;

  .third-party-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
    cursor: pointer;

    .third-party-icon {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      background: #ffffff;
      color: #8a94a6;
      font-size: 19px;
      box-shadow: 0 0 0 1px rgba(124, 138, 153, 0.15) inset;
      transition: all 0.25s ease;
    }

    .third-party-label {
      font-size: 11px;
      color: #a0a8b8;
      transition: color 0.25s ease;
    }

    &:hover {
      .third-party-icon {
        background: var(--el-color-primary-light-8);
        color: var(--el-color-primary);
        transform: translateY(-2px);
      }

      .third-party-label {
        color: var(--el-color-primary);
      }
    }
  }
}

/* ========== 中间分隔线 ========== */
.layout-divider {
  width: 1px;
  align-self: stretch;
  background: var(--el-color-primary-light-8);
}

/* ========== 右侧面板：纵向分布，表单区填满剩余高度 ========== */
.right-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px 40px;
  box-sizing: border-box;
}

/* 表单区：占据剩余高度并垂直居中，保证左右面板底端对齐 */
.form-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.right-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 20px;

  .welcome-title {
    margin: 0;
    font-size: 28px;
    font-weight: 700;
    letter-spacing: 2px;
    color: #1f2d3d;
  }
}

.go-register {
  font-size: 13px;
  margin-top: 4px;
}

/* ========== 登录方式切换：下划线 tab，非卡片 ========== */
.login-tabs {
  display: flex;
  margin-bottom: 24px;
  border-bottom: 1px solid rgba(124, 138, 153, 0.2);

  .login-tab {
    flex: 1;
    text-align: center;
    position: relative;
    padding-bottom: 12px;
    font-size: 15px;
    color: #7c8a99;
    cursor: pointer;
    transition: color 0.25s ease;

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
}

/* 输入框统一为白底、细边框、无硬阴影 */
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

/* ========== 服务协议 ========== */
.agreement-row {
  display: flex;
  justify-content: center;
  margin-top: 2px;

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

/* ========== 底部版权 ========== */
.page-footer {
  width: 100%;
  padding: 20px 0;
  text-align: center;
  font-size: 12px;
  letter-spacing: 0.5px;
  color: var(--el-text-color-secondary);
  background: var(--el-color-info-light-8);
  border-top: 1px solid var(--el-color-primary-light-8);
}

/* ========== 响应式 ========== */
@media (max-width: 900px) {
  .login-layout {
    flex-direction: column;
    max-width: 420px;
    min-height: auto;
  }

  /* 小屏隐藏左侧整块（二维码 + 第三方登录）及分隔线 */
  .left-panel,
  .layout-divider {
    display: none;
  }

  /* 小屏在登录按钮下方显示第三方登录 */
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
