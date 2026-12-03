package com.xht.auth.configuration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

/**
 * 未认证时跳转登录页的入口点。
 *
 * <p>与 {@code LoginUrlAuthenticationEntryPoint} 的差别：只下发相对路径 {@code /login}，
 * 不拼装绝对 URL。
 *
 * <p>必须用相对路径的原因：反代、Docker 端口映射、Vite 开发代理等场景下，后端拿到的
 * Host 往往不是浏览器实际访问的地址。一旦拼绝对 URL，用户会被带到后端自身的内网地址
 * 或错误端口上（实测：经 Vite 代理时 302 到了 {@code http://localhost:9000/login}，
 * 而浏览器当前域是 5173，直接跳到后端导致页面 404）。
 *
 * <p>原始请求的回跳由 {@code ExceptionTranslationFilter} 在调用本类之前存入 RequestCache，
 * 因此这里无需处理 continue 参数。
 */
public class SpaLoginAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final String loginPath;

    /**
     * @param loginPath 登录页路径，通常是前端的 {@code /login}
     */
    public SpaLoginAuthenticationEntryPoint(String loginPath) {
        this.loginPath = loginPath;
    }

    /**
     * 下发 302 与相对 Location，由浏览器按当前域解析。
     *
     * @param request       当前请求
     * @param response      响应
     * @param authException 触发跳转的认证异常
     * @throws IOException 写响应失败
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.FOUND.value());
        response.setHeader("Location", loginPath);
    }
}
