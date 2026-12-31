package com.xht.platform.system.dao;

import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.system.entity.SysRoleTypeMenuEntity;

import java.util.List;

/**
 * 角色类型菜单关系Dao
 *
 * @author xht
 **/
public interface SysRoleTypeMenuDao extends MapperRepository<SysRoleTypeMenuEntity, Long> {

    /**
     * 角色类型菜单绑定（先删后插）
     *
     * @param roleTypeId           角色类型ID
     * @param roleTypeMenuEntities 角色类型菜单关系集合
     */
    void roleTypeMenuBind(Long roleTypeId, List<SysRoleTypeMenuEntity> roleTypeMenuEntities);

    /**
     * 根据角色类型ID获取菜单ID集合（仅正常状态且未删除的菜单）
     *
     * @param roleTypeId 角色类型ID
     * @return 菜单ID集合
     */
    List<Long> findMenuIdByTypeId(Long roleTypeId);

    /**
     * 校验菜单ID集合
     *
     * @param roleTypeId     角色类型ID
     * @param requestMenuIds 请求菜单ID集合
     * @return 是否通过校验
     */
    boolean checkMenuIdExist(Long roleTypeId, List<Long> requestMenuIds);

    /**
     * 校验角色类型菜单关系是否存在
     *
     * @param roleTypeId 角色类型ID
     * @return 是否存在
     */
    boolean existsByRoleTypeId(Long roleTypeId);
}
