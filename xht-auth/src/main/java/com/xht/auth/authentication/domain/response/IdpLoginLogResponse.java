package com.xht.auth.authentication.domain.response;

import com.xht.framework.common.domain.response.BasicResponse;
import com.xht.framework.common.enums.LogStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录日志
 *
 * @author xht
 */
@Data
@Schema(description = "登录日志响应参数")
public class IdpLoginLogResponse extends BasicResponse implements Serializable {

    /**
     * 主键ID
     */
    @Schema(description = "id")
    private Long id;

    /**
     * 登录账号
     */
    @Schema(description = "登录账号")
    private String userName;

    /**
     * 登录类型：PASSWORD-密码登录 PHONE-手机号登录
     */
    @Schema(description = "登录类型")
    private String loginType;

    /**
     * 登录IP地址
     */
    @Schema(description = "登录IP地址")
    private String loginIp;

    /**
     * 浏览器/客户端标识
     */
    @Schema(description = "浏览器/客户端标识")
    private String userAgent;

    /**
     * 登录时间
     */
    @Schema(description = "登录时间")
    private LocalDateTime loginTime;

    /**
     * 登录状态：0-其他 1-正常 2-错误
     */
    @Schema(description = "登录状态")
    private LogStatusEnum loginStatus;

    /**
     * 登录失败原因
     */
    @Schema(description = "登录失败原因")
    private String loginFailReason;

}
