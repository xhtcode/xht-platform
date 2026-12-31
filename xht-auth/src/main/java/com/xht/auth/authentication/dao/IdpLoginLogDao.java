package com.xht.auth.authentication.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.framework.mybatis.repository.MapperRepository;

/**
 * 登录日志 Dao
 *
 * @author xht
 **/
public interface IdpLoginLogDao extends MapperRepository<IdpLoginLogEntity, Long> {

    /**
     * 根据用户名查询登录日志
     *
     * @param page     分页参数
     * @param userName 用户名
     */
    Page<IdpLoginLogEntity> findPageByUserName(Page<IdpLoginLogEntity> page, String userName);

}
