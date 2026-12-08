package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;
import com.xht.auth.authentication.service.IOauth2ConsentService;
import com.xht.framework.common.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * OAuth2 授权确认信息接口
 *
 * <p>为独立部署的同意页提供客户端信息与待授权 scope；
 * 用户确认后的授权提交仍由 Spring Authorization Server 的
 * {@code /oauth2/authorize} 端点处理。</p>
 *
 * @author xht
 **/
@RestController
@RequestMapping("/oauth2/authorization")
@RequiredArgsConstructor
public class Oauth2AuthorizationConsentController {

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
}
