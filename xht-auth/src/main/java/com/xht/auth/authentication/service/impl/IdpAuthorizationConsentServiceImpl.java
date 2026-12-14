package com.xht.auth.authentication.service.impl;

import com.xht.auth.authentication.converter.IdpAuthorizationConsentConverter;
import com.xht.auth.authentication.dao.IdpAuthorizationConsentDao;
import com.xht.auth.authentication.domain.response.IdpAuthorizationConsentResponse;
import com.xht.auth.authentication.entity.IdpAuthorizationConsentEntity;
import com.xht.auth.authentication.service.IdpAuthorizationConsentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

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
     * 根据注册客户端id删除授权确认信息
     *
     * @param registeredClientId 注册客户端id
     * @param principalName      主体名称
     */
    @Override
    public void removeByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName) {
        sysOauth2AuthorizationConsentDao.removeByRegisteredClientIdAndPrincipalName(registeredClientId, principalName);
    }

}
