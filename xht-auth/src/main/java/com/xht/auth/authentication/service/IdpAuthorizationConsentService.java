package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.response.IdpAuthorizationConsentResponse;

import java.util.List;

/**
 * 授权确认信息服务
 *
 * @author xht
 **/
public interface IdpAuthorizationConsentService {

    /**
     * 根据用户名查询授权确认信息
     * @param userName 用户名
     * @return 授权确认信息
     */
    List<IdpAuthorizationConsentResponse> findByUserName(String userName);

    /**
     * 根据注册客户端id删除授权确认信息
     * @param registeredClientId 注册客户端id
     * @param principalName 主体名称
     */
    void removeByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);

}
