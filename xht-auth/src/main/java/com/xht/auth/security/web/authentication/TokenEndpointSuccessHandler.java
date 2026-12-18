package com.xht.auth.security.web.authentication;

import com.xht.auth.security.LoginLogUtils;
import com.xht.framework.common.constant.StringConstant;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.oauth2.token.response.Oauth2TokenResponse;
import com.xht.framework.security.constant.TokenCustomizerIdConstant;
import com.xht.framework.utils.CollectionUtils;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.util.Assert;

import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;

/**
 * 描述 ：认证成功处理
 *
 * @author xht
 **/
@Slf4j
public class TokenEndpointSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuth2AuthorizationService authorizationService;

    public TokenEndpointSuccessHandler(OAuth2AuthorizationService authorizationService) {
        Assert.notNull(authorizationService, "authorizationService cannot be null");
        this.authorizationService = authorizationService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        log.debug("token 端点认证成功处理器");
        if (!(authentication instanceof OAuth2AccessTokenAuthenticationToken accessTokenAuthentication)) {
            log.error("{} must be of type {} but was {}", Authentication.class.getSimpleName(), OAuth2AccessTokenAuthenticationToken.class.getName(), authentication.getClass().getName());
            OAuth2Error error = new OAuth2Error(OAuth2ErrorCodes.SERVER_ERROR, "Unable to process the access token response.", null);
            throw new OAuth2AuthenticationException(error);
        }
        RegisteredClient registeredClient = accessTokenAuthentication.getRegisteredClient();
        String grantType = request.getParameter(TokenCustomizerIdConstant.GRANT_TYPE);
        OAuth2AccessToken accessToken = accessTokenAuthentication.getAccessToken();
        OAuth2RefreshToken refreshToken = accessTokenAuthentication.getRefreshToken();
        Map<String, Object> additionalParameters = accessTokenAuthentication.getAdditionalParameters();
        Oauth2TokenResponse tokenResponse = convertToTokenResponse(accessToken, refreshToken, additionalParameters);
        tokenResponse.setGrantType(grantType);
        boolean saveLog = true;
        String loginType = switch (grantType) {
            case "password" -> {
                yield LoginTypeEnum.PASSWORD.getValue();
            }
            case "phone" -> {
                yield LoginTypeEnum.PHONE.getValue();
            }
            default -> {
                saveLog = false;
                yield "未知" + grantType;
            }
        };
        String userName = resolveUserName(accessToken, accessTokenAuthentication);
        LoginLogUtils.saveTokenSuccessLog(request, grantType, registeredClient.getClientName(), userName, tokenResponse.getAccessToken());
        ServletUtils.writeJson(response, tokenResponse);
    }

    /**
     * 解析登录用户名
     * <p>OAuth2AccessTokenAuthenticationToken 的 principal 为客户端认证信息，
     * 其 getName() 返回的是客户端ID，因此需通过授权信息获取真实登录用户（principalName）</p>
     *
     * @param accessToken               访问令牌
     * @param accessTokenAuthentication 令牌端点认证结果
     * @return 登录用户名
     */
    private String resolveUserName(OAuth2AccessToken accessToken, OAuth2AccessTokenAuthenticationToken accessTokenAuthentication) {
        OAuth2Authorization authorization = authorizationService.findByToken(accessToken.getTokenValue(), OAuth2TokenType.ACCESS_TOKEN);
        if (Objects.nonNull(authorization) && StringUtils.hasText(authorization.getPrincipalName())) {
            return authorization.getPrincipalName();
        }
        log.warn("未获取到授权信息中的登录用户，clientId={}", accessTokenAuthentication.getName());
        return null;
    }

    /**
     * 构建token返回值
     *
     * @param accessToken          访问令牌
     * @param refreshToken         刷新令牌
     * @param additionalParameters 额外的参数
     * @return TokenResponse
     */
    private Oauth2TokenResponse convertToTokenResponse(OAuth2AccessToken accessToken, OAuth2RefreshToken refreshToken, Map<String, Object> additionalParameters) {
        Oauth2TokenResponse tokenResponse = new Oauth2TokenResponse();
        tokenResponse.setAccessToken(accessToken.getTokenValue());
        tokenResponse.setTokenType(accessToken.getTokenType().getValue());
        tokenResponse.setScopes(StringUtils.collectionToDelimitedString(accessToken.getScopes(), StringConstant.SPACE));
        if (Objects.nonNull(refreshToken)) {
            tokenResponse.setRefreshToken(refreshToken.getTokenValue());
        }
        tokenResponse.setExpiresIn(getExpiresIn(accessToken));
        if (!CollectionUtils.isEmpty(additionalParameters)) {
            tokenResponse.setAdditionalParameters(additionalParameters);
        }
        return tokenResponse;
    }


    /**
     * 获取token的过期时间
     *
     * @param accessToken token
     * @return token的过期时间
     */
    private static long getExpiresIn(OAuth2AccessToken accessToken) {
        if (Objects.nonNull(accessToken.getIssuedAt()) && Objects.nonNull(accessToken.getExpiresAt())) {
            return ChronoUnit.SECONDS.between(accessToken.getIssuedAt(), accessToken.getExpiresAt());
        }
        return -1;
    }

}
