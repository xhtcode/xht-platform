package com.xht.auth.authentication.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.xht.auth.authentication.dao.IdpAuthorizationConsentDao;
import com.xht.auth.authentication.dao.mapper.IdpAuthorizationConsentMapper;
import com.xht.auth.authentication.entity.IdpAuthorizationConsentEntity;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author xht
 **/
@Slf4j
@Repository
@RequiredArgsConstructor
public class IdpAuthorizationConsentDaoImpl extends MapperRepositoryImpl<IdpAuthorizationConsentMapper, IdpAuthorizationConsentEntity> implements IdpAuthorizationConsentDao {

    /**
     * 获取主键字段名
     *
     * @return 主键字段名
     */
    @Override
    protected SFunction<IdpAuthorizationConsentEntity, ?> getFieldId() {
        return IdpAuthorizationConsentEntity::getId;
    }

    /**
     * 根据授权确认信息id删除拥有的授权确认信息
     *
     * @param id            授权确认信息id
     * @param principalName 主体名称
     */
    @Override
    public void removeByIdAndPrincipalName(Long id, String principalName) {
        LambdaQueryWrapper<IdpAuthorizationConsentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpAuthorizationConsentEntity::getId, id);
        queryWrapper.eq(IdpAuthorizationConsentEntity::getPrincipalName, principalName);
        remove(queryWrapper);
    }

    /**
     * 根据注册客户端id和主体名称删除授权确认信息
     *
     * @param registeredClientId 注册客户端id
     * @param principalName      主体名称
     */
    @Override
    public void removeByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName) {
        LambdaQueryWrapper<IdpAuthorizationConsentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpAuthorizationConsentEntity::getRegisteredClientId, registeredClientId);
        queryWrapper.eq(IdpAuthorizationConsentEntity::getPrincipalName, principalName);
        remove(queryWrapper);
    }

    /**
     * 根据注册客户端id和主体名称查询授权确认信息
     *
     * @param registeredClientId 注册客户端id
     * @param principalName      主体名称
     * @return 授权确认信息
     */
    @Override
    public List<IdpAuthorizationConsentEntity> findByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName) {
        LambdaQueryWrapper<IdpAuthorizationConsentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpAuthorizationConsentEntity::getRegisteredClientId, registeredClientId);
        queryWrapper.eq(IdpAuthorizationConsentEntity::getPrincipalName, principalName);
        return list(queryWrapper);
    }

    /**
     * 根据主体名称查询授权确认信息
     *
     * @param principalName 主体名称
     * @return 授权确认信息
     */
    @Override
    public List<IdpAuthorizationConsentEntity> findByPrincipalName(String principalName) {
        LambdaQueryWrapper<IdpAuthorizationConsentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpAuthorizationConsentEntity::getPrincipalName, principalName);
        return list(queryWrapper);
    }

}
