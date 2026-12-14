package com.xht.auth.authentication.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.xht.auth.authentication.dao.IdpRegisteredClientDao;
import com.xht.auth.authentication.dao.mapper.IdpRegisteredClientMapper;
import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.auth.constant.AuthorizationConstant;
import com.xht.framework.cache.repository.RedisRepository;
import com.xht.framework.cache.utils.Keys;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.framework.utils.AssertUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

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
        if (Objects.nonNull(entity)){
            redisRepository.set(key, entity, Keys.randomExpire(100, 300), TimeUnit.SECONDS);
        }
        return entity;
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
