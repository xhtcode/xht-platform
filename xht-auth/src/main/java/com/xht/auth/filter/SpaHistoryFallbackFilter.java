package com.xht.auth.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * 前端 history 路由回退过滤器
 *
 * <p>前端构建产物内置到 classpath:/static 后，SPA 采用 history 模式，直接访问或刷新
 * 非根路径时请求会先到达服务端，此时服务端无对应 Controller，需转发到 index.html
 * 交由前端路由接管，否则返回 404。</p>
 *
 * <p>为避免侵入后端接口与 Swagger 等静态资源，仅在方法为 GET 且路径命中前端路由白名单时转发。
 * 新增前端路由时须同步维护 {@link #SPA_ROUTES}。</p>
 *
 * @author xht
 */
public class SpaHistoryFallbackFilter extends OncePerRequestFilter {

    /**
     * 前端 history 路由白名单（与 src/router/index.ts 保持一致）
     */
    private static final Set<String> SPA_ROUTES = Set.of(
            "/login",
            "/idp/register",
            "/consent",
            "/applications",
            "/login-log",
            "/profile",
            "/social",
            "/password"
    );

    /**
     * 仅处理 GET 且命中前端路由白名单的请求，其余请求直接放行
     *
     * @param request 当前请求
     * @return true 表示跳过本过滤器
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !HttpMethod.GET.matches(request.getMethod())
                || !SPA_ROUTES.contains(request.getRequestURI());
    }

    /**
     * 转发到 index.html，由前端路由解析当前地址
     *
     * @param request     当前请求
     * @param response    当前响应
     * @param filterChain 过滤器链
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        request.getRequestDispatcher("/index.html").forward(request, response);
    }
}
