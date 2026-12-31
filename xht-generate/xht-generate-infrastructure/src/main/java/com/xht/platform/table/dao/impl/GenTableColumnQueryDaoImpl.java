package com.xht.platform.table.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.platform.table.dao.GenTableColumnQueryDao;
import com.xht.platform.table.dao.mapper.GenTableColumnQueryMapper;
import com.xht.platform.table.entity.GenTableColumnQueryEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author xht
 **/
@Slf4j
@Repository
public class GenTableColumnQueryDaoImpl extends MapperRepositoryImpl<GenTableColumnQueryMapper, GenTableColumnQueryEntity, Long> implements GenTableColumnQueryDao {

    /**
     * 根据表ID查询字段信息
     *
     * @param tableId 表ID
     * @return 字段信息
     */
    @Override
    public List<GenTableColumnQueryEntity> findByTableId(Long tableId) {
        LambdaQueryWrapper<GenTableColumnQueryEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(GenTableColumnQueryEntity::getTableId, tableId)
                .orderByAsc(GenTableColumnQueryEntity::getSortOrder);
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 根据表ID查询字段信息
     *
     * @param tableIds 表ID
     * @return 字段信息
     */
    @Override
    public List<GenTableColumnQueryEntity> findByTableId(List<Long> tableIds) {
        LambdaQueryWrapper<GenTableColumnQueryEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .in(GenTableColumnQueryEntity::getTableId, tableIds)
                .orderByAsc(GenTableColumnQueryEntity::getSortOrder);
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 根据表ID删除字段信息
     *
     * @param tableId 表ID
     */
    @Override
    public void deleteByTableId(Long tableId) {
        LambdaQueryWrapper<GenTableColumnQueryEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GenTableColumnQueryEntity::getTableId, tableId);
        baseMapper.delete(queryWrapper);
    }

}
