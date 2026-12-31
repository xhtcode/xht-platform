package com.xht.platform.table.dao;

import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.table.entity.GenTableColumnQueryEntity;

import java.util.List;

/**
 * @author xht
 **/
public interface GenTableColumnQueryDao extends MapperRepository<GenTableColumnQueryEntity, Long> {

    /**
     * 根据表ID查询字段信息
     *
     * @param tableId 表ID
     * @return 字段信息
     */
    List<GenTableColumnQueryEntity> findByTableId(Long tableId);

    /**
     * 根据表ID查询字段信息
     *
     * @param tableIds 表ID
     * @return 字段信息
     */
    List<GenTableColumnQueryEntity> findByTableId(List<Long> tableIds);

    /**
     * 根据表ID删除字段信息
     *
     * @param tableId 表ID
     */
    void deleteByTableId(Long tableId);

}
