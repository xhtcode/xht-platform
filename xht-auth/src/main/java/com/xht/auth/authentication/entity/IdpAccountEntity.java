package com.xht.auth.authentication.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.xht.framework.common.enums.UserStatusEnum;
import com.xht.framework.common.enums.UserTypeEnum;
import com.xht.framework.mybatis.domain.entity.BasicEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 描述 ： IDP 账号主表实体
 * <p>
 * id 与 sys_user.id 同值，是认证域的唯一权威数据；
 * 权限（角色/菜单）与业务属性（昵称/头像/部门）不在此表。
 * <p>
 * 继承 {@link BasicEntity} 获得 del_flag / create_by / create_time / update_by / update_time，
 * 其中 del_flag 为 {@code @TableLogic}，逻辑删除自动生效。
 *
 * @author xht
 **/
@Data
@TableName("idp_account")
public class IdpAccountEntity extends BasicEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号ID（与 sys_user.id 同值，必须由调用方传入，禁止自动生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户类型
     */
    @TableField("user_type")
    private UserTypeEnum userType;

    /**
     * 登录账号
     */
    @TableField("user_name")
    private String userName;

    /**
     * 用户昵称
     */
    @TableField("nick_name")
    private String nickName;

    /**
     * 手机号码
     */
    @TableField("user_mobile")
    private String userMobile;

    /**
     * 用户密码（存储哈希）
     */
    @TableField("pass_word")
    private String passWord;

    /**
     * 用户邮箱
     */
    @TableField("user_email")
    private String userEmail;

    /**
     * 账号状态
     */
    @TableField("user_status")
    private UserStatusEnum userStatus;

    /**
     * 身份证号
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 真实姓名
     */
    @TableField("real_name")
    private String realName;

    /**
     * 账号来源
     */
    @TableField("data_source")
    private String dataSource;

    /**
     * 头像地址
     */
    @TableField("user_avatar")
    private String userAvatar;

}
