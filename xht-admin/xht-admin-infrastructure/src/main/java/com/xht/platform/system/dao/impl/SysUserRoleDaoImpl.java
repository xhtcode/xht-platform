package com.xht.platform.system.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xht.framework.mybatis.repository.impl.MapperRepositoryImpl;
import com.xht.framework.utils.CollectionUtils;
import com.xht.platform.system.dao.SysUserRoleDao;
import com.xht.platform.system.dao.mapper.SysUserRoleMapper;
import com.xht.platform.system.entity.SysUserRoleEntity;
import com.xht.platform.system.enums.RoleStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户角色
 *
 * @author xht
 **/
@Slf4j
@Repository
public class SysUserRoleDaoImpl extends MapperRepositoryImpl<SysUserRoleMapper, SysUserRoleEntity, Long> implements SysUserRoleDao {

    /**
     * 保存用户角色
     *
     * @param userId              用户ID
     * @param sysUserRoleEntities 角色列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveUserRole(Long userId, List<SysUserRoleEntity> sysUserRoleEntities) {
        LambdaQueryWrapper<SysUserRoleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserRoleEntity::getUserId, userId);
        baseMapper.delete(queryWrapper);
        if (CollectionUtils.isEmpty(sysUserRoleEntities)) {
            return;
        }
        saveBatch(sysUserRoleEntities);
    }

    /**
     * 根据用户ID查询角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    @Override
    public List<Long> findBindRoleIds(Long userId) {
        return baseMapper.selectRoleIdByUserId(RoleStatusEnum.NORMAL, userId);
    }

    /**
     * 校验角色ID是否存在
     *
     * @param roleId 角色ID
     * @return 是否存在
     */
    @Override
    public boolean existsByRoleId(Long roleId) {
        LambdaQueryWrapper<SysUserRoleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserRoleEntity::getRoleId, roleId);
        return baseMapper.exists(queryWrapper);
    }

}
