package com.xht.framework.mybatis.repository;

import com.xht.framework.core.repository.CrudRepository;

import java.io.Serializable;

/**
 * Mapper 仓库接口，提供基于 MyBatis-Plus 的通用数据访问能力。
 * 扩展自 CrudRepository，提供更丰富的数据库操作方法。
 *
 * @param <T> 实体类型
 * @author xht
 **/
public interface MapperRepository<T, ID extends Serializable> extends CrudRepository<T, ID> {

}
