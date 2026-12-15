// src/types/env.d.ts
interface ImportMetaEnv {
  /**
   * 应用标题
   */
  VITE_APP_TITLE: string
  /**
   * 应用端口
   */
  VITE_APP_PORT: number
  /**
   * API基础路径(反向代理)
   */
  VITE_BASE_API: string
  /**
   * 认证服务地址(OAuth2 授权端点与 SSO 接口，直连认证服务)
   */
  VITE_AUTH_API: string
  /**
   * 构建产物输出目录(指向后端静态资源目录，由后端同源托管)
   */
  VITE_OUT_DIR: string
}

export interface ImportMeta {
  readonly env: ImportMetaEnv
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, any>
  export default component
}

export {}
