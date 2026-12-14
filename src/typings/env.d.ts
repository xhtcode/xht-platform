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
   * 网关地址(业务服务统一入口)
   */
  VITE_GATEWAY_API: string
  /**
   * 文件资源基础地址(头像等静态资源由管理服务提供)
   */
  VITE_FILE_BASE_URL: string
  /**
   * 构建产物输出目录(单 jar 模式下指向后端静态资源目录)
   */
  VITE_OUT_DIR: string
}

export interface ImportMeta {
  readonly env: ImportMetaEnv
}

/**
 * 平台的名称、版本、运行所需的node版本、依赖、构建时间的类型提示
 */
export declare const __APP_INFO__: {
  pkg: {
    name: string
    version: string
    engines: {
      node: string
    }
    dependencies: Record<string, string>
    devDependencies: Record<string, string>
  }
  buildTimestamp: number
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, any>
  export default component
}

export {}
