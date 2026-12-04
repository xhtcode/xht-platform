package com.xht.auth.security.web.authentication;

import com.xht.auth.captcha.exception.CaptchaException;
import com.xht.auth.security.LoginLogUtils;
import com.xht.auth.security.loginlock.ILoginLockService;
import com.xht.auth.security.web.authentication.qr.exception.QyLoginException;
import com.xht.framework.common.domain.R;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import com.xht.framework.security.exception.BasicAuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

/**
 * 扫码登录失败处理器
 *
 * @author xht
 **/
@Slf4j
public class AuthorizationServerFailureHandler implements AuthenticationFailureHandler {

    /**
     * Called when an authentication attempt fails.
     *
     * @param request   the request during which the authentication attempt occurred.
     * @param response  the response.
     * @param exception the exception which was thrown to reject the authentication
     *                  request.
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) {
        log.error("登录失败 {} ", exception.getClass().getName(), exception);
        Authentication authenticationRequest = exception.getAuthenticationRequest();
        String errorMessage = "用户名或者密码错误";
        if (exception instanceof QyLoginException || exception instanceof BasicAuthenticationException || exception instanceof CaptchaException || exception instanceof LockedException) {
            errorMessage = exception.getMessage();
        } else if (authenticationRequest != null && (exception instanceof BadCredentialsException || exception instanceof UsernameNotFoundException)) {
            // 凭证类失败才计入登录失败次数（锁定期内拦截、验证码错误、账号状态异常等不计入）
            SpringContextUtils.getBean(ILoginLockService.class).recordFailure(authenticationRequest.getName());
        }
        LoginLogUtils.saveErrorLog(request, authenticationRequest, errorMessage);
        ServletUtils.writeJson(response, R.error().msg(errorMessage).build());
    }

}
