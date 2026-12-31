package com.xht.platform.system.dao;

import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.system.entity.SysUserRoleEntity;

import java.util.List;

/**
 * 用户角色
 *
 * @author xht
 **/
public interface SysUserRoleDao extends MapperRepository<SysUserRoleEntity, Long> {

    /**
     * 保存用户角色
     *
     * @param userId              用户ID
     * @param sysUserRoleEntities 角色列表
     */
    void saveUserRole(Long userId, List<SysUserRoleEntity> sysUserRoleEntities);

    /**
     * 根据用户ID查询角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> findBindRoleIds(Long userId);

    /**
     * 校验角色ID是否存在
     *
     * @param roleId 角色ID
     * @return 是否存在
     */
    boolean existsByRoleId(Long roleId);
}
