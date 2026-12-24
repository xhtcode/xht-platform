package com.xht.auth.configuration;

import com.xht.auth.captcha.service.ICaptchaService;
import com.xht.auth.configuration.properties.RememberMeProperties;
import com.xht.auth.configuration.properties.XhtLoginProperties;
import com.xht.auth.configuration.properties.XhtOauth2Properties;
import com.xht.auth.constant.AuthorizationConstant;
import com.xht.auth.security.web.IdpAuthenticationEntryPoint;
import com.xht.auth.security.web.authentication.AuthorizationServerFailureHandler;
import com.xht.auth.security.web.authentication.AuthorizationServerSuccessHandler;
import com.xht.auth.security.web.authentication.form.XhtFormLoginConfigurer;
import com.xht.auth.security.web.authentication.logout.XhtLogoutSuccessHandler;
import com.xht.auth.security.web.authentication.phone.XhtPhoneLoginConfigurer;
import com.xht.auth.security.web.authentication.qr.XhtQrCodeLoginConfigurer;
import com.xht.auth.security.web.authentication.qr.manager.AbstractQrManager;
import com.xht.auth.security.web.authentication.session.XhtSessionLimit;
import com.xht.auth.security.web.savedrequest.IdpRequestCache;
import com.xht.framework.common.domain.R;
import com.xht.framework.oauth2.filter.TraceIdRequestFilter;
import com.xht.framework.security.configurers.CustomAuthorizeHttpRequestsConfigurer;
import com.xht.framework.security.core.userdetails.BasicUserDetailsService;
import com.xht.framework.security.properties.PermitAllUrlProperties;
import com.xht.framework.security.web.XhtAuthenticationEntryPoint;
import com.xht.framework.security.web.access.XhtAccessDeniedHandler;
import com.xht.framework.utils.ServletUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.session.DisableEncodeUrlFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

/**
 * 描述: spring security 自动配置
 *
 * @author xht
 **/
@Slf4j
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityAutoConfiguration {

    private final BasicUserDetailsService basicUserDetailsService;

    private final XhtOauth2Properties xhtOauth2Properties;

    private final PermitAllUrlProperties permitAllUrlProperties;

    private final BearerTokenResolver bearerTokenResolver;

    private final PersistentTokenRepository persistentTokenRepository;

    private final RememberMeProperties rememberMeProperties;

    private final XhtLoginProperties xhtLoginProperties;

    private final AbstractQrManager qrDataManager;

    private final ICaptchaService iCaptchaService;

    private final OpaqueTokenIntrospector opaqueTokenIntrospector;

    /**
     * 配置默认的安全过滤器链
     * <p>
     * 该方法是Spring Security的核心配置，设置了以下安全策略：
     *
     * @param http HttpSecurity对象，用于配置Web安全设置
     * @return 构建完成的SecurityFilterChain实例
     * @throws Exception 当配置过程中出现错误时抛出异常
     */
    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        XhtOauth2Properties.AuthorizationServer authorizationServer = xhtOauth2Properties.getAuthorizationServer();
        AuthenticationSuccessHandler successHandler = new AuthorizationServerSuccessHandler();
        AuthenticationFailureHandler failureHandler = new AuthorizationServerFailureHandler();
        CustomAuthorizeHttpRequestsConfigurer requestsConfigurer = new CustomAuthorizeHttpRequestsConfigurer(permitAllUrlProperties);
        // 开启CORS配置，配合下边的CorsConfigurationSource配置实现跨域配置
        http.cors(Customizer.withDefaults());
        // 禁用csrf
        http.csrf(AbstractHttpConfigurer::disable);
        http.authorizeHttpRequests(requestsConfigurer);
        // 默认 /logout 会占用 GET /logout，与 Vue 路由冲突，统一改由 /api/logout 与 /connect/logout 处理
        http.logout(AbstractHttpConfigurer::disable);
        http.formLogin(AbstractHttpConfigurer::disable);
        http.httpBasic(AbstractHttpConfigurer::disable);
        http.oauth2ResourceServer(configurer -> {
            configurer.opaqueToken(opaqueTokenConfigurer -> opaqueTokenConfigurer.introspector(opaqueTokenIntrospector));
            configurer.authenticationEntryPoint(new XhtAuthenticationEntryPoint());
            configurer.bearerTokenResolver(bearerTokenResolver);
        });
        http.exceptionHandling(handlingConfigurer -> {
            handlingConfigurer.accessDeniedHandler(new XhtAccessDeniedHandler());// 请求未授权的接口
        });
        http.exceptionHandling(exceptions -> exceptions
                // 浏览器直接访问授权端点时跳转登录页，原始请求由 RequestCache 保存。
                // 用相对路径实现，避免反代/端口映射下跳到后端自身地址（见类注释）
                .defaultAuthenticationEntryPointFor(
                        new IdpAuthenticationEntryPoint(AuthorizationConstant.LOGIN_PAGE_URL_PATH),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
        http.logout(logoutConfigurer -> {
            logoutConfigurer.logoutUrl(authorizationServer.getLogoutUrl());
            logoutConfigurer.deleteCookies("JSESSIONID");
            logoutConfigurer.invalidateHttpSession(true);
            logoutConfigurer.clearAuthentication(true);
            logoutConfigurer.logoutSuccessHandler(new XhtLogoutSuccessHandler());
        });
        http.sessionManagement(sessionConfigurer -> {
            sessionConfigurer.sessionFixation().changeSessionId();
            sessionConfigurer.sessionConcurrency(configurer -> {
                configurer.maxSessionsPreventsLogin(false);// 设置false 新登录踢掉旧登陆
                configurer.maximumSessions(new XhtSessionLimit());
                configurer.expiredSessionStrategy(event -> {
                    HttpServletResponse response = event.getResponse();
                    ServletUtils.writeJson(response, R.error().msg("你的账号在异地登录，请重新登录！").build());
                });
            });
        });
        http.rememberMe(rememberMeConfigurer -> {
            rememberMeConfigurer.rememberMeParameter(rememberMeProperties.getParameter());
            rememberMeConfigurer.rememberMeCookieName(rememberMeProperties.getCookieName());
            rememberMeConfigurer.tokenValiditySeconds(rememberMeProperties.getTokenValiditySeconds().intValue());
            rememberMeConfigurer.userDetailsService(basicUserDetailsService);
            rememberMeConfigurer.tokenRepository(persistentTokenRepository);
        });
        http.with(XhtQrCodeLoginConfigurer.qrCodeLogin(), configurer -> {
            configurer.setLoginSuccessHandler(successHandler);
            configurer.setLoginFailureHandler(failureHandler);
            configurer.setUserDetailsService(basicUserDetailsService);
            configurer.setQrDataManager(qrDataManager);
            configurer.setSuccessHandler(successHandler);
            configurer.setFailureHandler(failureHandler);
        });
        XhtLoginProperties.FormLoginProperties formLogin = xhtLoginProperties.getForm();
        http.with(XhtFormLoginConfigurer.formLogin(formLogin.getLoginUrl()), configurer -> {
            configurer.setLoginSuccessHandler(successHandler);
            configurer.setLoginFailureHandler(failureHandler);
            configurer.setUserDetailsService(basicUserDetailsService);
            configurer.setICaptchaService(iCaptchaService);
            configurer.setUsernameParameter(formLogin.getUsernameParameter());
            configurer.setPasswordParameter(formLogin.getPasswordParameter());
            configurer.setCaptchaKeyParameter(formLogin.getCaptchaKeyParameter());
            configurer.setCaptchaCodeParameter(formLogin.getCaptchaCodeParameter());
            configurer.setAgreementParameter(formLogin.getAgreementParameter());
        });
        XhtLoginProperties.PhoneLogin phoneLogin = xhtLoginProperties.getPhone();
        http.with(XhtPhoneLoginConfigurer.phoneLogin(phoneLogin.getLoginUrl()), configurer -> {
            configurer.setLoginSuccessHandler(successHandler);
            configurer.setLoginFailureHandler(failureHandler);
            configurer.setUserDetailsService(basicUserDetailsService);
            configurer.setICaptchaService(iCaptchaService);
            configurer.setPhoneParameter(phoneLogin.getPhoneParameter());
            configurer.setPhoneCodeParameter(phoneLogin.getPhoneCodeParameter());
            configurer.setAgreementParameter(phoneLogin.getAgreementParameter());
        });
        http.oauth2Login(AbstractHttpConfigurer::disable);
        http.addFilterBefore(new TraceIdRequestFilter(), DisableEncodeUrlFilter.class);
        return http.build();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /**
     * 请求缓存：保存被拦截的原始授权请求，供登录成功后回跳。
     *
     * <p>两个必要的定制见 {@link IdpRequestCache}：
     * 跳过 {@code /api/**} 这类接口请求，并关闭 Spring Security 6.4 起默认追加的
     * {@code continue} 参数（否则回跳的授权地址会带脏参数）。
     *
     * @return 请求缓存
     */
    @Bean
    public RequestCache requestCache() {
        return new IdpRequestCache();
    }
}
