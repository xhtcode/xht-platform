package com.xht.auth.configuration.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Oauth2属性
 *
 * @author xht
 **/
@Data
@Component
@ConfigurationProperties(prefix = "xht.oauth2")
public class XhtOauth2Properties {

    /**
     * 认证服务器地址
     */
    private String issuer;
    
    /**
     * 允许的跨域域名
     */
    private List<String> allowedOrigins;

    /**
     * 授权服务器
     */
    private final AuthorizationServer authorizationServer = new AuthorizationServer();

    @Data
    public static class AuthorizationServer {

        /**
         * 登录页
         */
        private String loginPage;

        /**
         * 退出登录地址
         */
        private String logoutUrl;

        /**
         * 表单登录地址
         */
        private String formLoginUrl;

        /**
         * 手机号登录地址
         */
        private String phoneLoginUrl;

        /**
         * 授权页面
         */
        private String consentPage;

    }

}
