package com.xht.auth.authentication.dao;

import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.framework.mybatis.repository.MapperRepository;

/**
 * 描述：客户端管理
 *
 * @author xht
 **/
public interface IdpRegisteredClientDao extends MapperRepository<IdpRegisteredClientEntity> {

    /**
     * 根据客户端id查询客户端信息
     *
     * @param clientId 客户端标识
     * @return 客户端信息
     */
    IdpRegisteredClientEntity findClientDetailsById(String clientId);
}
