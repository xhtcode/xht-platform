package com.xht.platform.system.domain.bo;

import com.xht.framework.common.enums.UserStatusEnum;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

/**
 * 描述 ：用户权限快照
 * <p>
 * 供资源服务器按 userId 解析令牌权限时使用，替代「权限内嵌令牌」的做法。
 * 令牌只携带身份标识，权限在本服务内实时/缓存解析。
 *
 * @author xht
 **/
@Data
public class UserAuthorityBO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号状态
     */
    private UserStatusEnum userStatus;

    /**
     * 手机号
     */
    private String userPhone;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 角色编码集合
     */
    private Set<String> roleCodes = Collections.emptySet();

    /**
     * 菜单按钮权限码集合
     */
    private Set<String> menuButtonCodes = Collections.emptySet();

}
