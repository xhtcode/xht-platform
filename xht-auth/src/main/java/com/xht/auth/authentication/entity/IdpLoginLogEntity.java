package com.xht.auth.authentication.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.xht.auth.authentication.enums.LoginLogStatusEnum;
import com.xht.framework.mybatis.domain.entity.DeleteEntity;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录日志（统一写入 idp_login_log，与 xht-admin 共用）
 *
 * @author xht
 */
@Data
@TableName(value = "idp_login_log", autoResultMap = true)
public class IdpLoginLogEntity extends DeleteEntity implements Serializable {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 链路追踪ID
     */
    @TableField(value = "trace_id")
    private String traceId;

    /**
     * 应用名称（中文名称）
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * 登录状态：0-失败 1-成功
     */
    @TableField(value = "login_status")
    private LoginLogStatusEnum loginStatus;

    /**
     * 登录账号
     */
    @TableField(value = "user_name")
    private String userName;

    /**
     * 登录类型：PASSWORD-密码登录 PHONE-手机号登录
     */
    @TableField(value = "login_type")
    private String loginType;

    /**
     * 客户端 IP
     */
    @TableField(value = "client_ip")
    private String clientIp;

    /**
     * 登录IP地址
     */
    @TableField(value = "login_ip")
    private String loginIp;

    /**
     * 登录IP 归属地（城市 / 运营商，异步解析）
     */
    @TableField(value = "login_ip_region")
    private String loginIpRegion;

    /**
     * UA，区分浏览器、APP、小程序
     */
    @TableField(value = "user_agent")
    private String userAgent;

    /**
     * 操作系统
     */
    @TableField(value = "os")
    private String os;

    /**
     * 浏览器
     */
    @TableField(value = "browser")
    private String browser;

    /**
     * 登录令牌Token
     */
    @TableField(value = "token_value")
    private String tokenValue;

    /**
     * 登录时间
     */
    @TableField(value = "login_time")
    private LocalDateTime loginTime;

    /**
     * 登录失败原因
     */
    @TableField(value = "result_msg")
    private String resultMsg;

}
