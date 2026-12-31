package com.xht.platform.template.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.template.converter.GenTemplateGroupConverter;
import com.xht.platform.template.dao.GenTemplateDao;
import com.xht.platform.template.dao.GenTemplateGroupDao;
import com.xht.platform.template.domain.form.GenTemplateGroupForm;
import com.xht.platform.template.domain.query.GenTemplateGroupQuery;
import com.xht.platform.template.domain.response.GenTemplateGroupResponse;
import com.xht.platform.template.entity.GenTemplateGroupEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 模板分组管理Service实现
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GenTemplateGroupServiceImpl implements IGenTemplateGroupService {

    private final GenTemplateGroupDao genTemplateGroupDao;

    private final GenTemplateGroupConverter genTemplateGroupConverter;

    private final GenTemplateDao genTemplateDao;

    /**
     * 创建模板分组
     *
     * @param form 模板分组表单请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(GenTemplateGroupForm form) {
        GenTemplateGroupEntity entity = genTemplateGroupConverter.toEntity(form);
        entity.setTemplateCount(0);
        genTemplateGroupDao.save(entity);
    }


    /**
     * 根据ID删除模板分组
     *
     * @param id 模板分组ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long id) {
        boolean exists = genTemplateDao.existsById(id);
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "项目下存在模板，不能删除");
        genTemplateGroupDao.deleteById(id);
    }

    /**
     * 根据ID更新模板分组
     *
     * @param form 模板分组更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(GenTemplateGroupForm form) {
        boolean exists = genTemplateGroupDao.existsById(form.getId());
        AssertUtils.isTrue(exists, BusinessErrorCode.DATA_NOT_EXIST, "项目不存在");
        genTemplateGroupDao.updateFormRequest(form);
    }

    /**
     * 根据ID查询模板分组
     *
     * @param id 模板分组ID
     * @return 模板分组信息
     */
    @Override
    public GenTemplateGroupResponse findById(Long id) {
        return genTemplateGroupConverter.toResponse(genTemplateGroupDao.findById(id));
    }

    /**
     * 获取代码生成模板分组列表
     *
     * @return 代码生成模板分组列表响应结果
     */
    public List<GenTemplateGroupResponse> findAll() {
        List<GenTemplateGroupEntity> entityList = genTemplateGroupDao.findAllBy();
        return genTemplateGroupConverter.toResponse(entityList);
    }


    /**
     * 根据提供的查询请求参数分页查询代码生成模板分组信息
     *
     * @param query 查询参数
     * @return 代码生成模板分组分页结果
     */
    @Override
    public PageResponse<GenTemplateGroupResponse> findPageList(GenTemplateGroupQuery query) {
        Page<GenTemplateGroupEntity> page = genTemplateGroupDao.findPageList(PageTool.getPage(query), query);
        return genTemplateGroupConverter.toResponse(page);
    }


}
