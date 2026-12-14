package com.xht.auth.authentication.dao.mapper;

import com.xht.auth.authentication.entity.IdpAccountEntity;
import com.xht.framework.mybatis.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 描述 ： IDP 账号 Mapper
 * <p>
 * 所有查询默认排除已逻辑删除的记录（del_flag = 0）。
 *
 * @author xht
 **/
@Mapper
public interface IdpAccountMapper extends BaseMapperX<IdpAccountEntity> {
}
