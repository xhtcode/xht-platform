package com.xht.framework.core.repository;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 描述：增删改查的Repository接口
 *
 * @author xht
 **/
public interface CrudRepository<T, ID extends Serializable> extends IRepository<T, ID> {

    /**
     * 保存单个实体（新增/合并由具体实现策略决定）
     *
     * @param entity 待持久化实体
     */
    void save(T entity);

    /**
     * 批量保存实体集合
     *
     * @param entities 实体集合
     */
    void saveBatch(Collection<T> entities);

    /**
     * 根据主键删除实体
     *
     * @param id 主键标识
     */
    void deleteById(ID id);

    /**
     * 删除所有实体。
     */
    void deleteAll();

    /**
     * 更新实体
     *
     * @param entity 待更新实体
     */
    void updateById(T entity);

    /**
     * 根据主键判断实体是否存在
     *
     * @param id 主键标识
     * @return 实体是否存在
     */
    boolean existsById(ID id);

    /**
     * 根据主键查询实体
     *
     * @param id 主键标识
     * @return 实体，不存在返回 null
     */
    T findById(ID id);

    /**
     * 根据主键查询实体，返回 Optional 包装，规避空指针
     *
     * @param id 主键标识
     * @return 包含实体的 Optional，无数据返回 empty
     */
    default Optional<T> findByIdOptional(ID id) {
        return Optional.ofNullable(findById(id));
    }

    /**
     * 查询全部实体
     *
     * @return 实体列表
     */
    List<T> findAll();

    /**
     * 返回具有指定 ID 的所有该类型实例。
     *
     * @param ids 主键列表
     * @return 实体列表
     */
    List<T> findByIdIn(Collection<ID> ids);

    /**
     * 统计实体总记录数
     *
     * @return 记录行数
     */
    long count();

}
