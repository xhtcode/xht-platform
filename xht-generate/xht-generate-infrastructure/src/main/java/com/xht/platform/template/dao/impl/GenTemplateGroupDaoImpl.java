package com.xht.platform.template.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.platform.template.dao.GenTemplateGroupDao;
import com.xht.platform.template.dao.mapper.GenTemplateGroupMapper;
import com.xht.platform.template.dao.mapper.GenTemplateMapper;
import com.xht.platform.template.domain.form.GenTemplateGroupForm;
import com.xht.platform.template.domain.query.GenTemplateGroupQuery;
import com.xht.platform.template.entity.GenTemplateEntity;
import com.xht.platform.template.entity.GenTemplateGroupEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 项目管理
 *
 * @author xht
 **/
@Slf4j
@Repository
@RequiredArgsConstructor
public class GenTemplateGroupDaoImpl extends MapperRepositoryImpl<GenTemplateGroupMapper, GenTemplateGroupEntity, Long> implements GenTemplateGroupDao {

    private final GenTemplateMapper genTemplateMapper;

    /**
     * 更新菜单信息
     *
     * @param id   模板分组id
     * @param form 菜单信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFormRequest(Long id, GenTemplateGroupForm form) {
        long templateCount = genTemplateMapper.selectCount(GenTemplateEntity::getGroupId, id);
        LambdaUpdateWrapper<GenTemplateGroupEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(GenTemplateGroupEntity::getTemplateCount, templateCount);
        updateWrapper.set(condition(form.getGroupName()), GenTemplateGroupEntity::getGroupName, form.getGroupName());
        updateWrapper.set(condition(form.getGroupSort()), GenTemplateGroupEntity::getGroupSort, form.getGroupSort());
        updateWrapper.set(condition(form.getGroupDesc()), GenTemplateGroupEntity::getGroupDesc, form.getGroupDesc());
        updateWrapper.eq(GenTemplateGroupEntity::getId, id);
        baseMapper.update(updateWrapper);
    }

    /**
     * 根据提供的查询请求参数分页查询代码生成模板组信息
     *
     * @param page  分页查询参数
     * @param query 查询参数
     * @return 代码生成模板组列表响应结果
     */
    @Override
    public Page<GenTemplateGroupEntity> findPageList(Page<GenTemplateGroupEntity> page, GenTemplateGroupQuery query) {
        LambdaQueryWrapper<GenTemplateGroupEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(condition(query.getGroupName()), GenTemplateGroupEntity::getGroupName, query.getGroupName());
        return baseMapper.selectPage(page, queryWrapper);
    }

    /**
     * 查询所有
     *
     * @return 列表
     */
    @Override
    public List<GenTemplateGroupEntity> findAllBy() {
        LambdaQueryWrapper<GenTemplateGroupEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(
                GenTemplateGroupEntity::getId,
                GenTemplateGroupEntity::getGroupName,
                GenTemplateGroupEntity::getTemplateCount,
                GenTemplateGroupEntity::getGroupSort
        );
        queryWrapper.orderByDesc(GenTemplateGroupEntity::getGroupSort);
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 根据ID更新模板数量
     *
     * @param id               模板组ID
     * @param templateCountOld 模板数量
     * @param templateCountNew 新的模板数量
     */
    @Override
    public void updateTemplateCountById(Long id, Integer templateCountOld, int templateCountNew) {
        LambdaUpdateWrapper<GenTemplateGroupEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(GenTemplateGroupEntity::getTemplateCount, templateCountNew);
        updateWrapper.eq(GenTemplateGroupEntity::getId, id);
        updateWrapper.eq(GenTemplateGroupEntity::getTemplateCount, templateCountOld);
        baseMapper.update(updateWrapper);
    }

}
