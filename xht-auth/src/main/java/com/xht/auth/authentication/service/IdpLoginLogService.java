package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.query.IdpLoginLogPageQuery;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.framework.common.domain.response.PageResponse;

/**
 * 描述： 登录日志服务
 *
 * @author xht
 **/
public interface IdpLoginLogService {

    /**
     * 获取当前登录用户最近登录日志
     *
     * @param pageQuery 分页查询参数
     * @return 登录日志列表
     */
    PageResponse<IdpLoginLogResponse> getUserLoginLog(IdpLoginLogPageQuery pageQuery);

}
