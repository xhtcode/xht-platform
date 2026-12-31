package com.xht.framework.mybatis.repository.impl;

import com.xht.framework.core.ConditionPredicate;
import com.xht.framework.mybatis.mapper.BaseMapperX;
import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.framework.mybatis.repository.wrapper.WrapperBuilder;
import com.xht.framework.utils.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 自定义 Mapper 接口实现类
 *
 * @author xht
 **/
@Slf4j
public abstract class MapperRepositoryImpl<M extends BaseMapperX<T>, T, ID extends Serializable> implements MapperRepository<T, ID>, WrapperBuilder<T>, ConditionPredicate {

    @Autowired
    protected M baseMapper;

    /**
     * 默认批量操作 batchSize
     */
    protected static final int DEFAULT_SAVE_BATCH_SIZE = 100;

    /**
     * 单次 IN 查询的最大参数个数，超过后分批查询合并结果
     */
    protected static final int IN_QUERY_BATCH_SIZE = 1000;


    /**
     * 保存单个实体（新增/合并由具体实现策略决定）
     *
     * @param entity 待持久化实体
     */
    @Override
    public void save(T entity) {
        baseMapper.insert(entity);
    }

    /**
     * 批量保存实体集合
     *
     * @param entities 实体集合
     */
    @Override
    public void saveBatch(Collection<T> entities) {
        baseMapper.insert(entities);
    }

    /**
     * 根据主键删除实体
     *
     * @param id 主键标识
     */
    @Override
    public void deleteById(ID id) {
        baseMapper.deleteById(id);
    }

    /**
     * 删除所有实体。
     */
    @Override
    public void deleteAll() {
        baseMapper.delete(createLambdaQuery());
    }

    /**
     * 更新实体
     *
     * @param entity 待更新实体
     */
    @Override
    public void updateById(T entity) {
        baseMapper.updateById(entity);
    }

    /**
     * 根据主键判断实体是否存在
     *
     * @param id 主键标识
     * @return 实体是否存在
     */
    @Override
    public boolean existsById(ID id) {
        if (Objects.isNull(id)) {
            return false;
        }
        return baseMapper.existsById(id);
    }

    /**
     * 根据主键查询实体
     *
     * @param id 主键标识
     * @return 实体，不存在返回 null
     */
    @Override
    public T findById(ID id) {
        return baseMapper.selectById(id);
    }

    /**
     * 查询全部实体
     *
     * @return 实体列表
     */
    @Override
    public List<T> findAll() {
        return baseMapper.selectList(createLambdaQuery());
    }

    /**
     * 返回具有指定 ID 的所有该类型实例。
     *
     * @param ids 主键列表
     * @return 实体列表
     */
    @Override
    public List<T> findByIdIn(Collection<ID> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return baseMapper.selectByIds(ids);
    }

    /**
     * 统计实体总记录数
     *
     * @return 记录行数
     */
    @Override
    public long count() {
        return baseMapper.selectCount(createLambdaQuery());
    }

}
