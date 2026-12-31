package com.xht.platform.system.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.platform.system.dao.SysRoleDao;
import com.xht.platform.system.dao.mapper.SysRoleMapper;
import com.xht.platform.system.domain.form.SysRoleForm;
import com.xht.platform.system.domain.query.SysRoleQuery;
import com.xht.platform.system.domain.response.SysRoleResponse;
import com.xht.platform.system.entity.SysRoleEntity;
import com.xht.platform.system.enums.RoleStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 系统角色管理
 *
 * @author xht
 **/
@Slf4j
@Repository
public class SysRoleDaoImpl extends MapperRepositoryImpl<SysRoleMapper, SysRoleEntity, Long> implements SysRoleDao {

    /**
     * 更新角色信息
     *
     * @param roleId 角色ID
     * @param form   角色信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFormRequest(Long roleId, SysRoleForm form) {
        LambdaUpdateWrapper<SysRoleEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(condition(form.getRoleCode()), SysRoleEntity::getRoleCode, form.getRoleCode());
        updateWrapper.set(condition(form.getRoleName()), SysRoleEntity::getRoleName, form.getRoleName());
        updateWrapper.set(condition(form.getRoleStatus()), SysRoleEntity::getRoleStatus, form.getRoleStatus());
        updateWrapper.set(condition(form.getRoleTypeId()), SysRoleEntity::getRoleTypeId, form.getRoleTypeId());
        updateWrapper.set(condition(form.getRoleSort()), SysRoleEntity::getRoleSort, form.getRoleSort());
        updateWrapper.set(condition(form.getRemark()), SysRoleEntity::getRemark, form.getRemark());
        updateWrapper.eq(SysRoleEntity::getId, roleId);
        baseMapper.update(updateWrapper);
    }

    /**
     * 更新角色状态
     *
     * @param id     角色ID
     * @param status 角色状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, RoleStatusEnum status) {
        LambdaUpdateWrapper<SysRoleEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(SysRoleEntity::getRoleStatus, status);
        updateWrapper.eq(SysRoleEntity::getId, id);
        baseMapper.update(updateWrapper);
    }

    /**
     * 角色编码是否存在
     *
     * @param roleId   角色ID
     * @param roleCode 角色编码
     * @return 是否存在
     */
    @Override
    public Boolean existsRoleCode(Long roleId, String roleCode) {
        LambdaQueryWrapper<SysRoleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(SysRoleEntity::getRoleCode, roleCode)
                .ne(Objects.nonNull(roleId), SysRoleEntity::getId, roleId);
        return baseMapper.exists(lambdaQueryWrapper);
    }

    /**
     * 分页查询角色
     *
     * @param page  分页信息
     * @param query 角色查询请求参数
     * @return 角色分页信息
     */
    @Override
    public Page<SysRoleResponse> findPageList(Page<SysRoleEntity> page, SysRoleQuery query) {
        return baseMapper.findPageList(page, query);
    }

    /**
     * 根据角色状态查询角色列表
     *
     * @param roleStatus 角色状态
     * @return 角色列表信息
     */
    @Override
    public List<SysRoleEntity> findListByStatus(RoleStatusEnum roleStatus) {
        // @formatter:off
        LambdaQueryWrapper<SysRoleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .select(SysRoleEntity::getId, SysRoleEntity::getRoleCode, SysRoleEntity::getRoleName)
                .eq(SysRoleEntity::getRoleStatus, roleStatus)
                .orderByDesc(SysRoleEntity::getRoleSort);
        // @formatter:on
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 根据角色ID查询角色信息
     *
     * @param roleIds 角色ID列表
     * @return true：存在，false：不存在
     */
    @Override
    public boolean existsAllNormalRoleByIds(List<Long> roleIds) {
        LambdaQueryWrapper<SysRoleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysRoleEntity::getId, roleIds);
        queryWrapper.eq(SysRoleEntity::getRoleStatus, RoleStatusEnum.NORMAL);
        return baseMapper.selectCount(queryWrapper) == roleIds.size();
    }

    /**
     * 根据角色类型ID查询角色数量
     *
     * @param roleTypeId 角色类型ID
     * @return 角色数量
     */
    @Override
    public long countByRoleTypeId(Long roleTypeId) {
        LambdaQueryWrapper<SysRoleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysRoleEntity::getRoleTypeId, roleTypeId);
        return baseMapper.selectCount(queryWrapper);
    }

}
