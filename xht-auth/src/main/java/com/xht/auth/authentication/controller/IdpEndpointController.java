package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;
import com.xht.auth.authentication.service.IOauth2ConsentService;
import com.xht.framework.common.domain.R;
import com.xht.framework.oauth2.utils.SecurityUtils;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 描述： idp 端点 controller
 *
 * <p>前端产物已内置到本服务（classpath:/static）同源托管，页面地址不再需要转发到外部入口，
 * 原“把后端端口上的页面请求转到对外入口”的映射已移除；未认证访问由安全链的
 * {@code IdpAuthenticationEntryPoint} 统一下发 302 到相对路径 {@code /login}。</p>
 *
 * @author xht
 **/
@Slf4j
@RestController
@RequestMapping("/idp")
@RequiredArgsConstructor
public class IdpEndpointController {

    private final IOauth2ConsentService oauth2ConsentService;

    /**
     * 获取授权确认信息
     *
     * @param clientId 客户端id
     * @param scope    请求的授权范围，多个以空格分隔
     * @param state    授权请求状态参数
     * @param userCode 设备码授权流程中的用户码
     * @return 授权确认信息
     */
    @GetMapping("/consent/info")
    public R<Oauth2ConsentVO> getConsentInfo(
            @RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientId,
            @RequestParam(OAuth2ParameterNames.SCOPE) String scope,
            @RequestParam(OAuth2ParameterNames.STATE) String state,
            @RequestParam(name = OAuth2ParameterNames.USER_CODE, required = false) String userCode) {
        return R.ok().build(oauth2ConsentService.getConsentInfo(clientId, scope, state, userCode));
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/userinfo")
    public R<BasicUserDetails> getUserInfo() {
        return R.ok().build(SecurityUtils.getUser());
    }

}
