package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.form.IdpRegisteredClientForm;
import com.xht.auth.authentication.domain.form.IdpRegisteredClientPwdForm;
import com.xht.auth.authentication.domain.query.IdpRegisteredClientQuery;
import com.xht.auth.authentication.domain.response.IdpRegisteredClientResponse;
import com.xht.auth.authentication.service.IIdpRegisteredClientService;
import com.xht.framework.common.domain.R;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.platform.common.audit.annotations.BLog;
import com.xht.framework.oauth2.annotation.CheckMenu;
import com.xht.framework.validation.Groups;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * OAuth2客户端管理
 *
 * @author xht
 **/
@Tag(name = "OAuth2客户端管理")
@RestController
@RequestMapping("/idp/registered-client")
@RequiredArgsConstructor
public class IdpRegisteredClientController {

    private final IIdpRegisteredClientService idpRegisteredClientService;

    /**
     * 创建OAuth2客户端
     *
     * @param form OAuth2客户端信息
     * @return true成功、false失败
     */
    @BLog(value = "OAuth2客户端管理", description = "创建OAuth2客户端")
    @CheckMenu("sys:oauth2:create")
    @Operation(summary = "创建OAuth2客户端", description = "创建OAuth2客户端")
    @PostMapping("/create")
    public R<Void> create(@Validated(value = {Groups.Create.class}) @RequestBody IdpRegisteredClientForm form) {
        idpRegisteredClientService.create(form);
        return R.ok().build();
    }

    /**
     * 批量删除OAuth2客户端
     *
     * @param ids OAuth2客户端ID集合
     * @return true成功、false失败
     */
    @BLog(value = "OAuth2客户端管理", description = "删除OAuth2客户端")
    @CheckMenu("sys:oauth2:remove")
    @Operation(summary = "删除OAuth2客户端", description = "删除OAuth2客户端")
    @PostMapping("/remove")
    public R<Void> remove(@RequestBody List<Long> ids) {
        idpRegisteredClientService.removeByIds(ids);
        return R.ok().build();
    }

    /**
     * 修改OAuth2客户端
     *
     * @param oauth2Id OAuth2客户端标识
     * @param form     OAuth2客户端信息
     * @return true成功、false失败
     */
    @BLog(value = "OAuth2客户端管理", description = "修改OAuth2客户端")
    @CheckMenu("sys:oauth2:updateById")
    @Operation(summary = "修改OAuth2客户端", description = "修改OAuth2客户端")
    @PostMapping("/update/{oauth2Id}")
    public R<Void> updateById(@PathVariable Long oauth2Id, @Validated(value = {Groups.Update.class}) @RequestBody IdpRegisteredClientForm form) {
        idpRegisteredClientService.updateById(oauth2Id, form);
        return R.ok().build();
    }

    /**
     * 根据客户端ID修改客户端密钥
     *
     * @param pwdForm 客户端密钥信息
     * @return 操作结果
     */
    @BLog(value = "OAuth2客户端管理", description = "修改客户端密钥")
    @CheckMenu("sys:oauth2:create")
    @Operation(summary = "修改客户端密钥", description = "根据客户端ID修改客户端密钥")
    @PostMapping("/secret")
    public R<Void> updateClientSecret(@Validated @RequestBody IdpRegisteredClientPwdForm pwdForm) {
        idpRegisteredClientService.updateClientSecret(pwdForm);
        return R.ok().build();
    }

    /**
     * 获取OAuth2客户端详情
     *
     * @param oauth2Id OAuth2客户端标识
     * @return OAuth2客户端详情
     */
    @Operation(summary = "查询详情", description = "获取OAuth2客户端详情")
    @GetMapping("/get/{oauth2Id}")
    public R<IdpRegisteredClientResponse> findById(@PathVariable Long oauth2Id) {
        return R.ok().build(idpRegisteredClientService.findById(oauth2Id));
    }

    /**
     * 分页查询OAuth2客户端
     *
     * @param query 查询请求参数
     * @return 分页结果
     */
    @Operation(summary = "分页查询", description = "分页查询OAuth2客户端")
    @PostMapping("/page")
    public R<PageResponse<IdpRegisteredClientResponse>> findPageList(@RequestBody IdpRegisteredClientQuery query) {
        return R.ok().build(idpRegisteredClientService.findPageList(query));
    }

}
