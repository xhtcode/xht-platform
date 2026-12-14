import {fileURLToPath, URL} from 'node:url'

import UnoCSS from 'unocss/vite'
import {ConfigEnv, loadEnv, UserConfig} from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import {ElementPlusResolver} from 'unplugin-vue-components/resolvers'
import path, { resolve } from 'path'
// 路径常量定义
const pathSrc = resolve(import.meta.dirname, 'src')
// @ts-nocheck
export default ({command, mode}: ConfigEnv): UserConfig => {
    // 获取 .env 环境配置文件
    const env = loadEnv(mode, process.cwd())

    return {
      base: env.VITE_APP_BASE || '/',
      plugins: [
        vue(),
        UnoCSS(),
        vueDevTools(),
        AutoImport({
          imports: ['vue', '@vueuse/core'],
          resolvers: [
            ElementPlusResolver({
              importStyle: 'sass',
            }),
          ],
          eslintrc: {
            enabled: false,
            filepath: './.eslintrc-auto-import.json',
            globalsPropValue: true,
          },
          vueTemplate: true,
          //  dts: false, // 导入函数类型声明文件路径 (false:关闭自动生成)
          dts: path.resolve(pathSrc, 'typings', 'auto-imports.d.ts'),
        }),
        // 自动按需引入组件配置 https://github.com/sxzz/element-plus-best-practices/blob/main/vite.config.ts
        Components({
          resolvers: [
            //导入 Element Plus 组件
            ElementPlusResolver({
              importStyle: 'sass',
            }),
          ],
          globs: ['src/components/**/index.vue'], // 指定自定义组件位置(默认:src/components)
          //   dts: false, // 导入组件类型声明文件路径 (false:关闭自动生成)
          dts: path.resolve(pathSrc, 'typings', 'components.d.ts'),
        }),
      ],
      /**
       * CSS配置
       */
      css: {
        preprocessorOptions: {
          scss: {
            additionalData: `@use "@/styles/variables.scss" as *;@use '@/styles/variables/var.scss' as *;`,
          },
        },
      },
      // 本地反向代理解决浏览器跨域限制
      server: {
        host: '0.0.0.0',
        port: Number(env.VITE_APP_PORT) || 5173,
        allowedHosts: ['www.xht.sso.com'],
        open: false, // 启动是否自动打开浏览器
        proxy: {
          // 认证服务：/api/sso/unLogin -> {认证服务}/sso/unLogin
          // OAuth2 授权端点与会话强绑定 issuer，直连认证服务，不经网关
          [env.VITE_BASE_API]: {
            target: env.VITE_AUTH_API,
            changeOrigin: true,
            rewrite: (path: string) => path.replace(new RegExp('^' + env.VITE_BASE_API), ''),
          },
          '/gateway': {
            target: env.VITE_GATEWAY_API,
            changeOrigin: true,
            rewrite: (path: string) => path.replace(/^\/gateway/, ''),
          },
        },
      },
      // 构建配置
      build: {
        // 单 jar 模式下产物直接落到 xht-auth 的静态资源目录，由后端同源托管
        outDir: env.VITE_OUT_DIR || 'dist',
        // outDir 位于项目根目录之外，需显式开启清空，避免遗留旧 hash 资源
        emptyOutDir: Boolean(env.VITE_OUT_DIR),
        // 单个 chunk 超过该体积(KB)才告警，框架与组件库分包后单文件普遍偏大
        chunkSizeWarningLimit: 1200,
        rollupOptions: {
          output: {
            // 入口与异步 chunk 统一放 js 目录
            entryFileNames: 'assets/js/[name]-[hash].js',
            chunkFileNames: 'assets/js/[name]-[hash].js',
            // 其余静态资源按类型分目录，便于区分缓存策略
            assetFileNames: (assetInfo) => {
              const name = assetInfo.names?.[0] ?? assetInfo.name ?? ''
              const ext = name.split('.').pop()?.toLowerCase() ?? ''
              if (ext === 'css') {
                return 'assets/css/[name]-[hash][extname]'
              }
              if (['png', 'jpg', 'jpeg', 'gif', 'svg', 'webp', 'avif', 'ico', 'bmp'].includes(ext)) {
                return 'assets/images/[name]-[hash][extname]'
              }
              if (['woff', 'woff2', 'ttf', 'otf', 'eot'].includes(ext)) {
                return 'assets/fonts/[name]-[hash][extname]'
              }
              if (['mp4', 'webm', 'ogg', 'mp3', 'wav', 'flac'].includes(ext)) {
                return 'assets/media/[name]-[hash][extname]'
              }
              return 'assets/[name]-[hash][extname]'
            },
            // 第三方依赖按稳定性拆包：升级业务代码时框架包 hash 不变，可继续命中浏览器缓存
            // 注意：Rolldown 内核只接受函数形式，对象形式会直接构建失败
            manualChunks(id: string) {
              if (/node_modules\/(element-plus|@element-plus)\//.test(id)) {
                return 'element-plus'
              }
              if (/node_modules\/(vue|vue-router|pinia|vue-demi|@vue|@vueuse)\//.test(id)) {
                return 'vue'
              }
              return undefined
            },
          },
        },
      },
      resolve: {
        alias: {
          '@': fileURLToPath(new URL('./src', import.meta.url)),
        },
      },
    }
}
