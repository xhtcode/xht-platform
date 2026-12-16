package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.form.IdpUserForm;
import com.xht.auth.authentication.domain.query.IdpLoginLogPageQuery;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.domain.response.IdpUserResponse;
import com.xht.auth.authentication.service.IdpUserService;
import com.xht.framework.common.domain.R;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.security.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 描述： 第三方用户控制器
 *
 * @author xht
 **/
@Slf4j
@RestController
@RequestMapping("/idp/user")
@RequiredArgsConstructor
public class IdpUserController {

    private final IdpUserService idpUserService;

    /**
     * 注册用户
     *
     * @param userForm 用户表单
     * @return 结果
     */
    @IgnoreAuth(aop = false)
    @Operation(summary = "注册用户", description = "注册用户")
    @PostMapping("/register")
    public R<Void> register(@RequestBody IdpUserForm userForm) {
        return R.ok().build();
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @Operation(summary = "获取当前登录用户信息", description = "获取当前登录用户信息")
    @GetMapping("/current")
    public R<IdpUserResponse> getCurrentUserInfo() {
        return R.ok().build(idpUserService.getCurrentUserInfo());
    }

    /**
     * 获取当前登录用户 的登录日志
     *
     * @param pageQuery 分页查询参数
     * @return 登录日志分页信息
     */
    @Operation(summary = "获取登录日志", description = "查询当前登录用户")
    @PostMapping("/login_log")
    public R<PageResponse<IdpLoginLogResponse>> getCurrentUserLoginLogs(@RequestBody IdpLoginLogPageQuery pageQuery) {
        return R.ok().build(idpUserService.getCurrentUserLoginLogs(pageQuery));
    }

}
