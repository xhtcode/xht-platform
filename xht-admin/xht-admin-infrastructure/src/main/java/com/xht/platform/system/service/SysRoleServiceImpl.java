package com.xht.platform.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.system.converter.SysRoleConverter;
import com.xht.platform.system.dao.SysRoleDao;
import com.xht.platform.system.dao.SysRoleTypeDao;
import com.xht.platform.system.dao.SysUserRoleDao;
import com.xht.platform.system.domain.form.SysRoleForm;
import com.xht.platform.system.domain.query.SysRoleQuery;
import com.xht.platform.system.domain.response.SysRoleResponse;
import com.xht.platform.system.entity.SysRoleEntity;
import com.xht.platform.system.entity.SysRoleTypeEntity;
import com.xht.platform.system.entity.SysUserRoleEntity;
import com.xht.platform.system.enums.RoleStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 角色service实现类
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements ISysRoleService {

    private final SysRoleDao sysRoleDao;

    private final SysRoleTypeDao sysRoleTypeDao;

    private final SysUserRoleDao sysUserRoleDao;

    private final SysRoleConverter sysRoleConverter;

    /**
     * 创建角色
     *
     * @param form 角色表单请求参数
     */
    @Override
    public void create(SysRoleForm form) {
        Boolean exists = sysRoleDao.existsRoleCode(null, form.getRoleCode());
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "角色编码已存在");
        SysRoleTypeEntity roleType = getRoleType(form.getRoleTypeId());
        checkRoleTypeLimit(roleType);
        SysRoleEntity entity = sysRoleConverter.toEntity(form);
        sysRoleDao.saveTransactional(entity);
    }

    /**
     * 批量删除角色
     *
     * @param roleId 角色id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByIds(Long roleId) {
        Boolean existsInId = sysUserRoleDao.exists(SysUserRoleEntity::getRoleId, roleId);
        AssertUtils.isTrue(!existsInId, BusinessErrorCode.DATA_EXIST, "角色已分配用户，禁止删除");
        sysRoleDao.removeById(roleId);
    }

    /**
     * 根据ID更新角色
     *
     * @param roleId 角色ID
     * @param form   角色更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long roleId, SysRoleForm form) {
        Boolean exists = sysRoleDao.existsRoleCode(roleId, form.getRoleCode());
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "角色编码已存在");
        SysRoleEntity roleEntity = sysRoleDao.findOptionalById(roleId).orElse(null);
        AssertUtils.isTrue(Objects.nonNull(roleEntity), BusinessErrorCode.DATA_NOT_EXIST, "角色不存在");
        SysRoleTypeEntity roleType = getRoleType(form.getRoleTypeId());
        // 仅当角色类型实际发生变化（含从无到有）时才校验目标类型的数量上限
        if (!Objects.equals(roleEntity.getRoleTypeId(), form.getRoleTypeId())) {
            checkRoleTypeLimit(roleType);
        }
        sysRoleDao.updateFormRequest(roleId, form);
    }

    /**
     * 更新角色状态
     *
     * @param id     角色ID
     * @param status 角色状态
     */
    @Override
    public void updateStatus(Long id, RoleStatusEnum status) {
        Boolean exists = sysRoleDao.exists(SysRoleEntity::getId, id);
        AssertUtils.isTrue(exists, BusinessErrorCode.DATA_NOT_EXIST, "角色不存在");
        sysRoleDao.updateStatus(id, status);
    }

    /**
     * 根据ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    @Override
    public SysRoleResponse findById(Long roleId) {
        SysRoleEntity sysRoleEntity = sysRoleDao.findOptionalById(roleId).orElse(null);
        return sysRoleConverter.toResponse(sysRoleEntity);
    }

    /**
     * 分页查询角色
     *
     * @param query 角色查询请求参数
     * @return 角色分页信息
     */
    @Override
    public PageResponse<SysRoleResponse> findPageList(SysRoleQuery query) {
        Page<SysRoleResponse> pageList = sysRoleDao.findPageList(PageTool.getPage(query), query);
        return PageTool.getPageVo(pageList);
    }

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    @Override
    public List<SysRoleResponse> list() {
        return sysRoleConverter.toResponse(sysRoleDao.findListByStatus(RoleStatusEnum.NORMAL));
    }

    /**
     * 获取角色类型并校验：不能为空、必须存在（含未删除）、状态必须为正常（NORMAL）
     * <p>
     * 注意：更新角色时无论是否变更角色类型都会调用本方法，因此若存量角色所属类型已被停用，
     * 保存该角色同样会被拦截，此为预期行为。
     *
     * @param roleTypeId 角色类型ID
     * @return 角色类型实体
     */
    private SysRoleTypeEntity getRoleType(Long roleTypeId) {
        AssertUtils.isTrue(Objects.nonNull(roleTypeId), BusinessErrorCode.PARAM_ERROR, "角色类型不能为空");
        SysRoleTypeEntity roleType = sysRoleTypeDao.findOptionalById(roleTypeId).orElse(null);
        AssertUtils.isTrue(Objects.nonNull(roleType), BusinessErrorCode.DATA_NOT_EXIST, "角色类型不存在");
        AssertUtils.isTrue(RoleStatusEnum.NORMAL.equals(roleType.getTypeStatus()), BusinessErrorCode.PARAM_ERROR,
                String.format("角色类型【%s】已停用，不允许分配角色", roleType.getTypeName()));
        return roleType;
    }

    /**
     * 校验角色类型可分配角色数量上限（NULL 或小于等于 0 视为不限制）
     *
     * @param roleType 角色类型实体
     */
    private void checkRoleTypeLimit(SysRoleTypeEntity roleType) {
        Integer maxRoleCount = roleType.getMaxRoleCount();
        if (Objects.isNull(maxRoleCount) || maxRoleCount <= 0) {
            return;
        }
        long roleCount = sysRoleDao.count(SysRoleEntity::getRoleTypeId, roleType.getId());
        AssertUtils.isTrue(roleCount + 1 <= maxRoleCount, BusinessErrorCode.PARAM_ERROR,
                String.format("角色类型【%s】最多允许分配 %d 个角色", roleType.getTypeName(), maxRoleCount));
    }

}




