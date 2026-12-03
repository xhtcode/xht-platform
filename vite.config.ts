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

    return (
        {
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
            // 本地反向代理解决浏览器跨域限制
            server: {
                host: '0.0.0.0',
                port: Number(env.VITE_APP_PORT) || 5173,
                allowedHosts: ['www.xht.sso.com'],
                open: false, // 启动是否自动打开浏览器
                proxy: {
                    [env.VITE_BASE_API]: {
                        target: env.VITE_GATEWAY_API, // easymock
                        changeOrigin: true,
                        rewrite: (path: string) => path.replace(new RegExp('^' + env.VITE_BASE_API), ''),
                    }
                }
            },
            resolve: {
                alias: {
                    '@': fileURLToPath(new URL('./src', import.meta.url))
                }
            }
        }
    )
}
