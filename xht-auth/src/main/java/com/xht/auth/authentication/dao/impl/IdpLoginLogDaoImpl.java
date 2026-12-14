package com.xht.auth.authentication.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.auth.authentication.dao.IdpLoginLogDao;
import com.xht.auth.authentication.dao.mapper.IdpLoginLogMapper;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * 登录日志 Dao实现类
 *
 * @author xht
 **/
@Slf4j
@Repository
@RequiredArgsConstructor
public class IdpLoginLogDaoImpl extends MapperRepositoryImpl<IdpLoginLogMapper, IdpLoginLogEntity> implements IdpLoginLogDao {

    /**
     * 根据用户名查询登录日志
     *
     * @param page     分页参数
     * @param userName 用户名
     */
    @Override
    public Page<IdpLoginLogEntity> findPageByUserName(Page<IdpLoginLogEntity> page, String userName) {
        LambdaQueryWrapper<IdpLoginLogEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpLoginLogEntity::getUserName, userName);
        queryWrapper.orderByDesc(IdpLoginLogEntity::getLoginTime);
        return page(page, queryWrapper);
    }

    /**
     * 获取主键字段名
     *
     * @return 主键字段名
     */
    @Override
    protected SFunction<IdpLoginLogEntity, ?> getFieldId() {
        return IdpLoginLogEntity::getId;
    }

}
