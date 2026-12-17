package com.xht.auth.authentication.domain.response;

import com.xht.auth.authentication.enums.LoginLogStatusEnum;
import com.xht.framework.common.domain.response.BasicResponse;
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
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 链路追踪ID
     */
    @Schema(description = "链路追踪ID")
    private String traceId;

    /**
     * 应用名称（中文名称）
     */
    @Schema(description = "应用名称（中文名称）")
    private String appName;

    /**
     * 登录状态：0-失败 1-成功
     */
    @Schema(description = "登录状态：0-失败 1-成功 2-登出")
    private LoginLogStatusEnum loginStatus;

    /**
     * 登录账号
     */
    @Schema(description = "登录账号")
    private String userName;

    /**
     * 登录类型：PASSWORD-密码登录 PHONE-手机号登录
     */
    @Schema(description = "登录类型：PASSWORD-密码登录 PHONE-手机号登录")
    private String loginType;

    /**
     * 客户端 IP
     */
    @Schema(description = "客户端 IP")
    private String clientIp;

    /**
     * 登录IP地址
     */
    @Schema(description = "登录IP地址")
    private String loginIp;

    /**
     * 登录IP 归属地（城市 / 运营商，异步解析）
     */
    @Schema(description = "登录IP 归属地（城市 / 运营商，异步解析）")
    private String loginIpRegion;

    /**
     * UA，区分浏览器、APP、小程序
     */
    @Schema(description = "UA，区分浏览器、APP、小程序")
    private String userAgent;

    /**
     * 操作系统
     */
    @Schema(description = "操作系统")
    private String os;

    /**
     * 浏览器
     */
    @Schema(description = "浏览器")
    private String browser;

    /**
     * 登录令牌Token
     */
    @Schema(description = "登录令牌Token")
    private String tokenValue;

    /**
     * 登录时间
     */
    @Schema(description = "登录时间")
    private LocalDateTime loginTime;

    /**
     * 登录失败原因
     */
    @Schema(description = "登录失败原因")
    private String resultMsg;

}
