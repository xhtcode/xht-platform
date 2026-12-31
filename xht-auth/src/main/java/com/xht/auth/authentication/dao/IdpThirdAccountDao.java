package com.xht.auth.authentication.dao;

import com.xht.auth.authentication.entity.IdpThirdAccountEntity;
import com.xht.framework.mybatis.repository.MapperRepository;

/**
 * 描述： 第三方账号DAO接口
 *
 * @author xht
 **/
public interface IdpThirdAccountDao extends MapperRepository<IdpThirdAccountEntity, Long> {

    /**
     * 根据openid查询
     *
     * @param openid 第三方账号的openid
     * @return 第三方账号信息
     */
    IdpThirdAccountEntity findByOpenid(String openid);

}
