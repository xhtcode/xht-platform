package com.xht.auth.security.oauth2.server.authorization;

import com.xht.auth.security.LoginLogUtils;
import com.xht.auth.security.loginlock.ILoginLockService;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import com.xht.framework.security.domain.RequestUserBO;
import com.xht.framework.utils.CollectionUtils;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.util.ObjectUtils;

import java.security.Principal;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 描述 ：抽象认证处理器
 *
 * @author xht
 **/
@Slf4j
public abstract class AbstractAuthenticationProvider implements AuthenticationProvider {

    protected static final String ERROR_URI = "https://datatracker.ietf.org/doc/html/rfc6749#section-5.2";

    protected static final OAuth2TokenType ID_TOKEN_TOKEN_TYPE = new OAuth2TokenType(OidcParameterNames.ID_TOKEN);

    protected final OAuth2AuthorizationService authorizationService;

    protected final OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator;

    protected final ILoginLockService loginLockService;

    public AbstractAuthenticationProvider(OAuth2AuthorizationService authorizationService, OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator, ILoginLockService loginLockService) {
        this.authorizationService = authorizationService;
        this.tokenGenerator = tokenGenerator;
        this.loginLockService = loginLockService;
    }

    @Override
    public final Authentication authenticate(Authentication authentication) throws AuthenticationException {
        AbstractAuthenticationToken authenticationToken = (AbstractAuthenticationToken) authentication;
        UsernamePasswordAuthenticationToken principal;
        RequestUserBO requestUserBO = null;
        try {
            requestUserBO = createRequestUserBO(authenticationToken.getAdditionalParameters());
            // 校验账号是否处于登录锁定期（锁定期内直接拒绝，不再校验密码）
            checkLoginLocked(getLoginUserName(requestUserBO));
            BasicUserDetails userDetails = getAuthenticatedPrincipal(requestUserBO, authentication);
            principal = UsernamePasswordAuthenticationToken.authenticated(userDetails, userDetails.getUsername(), userDetails.getAuthorities());
            principal.setDetails(authentication.getDetails());
            if (!principal.isAuthenticated()) {
                throw new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST, "用户名或密码错误", ERROR_URI));
            }
            OAuth2ClientAuthenticationToken clientPrincipal = getAuthenticatedClientElseThrowInvalidClient(authenticationToken);
            RegisteredClient registeredClient = clientPrincipal.getRegisteredClient();
            if (Objects.isNull(registeredClient)) {
                throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_CLIENT);
            }
            if (!registeredClient.getAuthorizationGrantTypes().contains(authenticationToken.getGrantType())) {
                throw new OAuth2AuthenticationException(OAuth2ErrorCodes.UNAUTHORIZED_CLIENT);
            }
            // 验证scope
            Set<String> authorizedScopes = getAuthorizedScopes(registeredClient, authenticationToken.getScopes());
            // @formatter:off
            OAuth2Authorization.Builder authorizationBuilder = OAuth2Authorization.withRegisteredClient(registeredClient)
                    .authorizedScopes(authorizedScopes)
                    .principalName(principal.getName())
                    .authorizationGrantType(getGrantType())
                    .attribute(Principal.class.getName(), principal.getPrincipal())
                    ;
            DefaultOAuth2TokenContext.Builder tokenContextBuilder = DefaultOAuth2TokenContext.builder()
                    .registeredClient(registeredClient)
                    .principal(principal)
                    .authorizationServerContext(AuthorizationServerContextHolder.getContext())
                    .authorizedScopes(authorizedScopes)
                    .authorizationGrantType(getGrantType())
                    .authorizationGrant(clientPrincipal);
            // @formatter:on
            OAuth2AccessToken accessToken = generateAccessToken(tokenContextBuilder, authorizationBuilder);
            OAuth2RefreshToken refreshToken = generateOAuth2RefreshToken(tokenContextBuilder, authorizationBuilder, tokenGenerator, clientPrincipal, registeredClient);
            OidcIdToken oidcIdToken = null;
            if (authorizedScopes.contains(OidcScopes.OPENID)) {
                oidcIdToken = generateOidcIdToken(tokenContextBuilder, authorizationBuilder, tokenGenerator);
            }
            Map<String, Object> additionalParameters = new HashMap<>(1);
            if (Objects.nonNull(oidcIdToken)) {
                additionalParameters.put(OidcParameterNames.ID_TOKEN, oidcIdToken.getTokenValue());
            }
            // Save the OAuth2Authorization
            authorizationBuilder.id(principal.getName());
            OAuth2Authorization authorization = authorizationBuilder.build();
            this.authorizationService.save(authorization);
            // 登录成功后清除失败次数与锁定状态
            clearLoginLock(getLoginUserName(requestUserBO));
            OAuth2AccessTokenAuthenticationToken result = new OAuth2AccessTokenAuthenticationToken(registeredClient, clientPrincipal, accessToken, refreshToken, additionalParameters);
            saveSuccessLoginLog(requestUserBO, result);
            return result;
        } catch (OAuth2AuthenticationException e) {
            saveFailLoginLog(requestUserBO, resolveOAuth2ErrorMessage(e));
            recordLoginFailure(requestUserBO, e);
            throw new OAuth2AuthenticationException(e.getError(), e);
        } catch (Exception e) {
            saveFailLoginLog(requestUserBO, e.getMessage());
            recordLoginFailure(requestUserBO, e);
            OAuth2Error oAuth2Error = new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST, e.getMessage(), ERROR_URI);
            throw new OAuth2AuthenticationException(oAuth2Error, e);
        }
    }

    /**
     * 检查账号是否处于登录锁定期
     *
     * @param userName 登录账号
     */
    private void checkLoginLocked(String userName) {
        if (StringUtils.isEmpty(userName)) {
            return;
        }
        if (Objects.nonNull(this.loginLockService)) {
            this.loginLockService.checkLocked(userName);
        }
    }

    /**
     * 登录成功后清除失败次数与锁定状态
     *
     * @param userName 登录账号
     */
    private void clearLoginLock(String userName) {
        if (StringUtils.isEmpty(userName)) {
            return;
        }
        try {
            if (Objects.nonNull(this.loginLockService)) {
                this.loginLockService.clear(userName);
            }
        } catch (Exception e) {
            log.warn("清除登录锁定状态异常, userName={}", userName, e);
        }
    }

    /**
     * 记录登录失败次数（仅凭据错误/账号不存在计入，与页面登录口径一致）
     *
     * @param requestUserBO 用户请求信息
     * @param e             认证异常
     */
    private void recordLoginFailure(RequestUserBO requestUserBO, Exception e) {
        if (Objects.isNull(requestUserBO) || !isCredentialFailure(e)) {
            return;
        }
        String userName = getLoginUserName(requestUserBO);
        if (StringUtils.isEmpty(userName)) {
            return;
        }
        try {
            if (Objects.nonNull(this.loginLockService)) {
                this.loginLockService.recordFailure(userName);
            }
        } catch (Exception ex) {
            log.warn("记录登录失败次数异常, userName={}", userName, ex);
        }
    }

    /**
     * 判断异常是否属于凭据错误或账号不存在
     * <p>
     * BasicUserDetailsService.validate 会把凭据异常、账号状态异常统一包装为 UsernameNotFoundException，
     * 因此需沿 cause 链判断：BadCredentials 或 UserNotFound 计入失败次数，Locked/Disabled/Expired 等账号状态异常不计入。
     *
     * @param throwable 异常
     * @return true-计入登录失败次数；false-不计入
     */
    private boolean isCredentialFailure(Throwable throwable) {
        Throwable current = throwable;
        while (Objects.nonNull(current)) {
            if (current instanceof BadCredentialsException) {
                return true;
            }
            if (current instanceof LockedException || current instanceof DisabledException
                    || current instanceof AccountExpiredException || current instanceof CredentialsExpiredException) {
                return false;
            }
            if (current instanceof UsernameNotFoundException && Objects.isNull(current.getCause())) {
                return true;
            }
            Throwable cause = current.getCause();
            if (Objects.equals(cause, current)) {
                break;
            }
            current = cause;
        }
        return false;
    }

    /**
     * 保存登录成功日志（密码模式、手机号模式）
     *
     * @param requestUserBO       用户请求信息
     * @param authenticationToken 认证结果
     */
    private void saveSuccessLoginLog(RequestUserBO requestUserBO, OAuth2AccessTokenAuthenticationToken authenticationToken) {
        if (Objects.isNull(requestUserBO)) {
            return;
        }
        String userName = getLoginUserName(requestUserBO);
        try {
            OAuth2AccessToken accessToken = authenticationToken.getAccessToken();
            Map<String, Object> responseInfo = new LinkedHashMap<>();
            if (Objects.nonNull(accessToken)) {
                responseInfo.put("access_token", accessToken.getTokenValue());
                responseInfo.put("token_type", accessToken.getTokenType().getValue());
                responseInfo.put("scopes", accessToken.getScopes());
                if (Objects.nonNull(accessToken.getIssuedAt()) && Objects.nonNull(accessToken.getExpiresAt())) {
                    responseInfo.put("expires_in", Duration.between(accessToken.getIssuedAt(), accessToken.getExpiresAt()).getSeconds());
                }
            }
            OAuth2RefreshToken refreshToken = authenticationToken.getRefreshToken();
            if (Objects.nonNull(refreshToken)) {
                responseInfo.put("refresh_token", refreshToken.getTokenValue());
            }
            if (!CollectionUtils.isEmpty(authenticationToken.getAdditionalParameters())) {
                responseInfo.put("additional_parameters", authenticationToken.getAdditionalParameters());
            }
            HttpServletRequest request = ServletUtils.getHttpServletRequest();
            String accessTokenValue = Objects.nonNull(accessToken) ? accessToken.getTokenValue() : null;
            LoginLogUtils.saveTokenSuccessLog(request, userName, getLoginType(), accessTokenValue, responseInfo);
        } catch (Exception e) {
            log.warn("保存登录成功日志异常, userName={}", userName, e);
        }
    }

    /**
     * 保存登录失败日志（密码模式、手机号模式）
     *
     * @param requestUserBO 用户请求信息
     * @param errorMessage  登录失败原因
     */
    private void saveFailLoginLog(RequestUserBO requestUserBO, String errorMessage) {
        if (Objects.isNull(requestUserBO)) {
            return;
        }
        String userName = getLoginUserName(requestUserBO);
        try {
            LoginLogUtils.saveTokenErrorLog(ServletUtils.getHttpServletRequest(), userName, getLoginType(), errorMessage);
        } catch (Exception e) {
            log.warn("保存登录失败日志异常, userName={}", userName, e);
        }
    }

    /**
     * 解析OAuth2认证异常信息
     *
     * @param e OAuth2认证异常
     * @return 失败原因
     */
    private String resolveOAuth2ErrorMessage(OAuth2AuthenticationException e) {
        String description = Objects.nonNull(e.getError()) ? e.getError().getDescription() : null;
        return StringUtils.hasText(description) ? description : StringUtils.emptyToDefault(e.getMessage(), "登录失败");
    }

    /**
     * 获取已认证的客户端
     *
     * @param authentication 认证信息
     * @return 已认证的客户端
     */
    protected final OAuth2ClientAuthenticationToken getAuthenticatedClientElseThrowInvalidClient(Authentication authentication) {
        OAuth2ClientAuthenticationToken clientPrincipal = null;
        if (OAuth2ClientAuthenticationToken.class.isAssignableFrom(authentication.getPrincipal().getClass())) {
            clientPrincipal = (OAuth2ClientAuthenticationToken) authentication.getPrincipal();
        }
        if (clientPrincipal != null && clientPrincipal.isAuthenticated()) {
            return clientPrincipal;
        }
        throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_CLIENT);
    }

    /**
     * 获取认证过的scope
     *
     * @param registeredClient 客户端
     * @param requestedScopes  请求中的scope
     * @return 认证过的scope
     */
    protected final Set<String> getAuthorizedScopes(RegisteredClient registeredClient, Set<String> requestedScopes) {
        // Default to configured scopes
        Set<String> authorizedScopes = registeredClient.getScopes();
        if (!ObjectUtils.isEmpty(requestedScopes)) {
            Set<String> unauthorizedScopes = requestedScopes.stream()
                    .filter(requestedScope -> !registeredClient.getScopes().contains(requestedScope))
                    .collect(Collectors.toSet());
            if (!ObjectUtils.isEmpty(unauthorizedScopes)) {
                throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_SCOPE);
            }
            authorizedScopes = new LinkedHashSet<>(requestedScopes);
        }

        if (log.isTraceEnabled()) {
            log.trace("Validated token request parameters");
        }
        return authorizedScopes;
    }

    /**
     * 生成 Access token
     *
     * @param tokenContextBuilder  oauth2token 构建
     * @param authorizationBuilder oauth2 认证构建 {@link OAuth2Authorization.Builder}
     * @return {@link OAuth2AccessToken}
     */
    protected final OAuth2AccessToken generateAccessToken(DefaultOAuth2TokenContext.Builder tokenContextBuilder, OAuth2Authorization.Builder authorizationBuilder) {
        // ----- Access token -----
        OAuth2TokenContext tokenContext = tokenContextBuilder.tokenType(OAuth2TokenType.ACCESS_TOKEN).build();
        OAuth2Token generatedAccessToken = tokenGenerator.generate(tokenContext);
        if (generatedAccessToken == null) {
            OAuth2Error error = new OAuth2Error(OAuth2ErrorCodes.SERVER_ERROR,
                    "The token generator failed to generate the access token.", ERROR_URI);
            throw new OAuth2AuthenticationException(error);
        }
        OAuth2AccessToken accessToken = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER,
                generatedAccessToken.getTokenValue(), generatedAccessToken.getIssuedAt(),
                generatedAccessToken.getExpiresAt(), tokenContext.getAuthorizedScopes());
        if (generatedAccessToken instanceof ClaimAccessor) {
            authorizationBuilder
                    .token(accessToken, (metadata) ->
                            metadata.put(OAuth2Authorization.Token.CLAIMS_METADATA_NAME, ((ClaimAccessor) generatedAccessToken).getClaims()
                            ));
        } else {
            authorizationBuilder.accessToken(accessToken);
        }
        return accessToken;
    }

    /**
     * 生成 Refresh token
     *
     * @param tokenContextBuilder  oauth2token 构建
     * @param authorizationBuilder oauth2 认证构建 {@link OAuth2Authorization.Builder}
     * @param tokenGenerator       token 生成策略{@link OAuth2TokenGenerator}
     * @param clientPrincipal      {@link OAuth2ClientAuthenticationToken}
     * @param registeredClient     {@link RegisteredClient}
     * @return {@link OAuth2RefreshToken}
     */
    protected final OAuth2RefreshToken generateOAuth2RefreshToken(DefaultOAuth2TokenContext.Builder tokenContextBuilder, OAuth2Authorization.Builder authorizationBuilder, OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
                                                                  OAuth2ClientAuthenticationToken clientPrincipal,
                                                                  RegisteredClient registeredClient) {
        // ----- Refresh token -----
        OAuth2RefreshToken refreshToken = null;
        if (registeredClient.getAuthorizationGrantTypes().contains(AuthorizationGrantType.REFRESH_TOKEN) &&
                // Do not issue refresh token to public client
                !clientPrincipal.getClientAuthenticationMethod().equals(ClientAuthenticationMethod.NONE)) {
            OAuth2TokenContext tokenContext = tokenContextBuilder.tokenType(OAuth2TokenType.REFRESH_TOKEN).build();
            OAuth2Token generatedRefreshToken = tokenGenerator.generate(tokenContext);
            if (!(generatedRefreshToken instanceof OAuth2RefreshToken)) {
                OAuth2Error error = new OAuth2Error(OAuth2ErrorCodes.SERVER_ERROR,
                        "The token generator failed to generate the refresh token.", ERROR_URI);
                throw new OAuth2AuthenticationException(error);
            }
            refreshToken = (OAuth2RefreshToken) generatedRefreshToken;
            authorizationBuilder.refreshToken(refreshToken);
        }
        return refreshToken;
    }


    /**
     * 创建oidc Token
     *
     * @param tokenContextBuilder  oauth2token 构建
     * @param authorizationBuilder oauth2 认证构建 {@link OAuth2Authorization.Builder}
     * @param tokenGenerator       token 生成策略{@link OAuth2TokenGenerator}
     * @return {@link OidcIdToken}
     */
    protected final OidcIdToken generateOidcIdToken(DefaultOAuth2TokenContext.Builder tokenContextBuilder,
                                                    OAuth2Authorization.Builder authorizationBuilder,
                                                    OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator) {
        DefaultOAuth2TokenContext tokenContext = tokenContextBuilder
                .tokenType(ID_TOKEN_TOKEN_TYPE)
                // ID令牌定制器可能需要访问访问令牌、刷新令牌
                .authorization(authorizationBuilder.build())
                .build();
        OAuth2Token generatedIdToken =
                Optional.ofNullable(tokenGenerator.generate(tokenContext))
                        .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.SERVER_ERROR, "The token generator failed to generate the ID token.", ERROR_URI)));
        if (!(generatedIdToken instanceof Jwt)) {
            OAuth2Error error = new OAuth2Error(OAuth2ErrorCodes.SERVER_ERROR,
                    "The token generator failed to generate the ID token.", ERROR_URI);
            throw new OAuth2AuthenticationException(error);
        }
        // 生成id_token
        OidcIdToken idToken =
                new OidcIdToken(generatedIdToken.getTokenValue(), generatedIdToken.getIssuedAt(),
                        generatedIdToken.getExpiresAt(), ((Jwt) generatedIdToken).getClaims());
        authorizationBuilder.token(idToken, (metadata) -> metadata
                .put(OAuth2Authorization.Token.CLAIMS_METADATA_NAME, idToken.getClaims()));
        return idToken;
    }

    /**
     * 创建用户请求信息对象
     *
     * @param additionalParameters 附加参数
     * @return {@link RequestUserBO}
     */
    protected abstract RequestUserBO createRequestUserBO(Map<String, Object> additionalParameters);

    /**
     * 获取认证过的用户信息
     *
     * @param requestUserBO  用户请求信息
     * @param authentication 认证信息
     * @return 认证信息
     */
    protected abstract BasicUserDetails getAuthenticatedPrincipal(final RequestUserBO requestUserBO, final Authentication authentication);

    /**
     * 获取登录账号（用于记录登录日志）
     *
     * @param requestUserBO 用户请求信息
     * @return 登录账号
     */
    protected abstract String getLoginUserName(RequestUserBO requestUserBO);

    /**
     * 获取登录类型（用于记录登录日志）
     *
     * @return 登录类型
     */
    protected abstract LoginTypeEnum getLoginType();

    /**
     * 获取认证类型.
     *
     * @return 认证类型
     */
    protected abstract AuthorizationGrantType getGrantType();

}
