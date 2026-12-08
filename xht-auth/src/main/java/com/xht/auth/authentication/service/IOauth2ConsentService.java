package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.vo.Oauth2ConsentVO;

/**
 * OAuth2 授权确认服务
 *
 * @author xht
 **/
public interface IOauth2ConsentService {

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
}
