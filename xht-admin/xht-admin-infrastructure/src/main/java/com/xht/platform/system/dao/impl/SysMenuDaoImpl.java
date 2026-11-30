package com.xht.platform.system.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.framework.utils.CollectionUtils;
import com.xht.platform.system.dao.SysMenuDao;
import com.xht.platform.system.dao.mapper.SysMenuMapper;
import com.xht.platform.system.domain.form.SysMenuForm;
import com.xht.platform.system.domain.query.SysMenuQuery;
import com.xht.platform.system.entity.SysMenuEntity;
import com.xht.platform.system.enums.MenuStatusEnum;
import com.xht.platform.system.enums.MenuTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 系统菜单管理
 *
 * @author xht
 **/
@Slf4j
@Repository
public class SysMenuDaoImpl extends MapperRepositoryImpl<SysMenuMapper, SysMenuEntity> implements SysMenuDao {

    /**
     * 更新菜单信息
     *
     * @param menuId 菜单ID
     * @param form   菜单信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFormRequest(Long menuId, SysMenuForm form) {
        LambdaUpdateWrapper<SysMenuEntity> updateWrapper = new LambdaUpdateWrapper<>();
        // @formatter:off
        updateWrapper
                .set(condition(form.getParentId()), SysMenuEntity::getParentId, form.getParentId())
                .set(condition(form.getMenuType()), SysMenuEntity::getMenuType, form.getMenuType())
                .set(condition(form.getMenuStatus()), SysMenuEntity::getMenuStatus, form.getMenuStatus())
                .set(condition(form.getMenuName()), SysMenuEntity::getMenuName, form.getMenuName())
                .set(SysMenuEntity::getMenuIcon, form.getMenuIcon())
                .set(SysMenuEntity::getMenuPath, form.getMenuPath())
                .set(SysMenuEntity::getMenuHidden, form.getMenuHidden())
                .set(SysMenuEntity::getMenuCache, form.getMenuCache())
                .set(SysMenuEntity::getMenuAuthority, form.getMenuAuthority())
                .set(condition(form.getMenuSort()), SysMenuEntity::getMenuSort, form.getMenuSort())
                .set(SysMenuEntity::getViewName, form.getViewName())
                .set(SysMenuEntity::getViewPath, form.getViewPath())
                .set(SysMenuEntity::getActiveMenuPath, form.getActiveMenuPath())
                .set(SysMenuEntity::getFrameFlag, form.getFrameFlag())
                .eq(SysMenuEntity::getId, menuId);
        // @formatter:on
        update(updateWrapper);
    }

    /**
     * 更新菜单状态
     *
     * @param id     菜单ID
     * @param status 菜单状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, MenuStatusEnum status) {
        LambdaUpdateWrapper<SysMenuEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(SysMenuEntity::getMenuStatus, status);
        updateWrapper.eq(SysMenuEntity::getId, id);
        update(updateWrapper);
    }

    /**
     * 判断菜单ID是否存在
     *
     * @param menuIds 菜单ID列表
     * @return 是否存在
     */
    @Override
    public Boolean existsNormalMenuIds(List<Long> menuIds) {
        LambdaQueryWrapper<SysMenuEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysMenuEntity::getId, menuIds);
        queryWrapper.eq(SysMenuEntity::getMenuStatus,MenuStatusEnum.NORMAL);
        return exists(queryWrapper);
    }

    /**
     * 查询菜单类型
     *
     * @param menuId 菜单ID
     * @return 只返回菜单类型
     */
    @Override
    public MenuTypeEnum getMenuType(Long menuId) {
        LambdaQueryWrapper<SysMenuEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(SysMenuEntity::getMenuType);
        queryWrapper.eq(SysMenuEntity::getId, menuId);
        return getOneOpt(queryWrapper).map(SysMenuEntity::getMenuType).orElse(null);
    }

    /**
     * 根据查询条件获取菜单列表
     *
     * @param query 查询请求参数
     * @return LambdaQueryWrapper<SysMenuEntity>
     */
    @Override
    public List<SysMenuEntity> getMenuList(SysMenuQuery query) {
        // @formatter:off
        LambdaQueryWrapper<SysMenuEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(
                SysMenuEntity::getId,
                SysMenuEntity::getParentId,
                SysMenuEntity::getMenuType,
                SysMenuEntity::getMenuName,
                SysMenuEntity::getMenuIcon,
                SysMenuEntity::getMenuSort,
                SysMenuEntity::getFrameFlag,
                SysMenuEntity::getMenuStatus,
                SysMenuEntity::getMenuAuthority,
                SysMenuEntity::getCreateTime,
                SysMenuEntity::getUpdateTime,
                SysMenuEntity::getCreateBy,
                SysMenuEntity::getUpdateBy
        );
        if (query.isQuick()){
            lambdaQueryWrapper.and(condition(query.getKeyWord()), wrapper ->
                    wrapper.like(SysMenuEntity::getMenuName, query.getKeyWord())
                            .or()
                            .like(SysMenuEntity::getMenuAuthority, query.getKeyWord())
            );
        }else {
            lambdaQueryWrapper
                    .eq(condition(query.getMenuType()), SysMenuEntity::getMenuType, query.getMenuType())
                    .eq(condition(query.getMenuStatus()), SysMenuEntity::getMenuStatus, query.getMenuStatus())
                    .like(condition(query.getMenuName()), SysMenuEntity::getMenuName, query.getMenuName());
        }
        // @formatter:on
        lambdaQueryWrapper.orderByAsc(SysMenuEntity::getMenuSort);
        return list(lambdaQueryWrapper);
    }

    /**
     * 查询可用菜单并构建树形结构
     *
     * @return 菜单树结构
     */
    @Override
    public List<SysMenuEntity> getMenuTreeSystemTool(boolean button) {
        // @formatter:off
        LambdaQueryWrapper<SysMenuEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(
                SysMenuEntity::getId,
                SysMenuEntity::getParentId,
                SysMenuEntity::getMenuType,
                SysMenuEntity::getMenuName,
                SysMenuEntity::getViewPath,
                SysMenuEntity::getViewName,
                SysMenuEntity::getMenuIcon,
                SysMenuEntity::getMenuPath,
                SysMenuEntity::getFrameFlag,
                SysMenuEntity::getMenuSort
        );
        lambdaQueryWrapper
                .ne(Objects.equals(Boolean.FALSE,button),SysMenuEntity::getMenuType, MenuTypeEnum.B)
                .eq(SysMenuEntity::getMenuStatus, MenuStatusEnum.NORMAL);
        // @formatter:on
        lambdaQueryWrapper.orderByAsc(SysMenuEntity::getMenuSort);
        return list(lambdaQueryWrapper);
    }

    /**
     * 获取管理员菜单
     *
     * @return 菜单列表
     */
    @Override
    public List<SysMenuEntity> selectAdminMenu() {
        LambdaQueryWrapper<SysMenuEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.ne(SysMenuEntity::getMenuType, MenuTypeEnum.B);
        lambdaQueryWrapper.eq(SysMenuEntity::getMenuStatus, MenuStatusEnum.NORMAL);
        return list(lambdaQueryWrapper);
    }

    /**
     * 根据菜单ID集合查询路由菜单（排除按钮，仅返回启用中的菜单）
     *
     * @param menuIds 菜单ID集合
     * @return 路由菜单列表
     */
    @Override
    public List<SysMenuEntity> findRouterMenus(Collection<Long> menuIds) {
        if (CollectionUtils.isEmpty(menuIds)) {
            return Collections.emptyList();
        }
        // 分批查询，避免 IN 参数过多导致 SQL 过长、优化器放弃索引
        List<SysMenuEntity> menuList = new ArrayList<>();
        for (List<Long> batch : CollectionUtils.split(menuIds, IN_QUERY_BATCH_SIZE)) {
            // @formatter:off
            LambdaQueryWrapper<SysMenuEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.in(SysMenuEntity::getId, batch)
                    .ne(SysMenuEntity::getMenuType, MenuTypeEnum.B)
                    .eq(SysMenuEntity::getMenuStatus, MenuStatusEnum.NORMAL)
                    .orderByDesc(SysMenuEntity::getMenuSort);
            // @formatter:on
            menuList.addAll(list(lambdaQueryWrapper));
        }
        // 分批结果合并后统一排序，保证与单次查询 order by menu_sort desc 的顺序一致（空值排最后）
        menuList.sort(Comparator.comparing(SysMenuEntity::getMenuSort, Comparator.nullsLast(Comparator.reverseOrder())));
        return menuList;
    }

    /**
     * 获取主键字段名
     *
     * @return 主键字段名
     */
    @Override
    protected SFunction<SysMenuEntity, ?> getFieldId() {
        return SysMenuEntity::getId;
    }
}
