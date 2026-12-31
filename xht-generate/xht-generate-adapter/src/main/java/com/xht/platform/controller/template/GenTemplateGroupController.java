package com.xht.platform.controller.template;

import com.xht.framework.common.domain.R;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.platform.common.audit.annotations.BLog;
import com.xht.framework.validation.Groups;
import com.xht.platform.template.domain.form.GenTemplateGroupForm;
import com.xht.platform.template.domain.query.GenTemplateGroupQuery;
import com.xht.platform.template.domain.response.GenTemplateGroupResponse;
import com.xht.platform.template.service.IGenTemplateGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 模板分组管理
 *
 * @author xht
 **/
@Slf4j
@Tag(name = "模板分组管理", description = "模板分组管理")
@RestController
@RequestMapping("/gen/template/group")
@RequiredArgsConstructor
public class GenTemplateGroupController {

    private final IGenTemplateGroupService genTemplateGroupService;


    /**
     * 创建模板分组
     * 根据提供的请求参数创建一个新的模板分组
     *
     * @param form 包含模板分组创建信息的表单数据，必须通过Create组验证
     * @return 统一响应结果
     */
    @BLog(value = "模板分组管理", description = "创建模板分组")
    @Operation(summary = "创建模板分组", description = "根据提供的请求参数创建一个新的模板分组")
    @PostMapping("/create")
    public R<Void> create(@Validated(value = {Groups.Create.class}) @RequestBody GenTemplateGroupForm form) {
        // 调用服务层创建模板分组
        genTemplateGroupService.create(form);
        return R.ok().build();
    }


    /**
     * 根据ID删除模板分组
     *
     * @param id 模板分组ID
     * @return 统一响应结果
     */
    @BLog(value = "模板分组管理", description = "删除模板分组")
    @Operation(summary = "根据ID删除模板分组", description = "根据提供的模板分组ID删除模板分组")
    @PostMapping("/remove/{id}")
    public R<Void> removeById(@PathVariable @Parameter(description = "模板分组ID", required = true) Long id) {
        genTemplateGroupService.removeById(id);
        return R.ok().build();
    }

    /**
     * 根据ID更新模板分组
     *
     * @param id   模板分组id
     * @param form 模板分组更新请求参数
     * @return 统一响应结果
     */
    @BLog(value = "模板分组管理", description = "修改模板分组")
    @Operation(summary = "根据ID更新模板分组", description = "根据提供的模板分组更新请求参数更新模板分组")
    @PostMapping("/update/{id}")
    public R<Void> updateById(@PathVariable Long id, @Validated(value = {Groups.Update.class}) @RequestBody GenTemplateGroupForm form) {
        genTemplateGroupService.updateById(id, form);
        return R.ok().build();
    }


    /**
     * 根据ID查询模板分组
     *
     * @param id 模板分组ID
     * @return 模板分组信息
     */
    @Operation(summary = "根据ID查询模板分组", description = "根据提供的模板分组ID查询模板分组信息")
    @GetMapping("/get/{id}")
    public R<GenTemplateGroupResponse> findById(@PathVariable @Parameter(description = "模板分组ID", required = true) Long id) {
        return R.ok().build(genTemplateGroupService.findById(id));
    }

    /**
     * 根据提供的查询请求参数分页查询代码生成模板组信息
     *
     * @param query 查询参数
     * @return 代码生成模板组列表响应结果
     */
    @Operation(summary = "分页查询", description = "根据提供的查询请求参数分页查询代码生成模板组信息")
    @PostMapping("/page")
    public R<PageResponse<GenTemplateGroupResponse>> findPageList(@RequestBody GenTemplateGroupQuery query) {
        return R.ok().build(genTemplateGroupService.findPageList(query));
    }

    /**
     * 查询所有代码生成模板组信息
     *
     * @return 代码生成模板组列表响应结果
     */
    @Operation(summary = "查询所有", description = "查询所有代码生成模板组信息")
    @GetMapping("/list")
    public R<List<GenTemplateGroupResponse>> findAll() {
        return R.ok().build(genTemplateGroupService.findAll());
    }

}

