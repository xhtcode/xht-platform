package com.xht.auth.security.oauth2.server.authorization;

import com.xht.framework.core.properties.XhtConfigProperties;
import com.xht.framework.utils.StringUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import lombok.Getter;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 描述 ： 抽象  令牌
 *
 * @author xht
 **/
@Getter
public abstract class AbstractAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {

    /**
     * 本次登录申请的scope
     */
    private final Set<String> scopes;

    /**
     * 客户端认证信息
     */
    private final Authentication clientPrincipal;

    /**
     * 当前请求的参数
     */
    private final Map<String, Object> additionalParameters;


    public AbstractAuthenticationToken(AuthorizationGrantType authorizationGrantType,
                                       Authentication clientPrincipal,
                                       @Nullable Set<String> scopes,
                                       @Nullable Map<String, Object> additionalParameters) {
        super(authorizationGrantType, clientPrincipal, additionalParameters);
        this.scopes = scopes;
        this.clientPrincipal = clientPrincipal;
        this.additionalParameters = additionalParameters;
    }

    /**
     * 获取 OAuth2 客户端名称（用于登录日志 appName）
     *
     * @return 客户端名称；客户端名称为空时取客户端标识，仍为空时取当前服务配置的应用名称
     */
    public String getClientName() {
        if (clientPrincipal instanceof OAuth2ClientAuthenticationToken clientAuthenticationToken) {
            RegisteredClient registeredClient = clientAuthenticationToken.getRegisteredClient();
            if (Objects.nonNull(registeredClient)) {
                if (StringUtils.hasText(registeredClient.getClientName())) {
                    return registeredClient.getClientName();
                }
                if (StringUtils.hasText(registeredClient.getClientId())) {
                    return registeredClient.getClientId();
                }
            }
        }
        return SpringContextUtils
                .getConfigProperties()
                .map(XhtConfigProperties::getAppName)
                .orElse(null);
    }

}