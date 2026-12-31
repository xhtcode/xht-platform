package com.xht.platform.dict.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.dict.domain.form.SysDictItemForm;
import com.xht.platform.dict.domain.query.SysDictItemQuery;
import com.xht.platform.dict.entity.SysDictEntity;
import com.xht.platform.dict.entity.SysDictItemEntity;
import com.xht.platform.dict.enums.DictStatusEnum;

import java.util.List;

/**
 * 系统字典管理
 *
 * @author xht
 **/
public interface SysDictItemDao extends MapperRepository<SysDictItemEntity, Long> {

    /**
     * 根据更新请求更新指定ID的字典项实体
     *
     * @param dictId     字典ID
     * @param form       更新请求
     * @param dictEntity 字典实体
     */
    void updateFormRequest(Long dictId, SysDictItemForm form, SysDictEntity dictEntity);

    /**
     * 检查字典项编码是否存在
     *
     * @param id        字典项ID
     * @param dictId    字典ID
     * @param itemValue 字典项编码
     * @return 存在相同的字典项编码返回true，否则返回false
     */
    Boolean checkDictValue(Long id, Long dictId, String itemValue);

    /**
     * 分页查询字典项列表
     *
     * @param page  分页信息
     * @param query 字典项查询请求参数
     * @return 分页字典项列表
     */
    Page<SysDictItemEntity> findPageList(Page<SysDictItemEntity> page, SysDictItemQuery query);

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode   字典编码
     * @param dictStatus 字典状态
     * @return 字典项列表
     */
    List<SysDictItemEntity> findByDictCode(String dictCode, DictStatusEnum dictStatus);

    /**
     * 根据字典ID统计字典项数量
     *
     * @param dictId 字典ID
     * @return 字典项数量
     */
    long countByDictId(Long dictId);
}
