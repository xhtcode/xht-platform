package com.xht.platform.template.service;

import com.xht.framework.common.domain.response.PageResponse;
import com.xht.platform.template.domain.form.GenTemplateGroupForm;
import com.xht.platform.template.domain.query.GenTemplateGroupQuery;
import com.xht.platform.template.domain.response.GenTemplateGroupResponse;

import java.util.List;

/**
 * 模板分组管理Service接口
 *
 * @author xht
 **/
public interface IGenTemplateGroupService {


    /**
     * 创建模板分组
     *
     * @param form 模板分组表单请求参数
     */
    void create(GenTemplateGroupForm form);

    /**
     * 根据ID删除模板分组
     *
     * @param id 模板分组ID
     */
    void removeById(Long id);

    /**
     * 根据ID更新模板分组
     *
     * @param id 模板分组id
     * @param form 模板分组更新请求参数
     */
    void updateById(Long id, GenTemplateGroupForm form);

    /**
     * 根据ID查询模板分组
     *
     * @param id 模板分组ID
     * @return 模板分组信息
     */
    GenTemplateGroupResponse findById(Long id);

    /**
     * 获取代码生成模板组列表
     *
     * @return 代码生成模板组列表响应结果
     */
    List<GenTemplateGroupResponse> findAll();

    /**
     * 根据提供的查询请求参数分页查询代码生成模板组信息
     *
     * @param query 查询参数
     * @return 代码生成模板组列表响应结果
     */
    PageResponse<GenTemplateGroupResponse> findPageList(GenTemplateGroupQuery query);

}
