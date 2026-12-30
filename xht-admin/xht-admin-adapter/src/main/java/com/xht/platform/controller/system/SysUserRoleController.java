package com.xht.platform.controller.system;

import com.xht.framework.common.domain.R;
import com.xht.platform.common.audit.annotations.BLog;
import com.xht.framework.oauth2.annotation.CheckMenu;
import com.xht.platform.system.domain.form.UserBindRoleForm;
import com.xht.platform.system.domain.vo.SysUserRoleBindVO;
import com.xht.platform.system.service.ISysUserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户角色管理
 *
 * @author xht
 **/
@Tag(name = "用户角色管理")
@Slf4j
@RestController
@RequestMapping("/sys/user/role")
@RequiredArgsConstructor
public class SysUserRoleController {

    private final ISysUserRoleService userRoleService;

    /**
     * 绑定角色
     *
     * @param bindRequest 绑定请求
     * @return 成功或失败
     */
    @BLog(value = "用户角色管理", description = "绑定角色")
    @CheckMenu("sys:user:role:bind")
    @Operation(description = "绑定角色", summary = "绑定角色")
    @PostMapping("/bind")
    public R<Void> userBindRole(@Valid @RequestBody UserBindRoleForm bindRequest) {
        userRoleService.userBindRole(bindRequest.getUserId(), bindRequest.getRoleIds());
        return R.ok().build();
    }

    /**
     * 获取当前用户拥有的角色ID列表
     *
     * @param userId 用户ID
     * @return 用户角色绑定信息VO
     */
    @Operation(summary = "获取当前用户拥有的角色ID列表", description = "获取当前用户拥有的角色ID列表")
    @GetMapping("/{userId}")
    public R<SysUserRoleBindVO> findBindRoleIds(@PathVariable Long userId) {
        return R.ok().build(userRoleService.findBindRoleIds(userId));
    }

}
