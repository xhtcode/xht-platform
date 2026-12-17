package com.xht.auth.security.oauth2.server.authorization.phone;

import com.xht.auth.captcha.enums.CaptchaBusinessTypeEnum;
import com.xht.auth.captcha.service.ICaptchaService;
import com.xht.auth.constant.CustomAuthorizationGrantType;
import com.xht.auth.security.loginlock.ILoginLockService;
import com.xht.auth.security.oauth2.server.authorization.BasicAuthenticationProvider;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import com.xht.framework.security.core.userdetails.BasicUserDetailsService;
import com.xht.framework.security.domain.RequestUserBO;
import com.xht.framework.security.domain.RequestUserBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.util.Map;

/**
 * 密码授权类型认证提供者
 *
 * @author xht
 **/
@Slf4j
public class PhoneAuthenticationProvider extends BasicAuthenticationProvider {

    private final BasicUserDetailsService basicUserDetailsService;

    private final ICaptchaService iCaptchaService;

    public PhoneAuthenticationProvider(OAuth2AuthorizationService authorizationService,
                                       OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
                                       BasicUserDetailsService basicUserDetailsService,
                                       ICaptchaService iCaptchaService,
                                       ILoginLockService loginLockService) {
        super(authorizationService, tokenGenerator, loginLockService);
        this.basicUserDetailsService = basicUserDetailsService;
        this.iCaptchaService = iCaptchaService;
    }


    /**
     * 创建用户请求信息对象
     *
     * @param additionalParameters 附加参数
     * @return {@link RequestUserBO}
     */
    @Override
    protected RequestUserBO createRequestUserBO(Map<String, Object> additionalParameters) {
        return RequestUserBuilder.builder().phoneGrant(additionalParameters).build();
    }

    /**
     * 获取认证过的用户信息
     *
     * @param requestUserBO  用户请求信息
     * @param authentication 认证信息
     * @return 认证信息
     */
    @Override
    protected BasicUserDetails getAuthenticatedPrincipal(RequestUserBO requestUserBO, Authentication authentication) {
        iCaptchaService.checkCustomGrantType(requestUserBO.getCustomGrantType());
        iCaptchaService.checkPhoneCode(requestUserBO.getPhone(), requestUserBO.getPhoneCode(), CaptchaBusinessTypeEnum.OAUTH2);
        BasicUserDetails basicUserDetails = basicUserDetailsService.loadUserByUsername(getLoginUserName(requestUserBO), LoginTypeEnum.PHONE);
        basicUserDetailsService.validate(requestUserBO, basicUserDetails, false);
        iCaptchaService.removePhoneCode(requestUserBO.getPhone(), CaptchaBusinessTypeEnum.OAUTH2);
        return basicUserDetails;
    }

    /**
     * 获取登录账号（手机号模式为手机号）
     *
     * @param requestUserBO 用户请求信息
     * @return 登录账号
     */
    @Override
    protected String getLoginUserName(RequestUserBO requestUserBO) {
        return requestUserBO.getPhone();
    }

    /**
     * 获取登录类型
     *
     * @return 手机号登录
     */
    @Override
    protected LoginTypeEnum getLoginType() {
        return LoginTypeEnum.PHONE;
    }

    /**
     * 获取认证类型.
     *
     * @return 认证类型
     */
    @Override
    protected AuthorizationGrantType getGrantType() {
        return CustomAuthorizationGrantType.PHONE;
    }


    @Override
    public boolean supports(Class<?> authentication) {
        return PhoneAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
