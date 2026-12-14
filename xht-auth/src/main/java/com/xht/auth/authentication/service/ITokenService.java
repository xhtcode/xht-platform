package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;

import java.util.List;

/**
 * 令牌服务接口
 *
 * @author xht
 **/
public interface ITokenService {

    /**
     * 获取当前登录用户最近登录日志
     *
     * @return 登录日志列表（最近10条）
     */
    List<IdpLoginLogResponse> getUserLoginLog();

    /**
     * 检查令牌有效性
     *
     * @param token 令牌
     */
    void checkToken(String token);

    /**
     * 删除令牌
     *
     * @param token 令牌
     */
    void removeToken(String token);

}
