package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.query.IdpLoginLogPageQuery;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.domain.response.IdpUserResponse;
import com.xht.framework.common.domain.response.PageResponse;

/**
 * 描述： 第三方账号服务接口
 *
 * @author xht
 **/
public interface IdpUserService {

    /**
     * 获取当前登录的用户信息
     *
     * @return 用户信息
     */
    IdpUserResponse getCurrentUserInfo();

    /**
     * 获取当前登录用户 的登录日志
     *
     * @param pageQuery 分页查询参数
     * @return 登录日志分页信息
     */
    PageResponse<IdpLoginLogResponse> getCurrentUserLoginLogs(IdpLoginLogPageQuery pageQuery);
}
