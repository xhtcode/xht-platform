package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.response.IdpAuthorizationConsentResponse;
import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;

import java.util.List;

/**
 * 授权确认信息服务
 *
 * @author xht
 **/
public interface IdpAuthorizationConsentService {
    /**
     * 获取授权确认信息
     *
     * @param clientId 客户端id
     * @param scope    请求的授权范围，多个以空格分隔
     * @param state    授权请求状态参数，提交授权时原样带回
     * @param userCode 设备码授权流程中的用户码
     * @return 授权确认信息
     */
    Oauth2ConsentVO getConsentInfo(String clientId, String scope, String state, String userCode);

    /**
     * 根据用户名查询授权确认信息
     *
     * @param userName 用户名
     * @return 授权确认信息
     */
    List<IdpAuthorizationConsentResponse> findByUserName(String userName);

    /**
     * 根据授权确认信息id删除拥有的授权确认信息
     *
     * @param id            授权确认信息id
     * @param principalName 主体名称
     */
    void removeByIdAndPrincipalName(Long id, String principalName);

}
