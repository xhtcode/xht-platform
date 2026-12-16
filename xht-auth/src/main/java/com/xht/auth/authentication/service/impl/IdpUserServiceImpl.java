package com.xht.auth.authentication.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.auth.authentication.converter.IdpLoginLogPageConverter;
import com.xht.auth.authentication.dao.IdpLoginLogDao;
import com.xht.auth.authentication.domain.query.IdpLoginLogPageQuery;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.domain.response.IdpUserResponse;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.auth.authentication.service.IdpUserService;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.oauth2.utils.SecurityUtils;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 描述： 第三方账号服务实现类
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class IdpUserServiceImpl implements IdpUserService {

    private final IdpLoginLogDao idpLoginLogDao;

    private final IdpLoginLogPageConverter idpLoginLogPageConverter;

    /**
     * 获取当前登录的用户信息
     *
     * @return 用户信息
     */
    @Override
    public IdpUserResponse getCurrentUserInfo() {
        BasicUserDetails user = SecurityUtils.getUser();
        IdpUserResponse response = new IdpUserResponse();
        response.setUserId(user.getUserId());
        response.setUserName(user.getUsername());
        response.setNickName(user.getNickName());
        response.setUserMobile(user.getUserMobile());
        response.setUserEmail(user.getUserEmail());
        response.setUserStatus(user.getUserStatus());
        response.setIdCard(user.getIdCard());
        response.setRealName(user.getRealName());
        response.setDataSource(user.getDataSource());
        response.setUserAvatar(user.getUserAvatar());
        return response;
    }

    /**
     * 获取当前登录用户 的登录日志
     *
     * @param pageQuery 分页查询参数
     * @return 登录日志分页信息
     */
    @Override
    public PageResponse<IdpLoginLogResponse> getCurrentUserLoginLogs(IdpLoginLogPageQuery pageQuery) {
        Page<IdpLoginLogEntity> page = PageTool.getPage(pageQuery);
        Page<IdpLoginLogEntity> loginLogPage = idpLoginLogDao.findPageByUserName(page, SecurityUtils.getUserName());
        return idpLoginLogPageConverter.toResponse(loginLogPage);
    }
}
