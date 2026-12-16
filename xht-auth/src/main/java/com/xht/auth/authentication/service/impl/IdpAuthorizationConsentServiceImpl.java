package com.xht.auth.authentication.service.impl;

import com.xht.auth.authentication.converter.IdpAuthorizationConsentConverter;
import com.xht.auth.authentication.dao.IdpAuthorizationConsentDao;
import com.xht.auth.authentication.domain.response.IdpAuthorizationConsentResponse;
import com.xht.auth.authentication.domain.response.SysOauth2ClientScopeResponse;
import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;
import com.xht.auth.authentication.entity.IdpAuthorizationConsentEntity;
import com.xht.auth.authentication.service.IdpAuthorizationConsentService;
import com.xht.framework.oauth2.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * 默认授权确认信息服务实现类
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class IdpAuthorizationConsentServiceImpl implements IdpAuthorizationConsentService {

    private final IdpAuthorizationConsentDao sysOauth2AuthorizationConsentDao;

    private final IdpAuthorizationConsentConverter idpAuthorizationConsentConverter;

    private final RegisteredClientRepository registeredClientRepository;

    /**
     * 常见 OIDC / OAuth2 授权范围描述
     */
    private static final Map<String, String> SCOPE_DESCRIPTIONS = Map.of(
            OidcScopes.PROFILE, "访问你的基本资料",
            "user_info", "访问你的基本资料",
            OidcScopes.EMAIL, "访问你的邮箱地址",
            OidcScopes.PHONE, "访问你的手机号",
            OidcScopes.ADDRESS, "访问你的地址信息"
    );

    /**
     * 获取授权确认信息
     *
     * @param clientId 客户端id
     * @param scope    请求的授权范围，多个以空格分隔
     * @param state    授权请求状态参数，提交授权时原样带回
     * @param userCode 设备码授权流程中的用户码
     * @return 授权确认信息
     */
    @Override
    public Oauth2ConsentVO getConsentInfo(String clientId, String scope, String state, String userCode) {
        RegisteredClient registeredClient = registeredClientRepository.findByClientId(clientId);
        if (registeredClient == null) {
            throwError(OAuth2ErrorCodes.INVALID_REQUEST, OAuth2ParameterNames.CLIENT_ID, "客户端不存在或未注册");
        }

        // 去重并保持授权服务器给出的 scope 顺序
        Set<String> requestedScopes = new LinkedHashSet<>(Arrays.asList(scope.split(" ")));
        assert registeredClient != null;
        Set<String> registeredScopes = registeredClient.getScopes();
        List<SysOauth2ClientScopeResponse> resultScopes = new ArrayList<>();
        for (String requestedScope : requestedScopes) {
            if (!StringUtils.hasText(requestedScope)) {
                continue;
            }
            if (!registeredScopes.contains(requestedScope)) {
                throwError(OAuth2ErrorCodes.INVALID_SCOPE, OAuth2ParameterNames.SCOPE,
                        String.format("客户端未注册授权范围`%s`", requestedScope));
            }
            // openid 是 OIDC 协议标识，不作为用户可见的授权项
            if (OidcScopes.OPENID.equals(requestedScope)) {
                continue;
            }
            SysOauth2ClientScopeResponse response = new SysOauth2ClientScopeResponse();
            response.setScopeName(requestedScope);
            response.setScopeDesc(SCOPE_DESCRIPTIONS.getOrDefault(requestedScope, requestedScope));
            response.setValue(Boolean.TRUE);
            resultScopes.add(response);
        }

        Oauth2ConsentVO consentVO = new Oauth2ConsentVO();
        consentVO.setUsername(SecurityUtils.getUserName());
        consentVO.setClientId(clientId);
        consentVO.setClientName(registeredClient.getClientName());
        consentVO.setState(state);
        consentVO.setUserCode(userCode);
        consentVO.setScopes(resultScopes);
        return consentVO;
    }

    /**
     * 抛出 OAuth2 参数异常
     *
     * @param errorCode     错误码
     * @param parameterName 参数名称
     * @param errorMessage  错误描述
     */
    private static void throwError(String errorCode, String parameterName, String errorMessage) {
        OAuth2Error error = new OAuth2Error(errorCode,
                String.format("OAuth 2.0 Parameter: %s", parameterName), null);
        throw new OAuth2AuthenticationException(error, errorMessage);
    }

    /**
     * 根据用户名查询授权确认信息
     *
     * @param userName 用户名
     * @return 授权确认信息
     */
    @Override
    public List<IdpAuthorizationConsentResponse> findByUserName(String userName) {
        List<IdpAuthorizationConsentEntity> entityList = sysOauth2AuthorizationConsentDao.findByPrincipalName(userName);
        return idpAuthorizationConsentConverter.toResponse(entityList);
    }

    /**
     * 根据授权确认信息id删除拥有的授权确认信息
     *
     * @param id            授权确认信息id
     * @param principalName 主体名称
     */
    @Override
    public void removeByIdAndPrincipalName(Long id, String principalName) {
        sysOauth2AuthorizationConsentDao.removeByIdAndPrincipalName(id, principalName);
    }

}
