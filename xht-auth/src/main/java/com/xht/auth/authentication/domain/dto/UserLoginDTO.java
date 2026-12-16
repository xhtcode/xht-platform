package com.xht.auth.authentication.domain.dto;

import com.xht.framework.common.domain.dto.XhtDTO;
import com.xht.framework.common.enums.UserStatusEnum;
import com.xht.framework.common.enums.UserTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;

/**
 * 用户登录信息
 *
 * @author xht
 **/
@Data
@Schema(description = "用户登录信息")
public class UserLoginDTO implements XhtDTO {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long id;

    /**
     * 密码
     */
    @Schema(description = "密码")
    private String passWord;

    /**
     * 用户类型
     */
    @Schema(description = "用户类型")
    private UserTypeEnum userType;

    /**
     * 用户账号
     */
    @Schema(description = "用户账号")
    private String userName;

    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    private String nickName;

    /**
     * 账号状态
     */
    @Schema(description = "账号状态")
    private UserStatusEnum userStatus;

    /**
     * 手机号码
     */
    @Schema(description = "手机号码")
    private String userPhone;

    /**
     * 头像地址
     */
    @Schema(description = "头像地址")
    private String userAvatar;

    /**
     * 真实姓名
     */
    @Schema(description = "真实姓名")
    private String realName;

    /**
     * 身份证号
     */
    @Schema(description = "身份证号")
    private String idCard;

    /**
     * 部门id
     */
    @Schema(description = "部门ID")
    private Long deptId;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String deptName;

    /**
     * 账号来源
     */
    @Schema(description = "账号来源")
    private String dataSource;

    /**
     * 注册日期
     */
    @Schema(description = "注册日期")
    private LocalDateTime registerDate;

    /**
     * 角色列表
     */
    @Schema(description = "角色列表")
    private Set<String> roleCodes = Collections.emptySet();

    /**
     * 权限列表
     */
    @Schema(description = "权限列表")
    private Set<String> menuButtonCodes = Collections.emptySet();

}
