package com.xht.auth.security.web.authentication.qr;

import com.xht.auth.security.core.userdetails.XhtPostAuthenticationChecks;
import com.xht.auth.security.core.userdetails.XhtPreAuthenticationChecks;
import com.xht.auth.security.web.authentication.AbstractXhtLoginConfigurer;
import com.xht.auth.security.web.authentication.qr.filter.XhtQrCodeLoginFilter;
import com.xht.auth.security.web.authentication.qr.manager.AbstractQrManager;
import com.xht.auth.security.web.authentication.qr.provider.XhtQrCodeLoginAuthenticationProvider;
import com.xht.framework.security.core.userdetails.BasicUserDetailsService;
import com.xht.framework.utils.AssertUtils;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 扫码登录配置
 *
 * @author xht
 */
@Slf4j
@Setter
public class XhtQrCodeLoginConfigurer extends AbstractXhtLoginConfigurer<XhtQrCodeLoginConfigurer> {

    protected AbstractQrManager qrDataManager;

    protected AuthenticationSuccessHandler successHandler;

    protected AuthenticationFailureHandler failureHandler;

    protected BasicUserDetailsService userDetailsService;

    @Override
    public void init(HttpSecurity http) {
        AssertUtils.notNull(this.qrDataManager, "qrDataManager cannot be null");
        AssertUtils.notNull(this.successHandler, "successHandler cannot be null");
        AssertUtils.notNull(this.failureHandler, "failureHandler cannot be null");
        XhtQrCodeLoginAuthenticationProvider provider = new XhtQrCodeLoginAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPreAuthenticationChecks(new XhtPreAuthenticationChecks());
        provider.setPostAuthenticationChecks(new XhtPostAuthenticationChecks());
        http.authenticationProvider(provider);
    }

    @Override
    public void configure(HttpSecurity http) {
        log.debug("XhtQrCodeLoginConfigurer configure");
        XhtQrCodeLoginFilter loginFilter = new XhtQrCodeLoginFilter("/qrcode/query");
        loginFilter.setQrDataManager(qrDataManager);
        authenticationFilterAddInformation(http, loginFilter);
        http.addFilterBefore(postProcess(loginFilter), UsernamePasswordAuthenticationFilter.class);
    }


    public static XhtQrCodeLoginConfigurer qrCodeLogin() {
        return new XhtQrCodeLoginConfigurer();
    }

}