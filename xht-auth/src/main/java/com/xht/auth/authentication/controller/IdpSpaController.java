package com.xht.auth.authentication.controller;

import com.xht.auth.configuration.properties.XhtLoginProperties;
import com.xht.auth.constant.AuthorizationConstant;
import com.xht.framework.utils.AssertUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * 描述： 单页应用控制器
 *
 * @author xht
 **/
@Slf4j
@Profile(AuthorizationConstant.FRONTEND_NO_BUNDLE)
@Controller
public class IdpSpaController {

    private final XhtLoginProperties xhtLoginProperties;

    public IdpSpaController(XhtLoginProperties xhtLoginProperties) {
        AssertUtils.notNull(xhtLoginProperties, "XhtLoginProperties cannot be null");
        AssertUtils.hasText(xhtLoginProperties.getStaticLoginUrl(), "Login page cannot be empty");
        this.xhtLoginProperties = xhtLoginProperties;
    }

    /**
     * 把后端端口上的页面请求转到对外入口。
     *
     * <p>若请求本来就是从 issuer 域名进来的（比如反向代理把页面误转给了后端），
     * 直接返回 404 而不是再跳回自己 —— 否则会形成重定向死循环。
     *
     * @param request 当前请求
     * @return 302 到前端入口；同源请求返回 404
     */
    @GetMapping({AuthorizationConstant.LOGIN_PAGE_URL_PATH, AuthorizationConstant.CONSENT_PAGE_URL_PATH})
    public ResponseEntity<Void> redirectToPortal(HttpServletRequest request) {
        String origin = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        String loginPage = xhtLoginProperties.getStaticLoginUrl();
        if (origin.equals(loginPage)) {
            return ResponseEntity.notFound().build();
        }
        String path = "/".equals(request.getRequestURI()) ? "/login" : request.getRequestURI();
        String query = request.getQueryString();
        if (query != null) {
            // 上游若把查询串中的 & 转义成 &amp;，浏览器会解析出 amp;client_id 之类的错误参数名，这里还原
            query = query.replaceAll("(?i)&amp(?:%3B|;)?", "&");
        }
        String target = loginPage + path + (query != null ? "?" + query : "");
        log.debug("path={} query={} target={}", path, query, target);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(target)).build();
    }

}
