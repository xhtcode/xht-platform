package com.xht.platform.dict.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.dict.domain.form.SysDictForm;
import com.xht.platform.dict.domain.query.SysDictQuery;
import com.xht.platform.dict.entity.SysDictEntity;

import java.util.List;

/**
 * 系统字典管理
 *
 * @author xht
 **/
public interface SysDictDao extends MapperRepository<SysDictEntity, Long> {

    /**
     * 修改系统字典
     *
     * @param dictId           字典id
     * @param form             系统字典修改参数
     * @param updateItemStatus 是否更新字典项状态
     */
    void updateRequest(Long dictId, SysDictForm form, boolean updateItemStatus);

    /**
     * 根据字典ID和字典项编码检查是否存在相同的字典项编码
     *
     * @param dictId   字典id
     * @param dictCode 字典code
     * @return 存在相同的字典项编码返回true，否则返回false
     */
    Boolean checkDictCode(Long dictId, String dictCode);

    /**
     * 查询系统字典列表
     *
     * @param page  分页参数
     * @param query 系统字典查询参数
     * @return 系统字典列表
     */
    Page<SysDictEntity> findPageList(Page<SysDictEntity> page, SysDictQuery query);

    /**
     * 查询所有字典项
     *
     * @return 字典项列表
     */
    List<SysDictEntity> findAllByStatus();

    /**
     * 根据字典编码查询字典
     *
     * @param dictCode 字典编码
     * @return 字典
     */
    SysDictEntity findByDictCode(String dictCode);
}
