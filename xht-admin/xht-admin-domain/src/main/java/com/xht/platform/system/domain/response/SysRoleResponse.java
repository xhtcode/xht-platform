package com.xht.platform.system.domain.response;

import com.xht.framework.common.domain.response.MetaResponse;
import com.xht.platform.system.enums.RoleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色响应信息
 *
 * @author xht
 **/
@Data
@Schema(description = "角色响应信息")
public class SysRoleResponse extends MetaResponse {

    /**
     * 角色ID
     */
    @Schema(name = "角色ID")
    private Long id;

    /**
     * 角色类型ID
     */
    @Schema(description = "角色类型ID")
    private Long roleTypeId;

    /**
     * 角色类型名称
     */
    @Schema(description = "角色类型名称")
    private String roleTypeName;

    /**
     * 角色编码
     */
    @Schema(description = "角色编码")
    private String roleCode;

    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    private String roleName;

    /**
     * 角色描述
     */
    @Schema(description = "角色描述")
    private String remark;

    /**
     * 状态（0正常 1停用）
     */
    @Schema(description = "状态（0正常 1停用）")
    private RoleStatusEnum roleStatus;

    /**
     * 显示顺序
     */
    @Schema(description = "显示顺序")
    private Integer roleSort;

}