package com.xht.platform.controller.template;

import com.xht.framework.common.domain.R;
import com.xht.platform.common.audit.annotations.BLog;
import com.xht.framework.validation.Groups;
import com.xht.platform.template.domain.form.GenTemplateForm;
import com.xht.platform.template.domain.response.GenTemplateResponse;
import com.xht.platform.template.service.IGenTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 模板管理
 *
 * @author xht
 **/
@Slf4j
@Tag(name = "模板管理", description = "模板管理")
@RestController
@RequestMapping("/gen/template")
@RequiredArgsConstructor
public class GenTemplateController {

    private final IGenTemplateService genTemplateService;

    /**
     * 创建模板
     *
     * @param form 模板表单请求参数
     * @return 统一响应结果
     */
    @BLog(value = "模板管理", description = "创建模板")
    @Operation(summary = "创建模板", description = "根据提供的请求参数创建一个新的模板")
    @PostMapping("/create")
    public R<Long> create(@Validated(value = {Groups.Create.class}) @RequestBody GenTemplateForm form) {
        return R.ok().build(genTemplateService.create(form));
    }

    /**
     * 根据ID删除模板
     *
     * @param id 模板ID
     * @return 统一响应结果
     */
    @BLog(value = "模板管理", description = "删除模板")
    @Operation(summary = "根据ID删除模板", description = "根据提供的模板ID删除模板")
    @PostMapping("/remove/{id}")
    public R<Void> removeById(@PathVariable @Parameter(description = "模板ID", required = true) Long id) {
        genTemplateService.removeById(id);
        return R.ok().build();
    }

    /**
     * 根据ID更新模板
     *
     * @param form 模板更新请求参数
     * @return 统一响应结果
     */
    @BLog(value = "模板管理", description = "修改模板")
    @Operation(summary = "根据ID更新模板", description = "根据提供的模板更新请求参数更新模板")
    @PostMapping("/update")
    public R<Void> updateById(@Validated(value = {Groups.Update.class}) @RequestBody GenTemplateForm form) {
        genTemplateService.updateById(form);
        return R.ok().build();
    }

    /**
     * 根据ID查询模板
     *
     * @param id 模板ID
     * @return 模板信息
     */
    @Operation(summary = "根据ID查询模板", description = "根据提供的模板ID查询模板信息")
    @GetMapping("/get/{id}")
    public R<GenTemplateResponse> findById(@PathVariable @Parameter(description = "模板ID", required = true) Long id) {
        return R.ok().build(genTemplateService.findById(id));
    }

    /**
     * 根据模板组ID获取模板列表
     *
     * @param groupId 模板组ID
     * @return 模板响应列表
     */
    @GetMapping("/list/{groupId}")
    public R<List<GenTemplateResponse>> listByGroupId(@PathVariable String groupId) {
        return R.ok().build(genTemplateService.listByGroupId(groupId));
    }

}
