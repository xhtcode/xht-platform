package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;
import com.xht.auth.authentication.service.IOauth2ConsentService;
import com.xht.auth.configuration.properties.XhtOauth2Properties;
import com.xht.auth.constant.AuthorizationConstant;
import com.xht.framework.common.domain.R;
import com.xht.framework.security.annotation.IgnoreAuth;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * 描述： idp 端点 controller
 *
 * @author xht
 **/
@Slf4j
@Controller
@IgnoreAuth
@RequiredArgsConstructor
public class IdpEndpointController {

    private final XhtOauth2Properties xhtOauth2Properties;

    private final IOauth2ConsentService oauth2ConsentService;

    /**
     * 把后端端口上的页面请求转到对外入口。
     *
     * <p>若请求本来就是从 issuer 域名进来的（比如反向代理把页面误转给了后端），
     * 直接返回 404 而不是再跳回自己 —— 否则会形成重定向死循环。
     *
     * @param request 当前请求
     * @return 302 到前端入口；同源请求返回 404
     */
    @GetMapping({"/", AuthorizationConstant.LOGIN_PAGE_URL_PATH, AuthorizationConstant.CONSENT_PAGE_URL_PATH, "/sso/confirm_access", "/logout"})
    public ResponseEntity<Void> redirectToPortal(HttpServletRequest request) {
        String loginPage = xhtOauth2Properties.getAuthorizationServer().getLoginPage();
        String origin = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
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
        log.info("path={} query={} target={}", path, query, target);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(target)).build();
    }

    /**
     * 获取授权确认信息
     *
     * @param clientId 客户端id
     * @param scope    请求的授权范围，多个以空格分隔
     * @param state    授权请求状态参数
     * @param userCode 设备码授权流程中的用户码
     * @return 授权确认信息
     */
    @GetMapping("/consent/info")
    @ResponseBody
    public R<Oauth2ConsentVO> getConsentInfo(
            @RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientId,
            @RequestParam(OAuth2ParameterNames.SCOPE) String scope,
            @RequestParam(OAuth2ParameterNames.STATE) String state,
            @RequestParam(name = OAuth2ParameterNames.USER_CODE, required = false) String userCode) {
        return R.ok().build(oauth2ConsentService.getConsentInfo(clientId, scope, state, userCode));
    }
}
