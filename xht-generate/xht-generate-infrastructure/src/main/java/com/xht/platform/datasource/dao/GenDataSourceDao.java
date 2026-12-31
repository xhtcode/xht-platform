package com.xht.platform.datasource.dao;

import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.datasource.domain.form.GenDataSourceForm;
import com.xht.platform.datasource.domain.query.GenDataSourceQuery;
import com.xht.platform.datasource.entity.GenDataSourceEntity;

import java.util.List;


/**
 * 数据源管理 Dao
 *
 * @author xht
 **/
public interface GenDataSourceDao extends MapperRepository<GenDataSourceEntity, Long> {

    /**
     * 更新数据源信息
     *
     * @param form 数据源信息
     */
    void updateFormRequest(GenDataSourceForm form);

    /**
     * 分页查询数据源
     *
     * @param query 数据源查询请求参数
     * @return 数据源分页信息
     */
    List<GenDataSourceEntity> findList(GenDataSourceQuery query);


}
