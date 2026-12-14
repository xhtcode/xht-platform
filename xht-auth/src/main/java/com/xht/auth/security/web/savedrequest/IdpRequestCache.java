package com.xht.auth.security.web.savedrequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import java.net.URI;

/**
 * 只缓存「页面/授权请求」的请求缓存。
 *
 * <p>背景：{@code ExceptionTranslationFilter} 在把匿名请求打回登录前，会无条件调用
 * {@link #saveRequest(HttpServletRequest, HttpServletResponse)}，与入口点是否跳转无关。
 * 于是登录页发起的一切 401 XHR（例如路由守卫调用的 {@code GET /api/me}）
 * 都会覆盖掉真正的目标地址，登录成功后浏览器被送到 {@code /api/me} 这样的 JSON 接口，
 * 表现为「登录成功后页面空白」。
 *
 * <p>因此这里跳过纯接口请求：只有页面导航与授权端点才值得在登录后回跳。
 * 同时关闭 {@code matchingRequestParameterName}：Spring Security 6.4 起该参数默认值为
 * {@code continue}，会在保存的 URL 末尾追加 {@code &continue}，让回跳地址带上脏参数。
 */
public class IdpRequestCache extends HttpSessionRequestCache {

    public IdpRequestCache() {
        setMatchingRequestParameterName(null);
    }

    /**
     * 保存请求前过滤掉接口调用。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     */
    @Override
    public void saveRequest(HttpServletRequest request, HttpServletResponse response) {
        if (isApiRequest(request.getRequestURI())) {
            return;
        }
        super.saveRequest(request, response);
    }

    /**
     * 读取时再兜一层：历史会话里可能已经存了接口地址，直接当作没有缓存。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @return 缓存的目标请求，接口地址返回 null
     */
    @Override
    public SavedRequest getRequest(HttpServletRequest request, HttpServletResponse response) {
        SavedRequest savedRequest = super.getRequest(request, response);
        if (savedRequest == null) {
            return null;
        }
        return isApiRequest(extractPath(savedRequest.getRedirectUrl())) ? null : savedRequest;
    }

    /**
     * 判断是否为纯接口地址。
     *
     * <p>{@code /api/**} 是前端 JSON 接口，{@code /userinfo} 是 OIDC 接口，
     * 两者都不该成为登录后的落地页。
     *
     * @param path 请求路径
     * @return true=接口请求，不进入缓存
     */
    private boolean isApiRequest(String path) {
        return path != null
                && (path.startsWith("/api/") || path.equals("/userinfo") || path.startsWith("/userinfo?"));
    }

    /**
     * 从绝对地址中取路径部分。
     *
     * @param url 绝对地址
     * @return 路径，解析失败时返回 null
     */
    private String extractPath(String url) {
        try {
            return URI.create(url).getPath();
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
