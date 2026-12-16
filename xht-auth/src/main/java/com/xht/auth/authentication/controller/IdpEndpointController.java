package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.response.IdpAuthorizationConsentResponse;
import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;
import com.xht.auth.authentication.service.IdpAuthorizationConsentService;
import com.xht.framework.common.domain.R;
import com.xht.framework.oauth2.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
@RequestMapping("/idp/authorization")
@RequiredArgsConstructor
public class IdpEndpointController {


    private final IdpAuthorizationConsentService idpAuthorizationConsentService;

    /**
     * 获取授权确认信息
     *
     * @param clientId 客户端id
     * @param scope    请求的授权范围，多个以空格分隔
     * @param state    授权请求状态参数
     * @param userCode 设备码授权流程中的用户码
     * @return 授权确认信息
     */
    @GetMapping("/info")
    public R<Oauth2ConsentVO> getConsentInfo(
            @RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientId,
            @RequestParam(OAuth2ParameterNames.SCOPE) String scope,
            @RequestParam(OAuth2ParameterNames.STATE) String state,
            @RequestParam(name = OAuth2ParameterNames.USER_CODE, required = false) String userCode) {
        return R.ok().build(idpAuthorizationConsentService.getConsentInfo(clientId, scope, state, userCode));
    }

    /**
     * 根据用户名查询授权确认信息
     *
     * @return 授权确认信息
     */
    @Operation(summary = "根据用户名查询授权确认信息")
    @GetMapping("/current")
    public R<List<IdpAuthorizationConsentResponse>> findByUserName() {
        String userName = SecurityUtils.getUserName();
        return R.ok().build(idpAuthorizationConsentService.findByUserName(userName));
    }

    /**
     * 根据授权确认信息id删除拥有的授权确认信息
     *
     * @param id 授权确认信息id
     * @return 删除结果
     */
    @Operation(summary = "根据授权确认信息id删除拥有的授权确认信息")
    @DeleteMapping("/current/{id}")
    public R<Void> removeMyByRegisteredClientId(@PathVariable Long id) {
        String userName = SecurityUtils.getUserName();
        idpAuthorizationConsentService.removeByIdAndPrincipalName(id, userName);
        return R.ok().build();
    }

}
