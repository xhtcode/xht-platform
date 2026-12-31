package com.xht.auth.authentication.dao;

import com.xht.auth.authentication.entity.IdpAuthorizationConsentEntity;
import com.xht.framework.mybatis.repository.MapperRepository;

import java.util.List;

/**
 * 授权确认信息数据访问接口
 *
 * @author xht
 **/
public interface IdpAuthorizationConsentDao extends MapperRepository<IdpAuthorizationConsentEntity, Long> {

    /**
     * 根据授权确认信息id删除拥有的授权确认信息
     *
     * @param id            授权确认信息id
     * @param principalName 主体名称
     */
    void removeByIdAndPrincipalName(Long id, String principalName);

    /**
     * 根据注册客户端id和主体名称删除授权确认信息
     * @param registeredClientId 注册客户端id
     * @param principalName 主体名称
     */
    void removeByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);

    /**
     * 根据注册客户端id和主体名称查询授权确认信息
     * @param registeredClientId 注册客户端id
     * @param principalName 主体名称
     * @return 授权确认信息
     */
    List<IdpAuthorizationConsentEntity> findByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);

    /**
     * 根据主体名称查询授权确认信息
     * @param principalName 主体名称
     * @return 授权确认信息
     */
    List<IdpAuthorizationConsentEntity> findByPrincipalName(String principalName);

}
