package com.xht.platform.system.service;

import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.utils.AssertUtils;
import com.xht.framework.utils.CollectionUtils;
import com.xht.platform.system.converter.SysRoleConverter;
import com.xht.platform.system.dao.SysRoleDao;
import com.xht.platform.system.dao.SysUserDao;
import com.xht.platform.system.dao.SysUserRoleDao;
import com.xht.platform.system.domain.vo.SysUserRoleBindVO;
import com.xht.platform.system.entity.SysUserEntity;
import com.xht.platform.system.entity.SysUserRoleEntity;
import com.xht.platform.system.enums.RoleStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户角色Service实现类
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserRoleServiceImpl implements ISysUserRoleService {

    private final SysUserDao sysUserDao;

    private final SysRoleDao sysRoleDao;

    private final SysRoleConverter sysRoleConverter;

    private final SysUserRoleDao sysUserRoleDao;


    /**
     * 用户绑定角色
     *
     * @param userId  用户ID
     * @param roleIds 角色ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userBindRole(Long userId, List<Long> roleIds) {
        boolean userExists = sysUserDao.existsById(userId);
        AssertUtils.isTrue(userExists, BusinessErrorCode.DATA_NOT_EXIST, "账号未注册或已注销");
        List<SysUserRoleEntity> sysUserRoleEntities = new ArrayList<>();
        if (!CollectionUtils.isEmpty(roleIds)) {
            boolean roleExists = sysRoleDao.existsAllNormalRoleByIds(roleIds);
            AssertUtils.isTrue(roleExists, BusinessErrorCode.DATA_NOT_EXIST, "角色不存在");
            roleIds.forEach(item -> {
                SysUserRoleEntity userRole = new SysUserRoleEntity();
                userRole.setRoleId(item);
                userRole.setUserId(userId);
                sysUserRoleEntities.add(userRole);
            });
        }
        sysUserRoleDao.saveUserRole(userId, sysUserRoleEntities);
    }

    /**
     * 获取当前用户拥有的角色ID列表
     *
     * @param userId 用户ID
     * @return 用户角色绑定信息VO
     */
    @Override
    public SysUserRoleBindVO findBindRoleIds(Long userId) {
        AssertUtils.notNull(userId, "用户ID不能为空");
        SysUserEntity sysUser = sysUserDao.findById(userId);
        AssertUtils.notNull(sysUser, "用户不存在");
        SysUserRoleBindVO result = new SysUserRoleBindVO();
        result.setUserId(sysUser.getId());
        result.setUserType(sysUser.getUserType());
        result.setUserName(sysUser.getUserName());
        result.setNickName(sysUser.getNickName());
        result.setUserStatus(sysUser.getUserStatus());
        result.setBindRoleIds(sysUserRoleDao.findBindRoleIds(userId));
        result.setRoles(sysRoleConverter.toResponse(sysRoleDao.findListByStatus(RoleStatusEnum.NORMAL)));
        return result;
    }
}
