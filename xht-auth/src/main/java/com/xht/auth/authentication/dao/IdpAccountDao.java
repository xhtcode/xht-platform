package com.xht.auth.authentication.dao;

import com.xht.auth.authentication.entity.IdpAccountEntity;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.mybatis.repository.MapperRepository;

/**
 * 描述： IDP 账号主表数据访问层
 *
 * @author xht
 **/
public interface IdpAccountDao extends MapperRepository<IdpAccountEntity> {

    /**
     * 根据用户名和登录类型查询用户信息
     *
     * @param userName  用户名
     * @param loginType 登录类型
     * @return 用户信息
     */
    IdpAccountEntity findByUsernameAndLoginType(String userName, LoginTypeEnum loginType);

    /**
     * 根据手机号判断用户是否存在
     *
     * @param userMobile 用户手机号
     * @return true：存在；false：不存在
     */
    boolean existsUserMobile(String userMobile);

}
