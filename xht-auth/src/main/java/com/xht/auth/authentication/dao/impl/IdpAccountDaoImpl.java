package com.xht.auth.authentication.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.xht.auth.authentication.dao.IdpAccountDao;
import com.xht.auth.authentication.dao.mapper.IdpAccountMapper;
import com.xht.auth.authentication.entity.IdpAccountEntity;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.framework.utils.AssertUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Objects;

/**
 * 描述： IDP 账号主表数据访问层实现类
 *
 * @author xht
 **/
@Slf4j
@Repository
@RequiredArgsConstructor
public class IdpAccountDaoImpl extends MapperRepositoryImpl<IdpAccountMapper, IdpAccountEntity> implements IdpAccountDao {

    /**
     * 根据用户名和登录类型查询用户信息
     *
     * @param userName  用户名
     * @param loginType 登录类型
     * @return 用户信息
     */
    @Override
    public IdpAccountEntity findByUsernameAndLoginType(String userName, LoginTypeEnum loginType) {
        AssertUtils.hasText(userName, "用户名不能为空");
        LoginTypeEnum loginTypeEnum = Objects.requireNonNullElse(loginType, LoginTypeEnum.PASSWORD);
        log.debug("根据用户名和登录类型查询用户信息 userName:{}, loginType:{}", userName, loginTypeEnum);
        LambdaQueryWrapper<IdpAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Objects.equals(loginTypeEnum, LoginTypeEnum.PASSWORD), IdpAccountEntity::getUserName, userName);
        queryWrapper.eq(Objects.equals(loginTypeEnum, LoginTypeEnum.PHONE), IdpAccountEntity::getUserMobile, userName);
        return getOne(queryWrapper);
    }

    /**
     * 根据手机号判断用户是否存在
     *
     * @param userMobile 用户手机号
     * @return true：存在；false：不存在
     */
    @Override
    public boolean existsUserMobile(String userMobile) {
        LambdaQueryWrapper<IdpAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IdpAccountEntity::getUserMobile, userMobile);
        return exists(queryWrapper);
    }


    /**
     * 获取主键字段名
     *
     * @return 主键字段名
     */
    @Override
    protected SFunction<IdpAccountEntity, ?> getFieldId() {
        return IdpAccountEntity::getId;
    }

}
