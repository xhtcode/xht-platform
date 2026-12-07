package com.xht.auth.authentication.controller;

import com.xht.framework.security.annotation.IgnoreAuth;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * 后端端口的页面入口跳转。
 *
 * <p>背景：9000 是纯后端，只提供协议端点与 JSON API，不渲染任何页面。
 * 登录 / 同意 / 登出这些页面都在独立的前端工程（{@code iam-portal-ui}）里，
 * 后端端口只被前端反代访问。所以直接打开 {@code http://localhost:9000}
 * 原本只会得到一个 404 —— 用户会以为服务坏了。
 *
 * <p>这里把页面路径统一 302 到对外入口（{@code iam.issuer}）：
 * 开发期 issuer 是 5173（Vite），生产期是 Nginx 托管的同一域名，
 * 两种形态下都能落到真实页面。
 *
 * <p><b>只处理页面路径</b>，协议端点（{@code /oauth2/**}、{@code /connect/**}、
 * {@code /userinfo}、{@code /.well-known/**}）仍应通过 issuer 访问 ——
 * 那些端点的 issuer 校验与 Cookie 作用域都绑定在对外域名上。
 *
 * <p>类上标记 {@link IgnoreAuth} 将这些入口路径加入白名单，否则未登录访问会被
 * {@code anyRequest().authenticated()} 拦截，由 {@code SpaLoginAuthenticationEntryPoint}
 * 下发相对 {@code /login}，在 9000 域内形成自循环，永远到不了本控制器。
 */
@Controller
@IgnoreAuth
public class PortalEntryController {

    private static final String issuer = "http://localhost:5173";

    /**
     * 把后端端口上的页面请求转到对外入口。
     *
     * <p>若请求本来就是从 issuer 域名进来的（比如反向代理把页面误转给了后端），
     * 直接返回 404 而不是再跳回自己 —— 否则会形成重定向死循环。
     *
     * @param request 当前请求
     * @return 302 到前端入口；同源请求返回 404
     */
    @GetMapping({"/", "/login", "/consent", "/sso/confirm_access", "/logout", "/welcome"})
    public ResponseEntity<Void> redirectToPortal(HttpServletRequest request) {
        String origin = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        if (origin.equals(issuer)) {
            return ResponseEntity.notFound().build();
        }

        String path = "/".equals(request.getRequestURI()) ? "/login" : request.getRequestURI();
        String query = request.getQueryString();
        if (query != null) {
            // 上游若把查询串中的 & 转义成 &amp;，浏览器会解析出 amp;client_id 之类的错误参数名，这里还原
            query = query.replaceAll("(?i)&amp(?:%3B|;)?", "&");
        }
        String target = issuer + path + (query != null ? "?" + query : "");
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(target)).build();
    }
}
