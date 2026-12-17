package com.xht.auth.security.oauth2.server.authorization;

import com.xht.auth.security.LoginLogUtils;
import com.xht.auth.security.loginlock.ILoginLockService;
import com.xht.framework.security.domain.RequestUserBO;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.oauth2.core.AbstractOAuth2Token;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.util.Objects;
import java.util.Optional;

/**
 * 描述： 基本认证提供者
 *
 * @author xht
 **/
@Slf4j
public abstract class BasicAuthenticationProvider extends AbstractAuthenticationProvider {

    protected ILoginLockService loginLockService;

    public BasicAuthenticationProvider(OAuth2AuthorizationService authorizationService, OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator, ILoginLockService loginLockService) {
        super(authorizationService, tokenGenerator);
        this.loginLockService = loginLockService;
    }

    /**
     * 前置处理：检查账号是否处于登录锁定期
     *
     * @param requestUserBO 用户请求信息
     */
    @Override
    public void onAuthenticationStart(RequestUserBO requestUserBO) {
        String loginUserName = getLoginUserName(requestUserBO);
        loginLockService.checkLocked(loginUserName);
    }

    /**
     * 认证成功处理
     *
     * @param requestUserBO       用户请求信息
     * @param authenticationToken 认证令牌
     * @param result              认证结果
     */
    @Override
    public void onAuthenticationSuccess(RequestUserBO requestUserBO, AbstractAuthenticationToken authenticationToken, OAuth2AccessTokenAuthenticationToken result) {
        String loginUserName = getLoginUserName(requestUserBO);
        if (StringUtils.hasText(loginUserName)) {
            try {
                loginLockService.clear(loginUserName);
            } catch (Exception e) {
                log.warn("清除登录锁定状态异常, userName={}", loginUserName, e);
            }
        }
        if (Objects.nonNull(requestUserBO)) {
            try {
                String clientName = authenticationToken.getClientName();
                String tokenValue = Optional
                        .of(result)
                        .map(OAuth2AccessTokenAuthenticationToken::getAccessToken)
                        .map(AbstractOAuth2Token::getTokenValue)
                        .orElse(null);
                LoginLogUtils.saveTokenSuccessLog(ServletUtils.getHttpServletRequest(), requestUserBO, clientName, loginUserName, tokenValue);
            } catch (Exception e) {
                log.warn("保存登录成功日志异常, userName={}", loginUserName, e);
            }
        }
    }

    /**
     * 认证失败处理
     *
     * @param requestUserBO       用户请求信息
     * @param authenticationToken 认证令牌
     * @param exception           认证异常
     */
    @Override
    public void onAuthenticationFailure(@Nullable RequestUserBO requestUserBO, AbstractAuthenticationToken authenticationToken, Exception exception) {
        String loginUserName = Optional.ofNullable(requestUserBO).map(this::getLoginUserName).orElse(null);
        if (StringUtils.hasText(loginUserName)) {
            try {
                loginLockService.recordFailure(loginUserName);
            } catch (Exception ex) {
                log.warn("记录登录失败次数异常, userName={}", loginUserName, ex);
            }
        }
        if (Objects.nonNull(requestUserBO)) {
            try {
                HttpServletRequest servletRequest = ServletUtils.getHttpServletRequest();
                String clientName = authenticationToken.getClientName();
                String errorMessage = resolveErrorMessage(exception);
                LoginLogUtils.saveTokenErrorLog(servletRequest, requestUserBO, clientName, loginUserName, errorMessage);
            } catch (Exception e) {
                log.warn("保存登录失败日志异常, userName={}", loginUserName, e);
            }
        }
    }

    /**
     * 解析认证异常信息
     *
     * @param exception 认证异常
     * @return 失败原因
     */
    private String resolveErrorMessage(Exception exception) {
        if (Objects.isNull(exception)) {
            return null;
        }
        if (exception instanceof OAuth2AuthenticationException oauth2Exception
                && Objects.nonNull(oauth2Exception.getError())
                && StringUtils.hasText(oauth2Exception.getError().getDescription())) {
            return oauth2Exception.getError().getDescription();
        }
        return exception.getMessage();
    }

}
