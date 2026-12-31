package com.xht.platform.system.dao;

import com.xht.framework.mybatis.repository.MapperRepository;
import com.xht.platform.system.domain.form.SysMenuForm;
import com.xht.platform.system.domain.query.SysMenuQuery;
import com.xht.platform.system.entity.SysMenuEntity;
import com.xht.platform.system.enums.MenuStatusEnum;

import java.util.Collection;
import java.util.List;

/**
 * 系统菜单管理 Dao
 *
 * @author xht
 **/
public interface SysMenuDao extends MapperRepository<SysMenuEntity, Long> {

    /**
     * 更新菜单信息
     *
     * @param menuId 菜单ID
     * @param form   菜单信息
     */
    void updateFormRequest(Long menuId, SysMenuForm form);

    /**
     * 更新菜单状态
     *
     * @param id     菜单ID
     * @param status 菜单状态
     */
    void updateStatus(Long id, MenuStatusEnum status);

    /**
     * 判断菜单ID是否存在
     *
     * @param menuIds 菜单ID列表
     * @return 是否存在
     */
    Boolean existsNormalMenuIds(List<Long> menuIds);

    /**
     * 根据查询条件获取菜单列表
     *
     * @param query 查询请求参数
     * @return LambdaQueryWrapper<SysMenuEntity>
     */
    List<SysMenuEntity> getMenuList(SysMenuQuery query);

    /**
     * 查询可用菜单并构建树形结构
     *
     * @return 菜单树结构
     */
    List<SysMenuEntity> getMenuTreeSystemTool(boolean button);

    /**
     * 查询管理员菜单
     *
     * @return 菜单列表
     */
    List<SysMenuEntity> selectAdminMenu();

    /**
     * 根据菜单ID集合查询路由菜单（排除按钮，仅返回启用中的菜单）
     *
     * @param menuIds 菜单ID集合
     * @return 路由菜单列表
     */
    List<SysMenuEntity> findRouterMenus(Collection<Long> menuIds);

    /**
     * 根据菜单上级ID是否存在
     *
     * @param parentId 菜单上级ID
     * @return 子菜单数量
     */
    boolean existsByParentId(Long parentId);

    /**
     * 根据菜单上级ID查询菜单
     *
     * @param parentId 菜单上级ID
     * @return 菜单信息
     */
    SysMenuEntity findByParentId(Long parentId);
}
