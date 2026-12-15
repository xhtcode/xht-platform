package com.xht.auth.authentication.controller;

import com.xht.auth.authentication.domain.query.IdpLoginLogPageQuery;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.service.IdpLoginLogService;
import com.xht.framework.common.domain.R;
import com.xht.framework.common.domain.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 描述：
 *
 * @author xht
 **/
@Tag(name = "令牌管理", description = "提供令牌的注销、检查和删除功能")
@RestController
@RequestMapping("/idp/login_log")
@RequiredArgsConstructor
public class IdpLoginLogController {

    private final IdpLoginLogService idpLoginLogService;

    /**
     * 获取当前登录用户最近登录日志
     *
     * @param pageQuery 分页查询参数
     * @return 登录日志列表
     */
    @PostMapping("/page")
    @Operation(summary = "获取登录日志", description = "查询当前登录用户")
    public R<PageResponse<IdpLoginLogResponse>> getUserLoginLog(@RequestBody IdpLoginLogPageQuery pageQuery) {
        return R.ok().build(idpLoginLogService.getUserLoginLog(pageQuery));
    }

}
