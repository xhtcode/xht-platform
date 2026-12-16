package com.xht.auth.authentication.domain.response;

import com.xht.framework.common.domain.response.BasicResponse;
import com.xht.framework.common.enums.UserStatusEnum;
import com.xht.framework.common.enums.UserTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述： 第三方用户响应类
 *
 * @author xht
 **/
@Data
public class IdpUserResponse extends BasicResponse {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 用户类型
     */
    @Schema(description = "用户类型")
    private UserTypeEnum userType;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;

    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    private String nickName;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String userMobile;

    /**
     * 用户邮箱
     */
    @Schema(description = "用户邮箱")
    private String userEmail;

    /**
     * 账号状态(1-正常,2-锁定,3-禁用,4-过期)
     */
    @Schema(description = "账号状态(1-正常,2-锁定,3-禁用,4-过期)")
    private UserStatusEnum userStatus;

    /**
     * 身份证号
     */
    @Schema(description = "身份证号")
    private String idCard;

    /**
     * 真实姓名
     */
    @Schema(description = "真实姓名")
    private String realName;

    /**
     * 账号来源
     */
    @Schema(description = "账号来源")
    private String dataSource;

    /**
     * 头像地址
     */
    @Schema(description = "头像地址")
    private String userAvatar;

}
