package com.xht.auth.security.web.authentication;

import com.xht.auth.security.LoginLogUtils;
import com.xht.auth.security.loginlock.ILoginLockService;
import com.xht.auth.security.web.authentication.qr.enums.QrCodeStatusEnum;
import com.xht.auth.security.web.authentication.qr.filter.QrCodeQueryAuthenticationFilter;
import com.xht.framework.common.domain.R;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.security.web.util.UrlUtils;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证成功处理
 *
 * @author xht
 **/
@Slf4j
@Setter
public class AuthorizationServerSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        String redirectUrl;
        SavedRequest savedRequest = this.requestCache.getRequest(request, response);
        if (savedRequest == null) {
            redirectUrl = determineTargetUrl(request, response, authentication);
        } else {
            String targetUrlParameter = getTargetUrlParameter();
            if (isAlwaysUseDefaultTargetUrl()
                    || (targetUrlParameter != null && StringUtils.hasText(request.getParameter(targetUrlParameter)))) {
                this.requestCache.removeRequest(request, response);
                redirectUrl = determineTargetUrl(request, response, authentication);
            } else {
                redirectUrl = savedRequest.getRedirectUrl();
            }
        }
        clearAuthenticationAttributes(request);
        Map<String, Object> targetUrlMap = new HashMap<>();
        targetUrlMap.put("targetUrl", getRedirectUrl(redirectUrl));
        // 二维码轮询登录完成时回传 confirmed 状态，供前端停止轮询并跳转（其他登录方式不受影响）
        if (Boolean.TRUE.equals(request.getAttribute(QrCodeQueryAuthenticationFilter.QR_LOGIN_CONFIRMED_ATTR))) {
            targetUrlMap.put("qrCodeStatus", QrCodeStatusEnum.CONFIRMED.getValue());
        }
        // 登录成功后清除该账号的失败次数与锁定状态
        SpringContextUtils.getBean(ILoginLockService.class).clear(authentication.getName());
        LoginLogUtils.saveSuccessLog(request, authentication);
        ServletUtils.writeJson(response, R.ok().msg("登录成功").build(targetUrlMap));
    }

    /**
     * 获取重定向地址
     * @param redirectUrl 重定向地址
     * @return 重定向地址
     */
    private static String getRedirectUrl(String redirectUrl) throws IOException {
        boolean absoluteUrl = UrlUtils.isAbsoluteUrl(redirectUrl);
        if (absoluteUrl) {
            URL uri = new URL(redirectUrl);
            if (StringUtils.startsWithIgnoreCase(uri.getPath(), "/oauth2/authorize")) {
                return redirectUrl;
            }
        }
        return null;
    }

}
