package com.xht.auth.authentication.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.xht.auth.authentication.dao.IdpThirdAccountDao;
import com.xht.auth.authentication.dao.mapper.IdpThirdAccountMapper;
import com.xht.auth.authentication.entity.IdpThirdAccountEntity;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * 描述： 第三方账号DAO实现类
 *
 * @author xht
 **/
@Slf4j
@Repository
@RequiredArgsConstructor
public class IdpThirdAccountDaoImpl extends MapperRepositoryImpl<IdpThirdAccountMapper, IdpThirdAccountEntity> implements IdpThirdAccountDao {

    /**
     * 根据openid查询
     *
     * @param openid 第三方账号的openid
     * @return 第三方账号信息
     */
    @Override
    public IdpThirdAccountEntity findByOpenid(String openid) {
        LambdaQueryWrapper<IdpThirdAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpThirdAccountEntity::getOpenId, openid);
        return getOne(queryWrapper);
    }

    /**
     * 获取主键字段名
     *
     * @return 主键字段名
     */
    @Override
    protected SFunction<IdpThirdAccountEntity, ?> getFieldId() {
        return IdpThirdAccountEntity::getId;
    }

}
