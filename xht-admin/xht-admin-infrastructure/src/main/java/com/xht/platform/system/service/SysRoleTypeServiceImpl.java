package com.xht.platform.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.framework.utils.CollectionUtils;
import com.xht.platform.system.converter.SysMenuConverter;
import com.xht.platform.system.converter.SysRoleTypeConverter;
import com.xht.platform.system.dao.SysMenuDao;
import com.xht.platform.system.dao.SysRoleDao;
import com.xht.platform.system.dao.SysRoleTypeDao;
import com.xht.platform.system.dao.SysRoleTypeMenuDao;
import com.xht.platform.system.domain.form.SysRoleTypeForm;
import com.xht.platform.system.domain.form.SysRoleTypeMenuBindForm;
import com.xht.platform.system.domain.query.SysRoleTypeQuery;
import com.xht.platform.system.domain.response.RoleSelectedMenuResponse;
import com.xht.platform.system.domain.response.SysRoleTypeResponse;
import com.xht.platform.system.entity.SysMenuEntity;
import com.xht.platform.system.entity.SysRoleEntity;
import com.xht.platform.system.entity.SysRoleTypeEntity;
import com.xht.platform.system.entity.SysRoleTypeMenuEntity;
import com.xht.platform.system.enums.RoleStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 角色类型service实现类
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleTypeServiceImpl implements ISysRoleTypeService {

    private final SysRoleTypeDao sysRoleTypeDao;

    private final SysRoleTypeMenuDao sysRoleTypeMenuDao;

    private final SysRoleDao sysRoleDao;

    private final SysMenuDao sysMenuDao;

    private final SysRoleTypeConverter sysRoleTypeConverter;

    private final SysMenuConverter sysMenuConverter;

    /**
     * 创建角色类型
     *
     * @param form 角色类型表单请求参数
     */
    @Override
    public void create(SysRoleTypeForm form) {
        Boolean exists = sysRoleTypeDao.existsTypeCode(null, form.getTypeCode());
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "角色类型编码已存在");
        SysRoleTypeEntity entity = sysRoleTypeConverter.toEntity(form);
        entity.setMaxRoleCount(normalizeMaxRoleCount(entity.getMaxRoleCount()));
        sysRoleTypeDao.saveTransactional(entity);
    }

    /**
     * 删除角色类型
     *
     * @param id 角色类型id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long id) {
        Boolean exists = sysRoleTypeDao.exists(SysRoleTypeEntity::getId, id);
        AssertUtils.isTrue(exists, BusinessErrorCode.DATA_NOT_EXIST, "角色类型不存在");
        Boolean roleExists = sysRoleDao.exists(SysRoleEntity::getRoleTypeId, id);
        AssertUtils.isTrue(!roleExists, BusinessErrorCode.DATA_EXIST, "角色类型已分配角色，禁止删除");
        Boolean menuExists = sysRoleTypeMenuDao.exists(SysRoleTypeMenuEntity::getRoleTypeId, id);
        AssertUtils.isTrue(!menuExists, BusinessErrorCode.DATA_EXIST, "角色类型已绑定菜单，禁止删除");
        sysRoleTypeDao.removeById(id);
    }

    /**
     * 根据ID更新角色类型
     * <p>
     * 校验规则：
     * 1. 类型编码不能与其他角色类型重复；
     * 2. 角色类型必须存在；
     * 3. 状态由正常（NORMAL）变更为停用（DISABLE）时，该类型下仍存在角色则禁止停用；
     * 4. 最多可分配角色数上限不能低于该类型下当前已有的角色数量。
     * 其中第 3、4 项校验共用同一次角色数量统计，避免重复查询。
     *
     * @param id   角色类型ID
     * @param form 角色类型更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long id, SysRoleTypeForm form) {
        Boolean exists = sysRoleTypeDao.existsTypeCode(id, form.getTypeCode());
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "角色类型编码已存在");
        SysRoleTypeEntity old = sysRoleTypeDao.findOptionalById(id).orElse(null);
        AssertUtils.notNull(old, BusinessErrorCode.DATA_NOT_EXIST, "角色类型不存在");
        Integer maxRoleCount = normalizeMaxRoleCount(form.getMaxRoleCount());
        form.setMaxRoleCount(maxRoleCount);
        // 查询已绑定的角色数量
        long roleCount = sysRoleDao.count(SysRoleEntity::getRoleTypeId, id);
        if (maxRoleCount < roleCount) {
            AssertUtils.fail(BusinessErrorCode.PARAM_ERROR, String.format("当前类型下已有 %d 个角色，不允许将上限调低至 %d", roleCount, maxRoleCount));
        }
        // 仅"正常→停用"这一状态变化需要校验存量角色；已停用→已停用不校验，停用→正常放行
        boolean disableFromNormal = roleCount > 0 && !Objects.equals(old.getTypeStatus(), form.getTypeStatus());
        if (disableFromNormal) {
            AssertUtils.fail(BusinessErrorCode.PARAM_ERROR,
                    String.format("角色类型【%s】下存在 %d 个角色，禁止停用", old.getTypeName(), roleCount));
        }
        sysRoleTypeDao.updateFormRequest(id, form);
    }

    /**
     * 根据ID查询角色类型
     *
     * @param id 角色类型ID
     * @return 角色类型信息
     */
    @Override
    public SysRoleTypeResponse findById(Long id) {
        SysRoleTypeEntity entity = sysRoleTypeDao.findOptionalById(id).orElse(null);
        SysRoleTypeResponse response = sysRoleTypeConverter.toResponse(entity);
        long count = sysRoleDao.count(SysRoleEntity::getRoleTypeId, id);
        response.setRoleCount((int) count);
        return response;
    }

    /**
     * 分页查询角色类型
     *
     * @param query 角色类型查询请求参数
     * @return 角色类型分页信息
     */
    @Override
    public PageResponse<SysRoleTypeResponse> findPageList(SysRoleTypeQuery query) {
        Page<SysRoleTypeEntity> page = sysRoleTypeDao.findPageList(PageTool.getPage(query), query);
        return sysRoleTypeConverter.toResponse(page);
    }

    /**
     * 查询所有角色类型
     *
     * @return 角色类型列表
     */
    @Override
    public List<SysRoleTypeResponse> list() {
        return sysRoleTypeConverter.toResponse(sysRoleTypeDao.findListByStatus(RoleStatusEnum.NORMAL));
    }

    /**
     * 角色类型绑定菜单：角色类型必须存在且状态为正常
     *
     * @param bindRequest 角色类型菜单绑定请求
     */
    @Override
    public void roleTypeMenuBind(SysRoleTypeMenuBindForm bindRequest) {
        Long roleTypeId = bindRequest.getRoleTypeId();
        SysRoleTypeEntity roleType = sysRoleTypeDao.findOptionalById(roleTypeId).orElse(null);
        AssertUtils.notNull(roleType, BusinessErrorCode.DATA_NOT_EXIST, "角色类型不存在");
        AssertUtils.isTrue(RoleStatusEnum.NORMAL.equals(roleType.getTypeStatus()), BusinessErrorCode.PARAM_ERROR,
                String.format("角色类型【%s】已停用，不允许绑定菜单", roleType.getTypeName()));
        List<Long> menuIds = bindRequest.getMenuIds();
        List<SysRoleTypeMenuEntity> roleTypeMenuEntities = new ArrayList<>();
        if (!CollectionUtils.isEmpty(menuIds)) {
            Boolean menuExists = sysMenuDao.existsNormalMenuIds(menuIds);
            AssertUtils.isTrue(menuExists, BusinessErrorCode.DATA_NOT_EXIST, "菜单不存在");
            for (Long item : menuIds) {
                SysRoleTypeMenuEntity entity = new SysRoleTypeMenuEntity();
                entity.setRoleTypeId(roleTypeId);
                entity.setMenuId(item);
                roleTypeMenuEntities.add(entity);
            }
        }
        sysRoleTypeMenuDao.roleTypeMenuBind(roleTypeId, roleTypeMenuEntities);
    }

    /**
     * 根据角色类型ID获取已选菜单信息
     *
     * @param roleTypeId 角色类型ID
     * @return {@link RoleSelectedMenuResponse}
     */
    @Override
    public RoleSelectedMenuResponse selectMenuIdByTypeId(String roleTypeId) {
        AssertUtils.hasText(roleTypeId, "角色类型ID不能为空");
        Long typeId = Long.valueOf(roleTypeId);
        RoleSelectedMenuResponse response = new RoleSelectedMenuResponse();
        List<Long> menuIdByTypeId = sysRoleTypeMenuDao.findMenuIdByTypeId(typeId);
        List<SysMenuEntity> menuEntityList = sysMenuDao.getMenuTreeSystemTool(true);
        response.setCheckedMenuIds(menuIdByTypeId);
        response.setMenuTotal(menuEntityList.size());
        response.setMenuList(sysMenuConverter.toTree(menuEntityList));
        return response;
    }

    /**
     * 最多可分配角色数归一化：小于0一律按0处理（0和NULL均表示不限制）
     *
     * @param maxRoleCount 原始上限值
     * @return 归一化后的上限值
     */
    private Integer normalizeMaxRoleCount(Integer maxRoleCount) {
        if (maxRoleCount < 0) {
            return 0;
        }
        return maxRoleCount;
    }

}
