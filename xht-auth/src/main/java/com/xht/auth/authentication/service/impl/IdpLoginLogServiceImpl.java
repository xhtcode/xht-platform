package com.xht.auth.authentication.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.auth.authentication.converter.IdpLoginLogPageConverter;
import com.xht.auth.authentication.dao.IdpLoginLogDao;
import com.xht.auth.authentication.domain.query.IdpLoginLogPageQuery;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.auth.authentication.service.IdpLoginLogService;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.oauth2.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 描述：登录日志服务
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class IdpLoginLogServiceImpl implements IdpLoginLogService {

    private final IdpLoginLogDao idpLoginLogDao;

    private final IdpLoginLogPageConverter idpLoginLogPageConverter;

    /**
     * 获取当前登录用户最近登录日志
     *
     * @param pageQuery 分页查询参数
     * @return 登录日志列表
     */
    @Override
    public PageResponse<IdpLoginLogResponse> getUserLoginLog(IdpLoginLogPageQuery pageQuery) {
        Page<IdpLoginLogEntity> page = PageTool.getPage(pageQuery);
        Page<IdpLoginLogEntity> loginLogPage = idpLoginLogDao.findPageByUserName(page, SecurityUtils.getUserName());
        return idpLoginLogPageConverter.toResponse(loginLogPage);
    }
}
