package com.xht.auth.security.oauth2.server.authorization;

import com.xht.framework.security.domain.RequestUserBO;
import jakarta.annotation.Nullable;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;

/**
 * 描述： 认证提供者处理器
 *
 * @author xht
 **/
public interface XhtAuthenticationProviderHandler {

    /**
     * 前置处理
     *
     * @param requestUserBO 用户请求信息
     */
    void onAuthenticationStart(RequestUserBO requestUserBO);

    /**
     * 认证成功处理
     *
     * @param requestUserBO       用户请求信息
     * @param authenticationToken 认证令牌
     * @param result              认证结果
     */
    void onAuthenticationSuccess(RequestUserBO requestUserBO, AbstractAuthenticationToken authenticationToken, OAuth2AccessTokenAuthenticationToken result);

    /**
     * 认证失败处理
     *
     * @param requestUserBO       用户请求信息
     * @param authenticationToken 认证令牌
     * @param exception           认证异常
     */
    void onAuthenticationFailure(@Nullable RequestUserBO requestUserBO, AbstractAuthenticationToken authenticationToken, Exception exception);
}
