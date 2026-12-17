package com.xht.auth.authentication.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.xht.auth.authentication.dao.IdpRegisteredClientDao;
import com.xht.auth.authentication.dao.mapper.IdpRegisteredClientMapper;
import com.xht.auth.authentication.domain.form.IdpRegisteredClientForm;
import com.xht.auth.authentication.domain.query.IdpRegisteredClientQuery;
import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.auth.constant.AuthorizationConstant;
import com.xht.framework.cache.repository.RedisRepository;
import com.xht.framework.cache.utils.Keys;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.framework.oauth2.enums.Oauth2ClientAutoApproveEnum;
import com.xht.framework.utils.AssertUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.xht.framework.mybatis.constant.MapperConstant.JACKSON_TYPE_HANDLER;

/**
 * 描述：客户端管理
 *
 * @author xht
 **/
@Slf4j
@Repository
@RequiredArgsConstructor
public class IdpRegisteredClientDaoImpl extends MapperRepositoryImpl<IdpRegisteredClientMapper, IdpRegisteredClientEntity> implements IdpRegisteredClientDao {

    private final RedisRepository redisRepository;

    /**
     * 根据客户端id查询客户端信息
     *
     * @param clientId 客户端标识
     * @return 客户端信息
     */
    @Override
    public IdpRegisteredClientEntity findClientDetailsById(String clientId) {
        AssertUtils.hasText(clientId, "客户端id不能为空");
        String key = Keys.createKey(AuthorizationConstant.OAUTH2_CLIENT_KEY_PREFIX, clientId);
        IdpRegisteredClientEntity entity = redisRepository.get(key);
        if (Objects.isNull(entity)) {
            LambdaQueryWrapper<IdpRegisteredClientEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(IdpRegisteredClientEntity::getClientId, clientId);
            entity = getOne(queryWrapper);
        }
        if (Objects.nonNull(entity)) {
            redisRepository.set(key, entity, Keys.randomExpire(100, 300), TimeUnit.SECONDS);
        }
        return entity;
    }

    /**
     * 更新OAuth2客户端信息
     *
     * @param oauth2Id 客户端ID
     * @param form     客户端修改信息
     */
    @Override
    public void updateFormRequest(Long oauth2Id, IdpRegisteredClientForm form) {
        LambdaUpdateWrapper<IdpRegisteredClientEntity> updateWrapper = new LambdaUpdateWrapper<>();
        // @formatter:off
        updateWrapper
                .set(condition(form.getClientId()), IdpRegisteredClientEntity::getClientId, form.getClientId())
                .set(condition(form.getClientSecretExpiresAt()), IdpRegisteredClientEntity::getClientSecretExpiresAt, form.getClientSecretExpiresAt())
                .set(condition(form.getClientName()), IdpRegisteredClientEntity::getClientName, form.getClientName())
                .set(condition(form.getClientAuthenticationMethods()), IdpRegisteredClientEntity::getClientAuthenticationMethods, form.getClientAuthenticationMethods(), JACKSON_TYPE_HANDLER)
                .set(condition(form.getAuthorizationGrantTypes()), IdpRegisteredClientEntity::getAuthorizationGrantTypes, form.getAuthorizationGrantTypes(), JACKSON_TYPE_HANDLER)
                .set(condition(form.getRedirectUris()), IdpRegisteredClientEntity::getRedirectUris, form.getRedirectUris(), JACKSON_TYPE_HANDLER)
                .set(condition(form.getScopes()), IdpRegisteredClientEntity::getScopes, form.getScopes(), JACKSON_TYPE_HANDLER)
                .set(condition(form.getAccessTokenValidity()), IdpRegisteredClientEntity::getAccessTokenValidity, form.getAccessTokenValidity())
                .set(condition(form.getRefreshTokenValidity()), IdpRegisteredClientEntity::getRefreshTokenValidity, form.getRefreshTokenValidity())
                .set(IdpRegisteredClientEntity::getAutoApprove, Objects.requireNonNullElse(Oauth2ClientAutoApproveEnum.of(form.getAutoApprove()), Oauth2ClientAutoApproveEnum.NO))
                .set(IdpRegisteredClientEntity::getRemark, form.getRemark());
        // @formatter:on
        updateWrapper.eq(IdpRegisteredClientEntity::getId, oauth2Id);
        update(updateWrapper);
    }

    /**
     * 根据客户端ID修改客户端密钥
     *
     * @param id           客户端ID
     * @param clientSecret 密钥
     */
    @Override
    public void updateClientSecret(Long id, String clientSecret) {
        LambdaUpdateWrapper<IdpRegisteredClientEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(IdpRegisteredClientEntity::getClientSecret, clientSecret);
        updateWrapper.eq(IdpRegisteredClientEntity::getId, id);
        update(updateWrapper);
    }

    /**
     * 判断客户端标识是否存在
     *
     * @param clientId 客户端标识
     * @param id       排除的客户端ID
     * @return 是否存在 true：存在 false：不存在
     */
    @Override
    public Boolean existsByClientId(String clientId, Long id) {
        LambdaQueryWrapper<IdpRegisteredClientEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpRegisteredClientEntity::getClientId, clientId);
        queryWrapper.ne(Objects.nonNull(id), IdpRegisteredClientEntity::getId, id);
        return SqlHelper.retBool(count(queryWrapper));
    }

    /**
     * 分页查询OAuth2客户端
     *
     * @param page  分页信息
     * @param query 查询参数
     * @return 分页结果
     */
    @Override
    public Page<IdpRegisteredClientEntity> findPageList(Page<IdpRegisteredClientEntity> page, IdpRegisteredClientQuery query) {
        LambdaQueryWrapper<IdpRegisteredClientEntity> queryWrapper = new LambdaQueryWrapper<>();
        // @formatter:off
        queryWrapper.select(
                IdpRegisteredClientEntity::getId,
                IdpRegisteredClientEntity::getClientId,
                IdpRegisteredClientEntity::getClientIdIssuedAt,
                IdpRegisteredClientEntity::getClientSecretExpiresAt,
                IdpRegisteredClientEntity::getClientName,
                IdpRegisteredClientEntity::getClientAuthenticationMethods,
                IdpRegisteredClientEntity::getAuthorizationGrantTypes,
                IdpRegisteredClientEntity::getPostLogoutRedirectUris,
                IdpRegisteredClientEntity::getRedirectUris,
                IdpRegisteredClientEntity::getScopes,
                IdpRegisteredClientEntity::getAccessTokenValidity,
                IdpRegisteredClientEntity::getRefreshTokenValidity,
                IdpRegisteredClientEntity::getAutoApprove,
                IdpRegisteredClientEntity::getRemark
        );
        // @formatter:on
        queryWrapper.like(condition(query.getClientId()), IdpRegisteredClientEntity::getClientId, query.getClientId());
        queryWrapper.like(condition(query.getClientName()), IdpRegisteredClientEntity::getClientName, query.getClientName());
        return page(page, queryWrapper);
    }

    /**
     * 清除客户端缓存
     *
     * @param clientId 客户端标识
     */
    @Override
    public void evictClientCache(String clientId) {
        if (Objects.isNull(clientId)) {
            return;
        }
        String key = Keys.createKey(AuthorizationConstant.OAUTH2_CLIENT_KEY_PREFIX, clientId);
        redisRepository.delete(key);
    }

    /**
     * 获取主键字段名
     *
     * @return 主键字段名
     */
    @Override
    protected SFunction<IdpRegisteredClientEntity, ?> getFieldId() {
        return IdpRegisteredClientEntity::getId;
    }

}
