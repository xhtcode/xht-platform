package com.xht.platform.system.service;

import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.utils.AssertUtils;
import com.xht.framework.utils.tree.INode;
import com.xht.framework.utils.tree.TreeNode;
import com.xht.framework.utils.tree.TreeUtils;
import com.xht.platform.system.converter.SysDeptConverter;
import com.xht.platform.system.dao.SysDeptDao;
import com.xht.platform.system.domain.form.SysDeptForm;
import com.xht.platform.system.domain.query.SysDeptTreeQuery;
import com.xht.platform.system.domain.response.SysDeptResponse;
import com.xht.platform.system.entity.SysDeptEntity;
import com.xht.platform.system.enums.DeptStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 部门管理Service实现
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl implements ISysDeptService {

    private final SysDeptDao sysDeptDao;

    private final SysDeptConverter sysDeptConverter;

    /**
     * 创建部门
     *
     * @param form 部门表单请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysDeptForm form) {
        String deptCode = form.getDeptCode();
        SysDeptEntity parentDept = sysDeptDao.getDefaultParentDeptByParentId(form.getParentId());
        AssertUtils.isTrue(Objects.nonNull(parentDept), BusinessErrorCode.DATA_NOT_EXIST, "父部门不存在");
        Boolean deptCodeUnique = sysDeptDao.checkDeptCodeUnique(null, deptCode);
        AssertUtils.isTrue(!deptCodeUnique, BusinessErrorCode.DATA_EXIST, "部门编码已存在");
        SysDeptEntity entity = sysDeptConverter.toEntity(form);
        entity.setDeptLevel(parentDept.getDeptLevel() + 1);
        entity.setAncestors(parentDept.getAncestors() + "," + parentDept.getId());
        sysDeptDao.saveDeptInitPost(entity);
    }

    /**
     * 根据ID删除部门
     *
     * @param deptId 部门ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long deptId) {
        boolean existsDeptPost = sysDeptDao.existsById(deptId);
        AssertUtils.isTrue(existsDeptPost, BusinessErrorCode.DATA_NOT_EXIST, "该部门下已有部门，不能删除");
        sysDeptDao.deleteById(deptId);
    }

    /**
     * 根据ID更新部门
     *
     * @param deptId 部门ID
     * @param form   部门更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long deptId, SysDeptForm form) {
        // 1.校验部门是否存在
        SysDeptEntity dbDept = sysDeptDao.findById(deptId);
        AssertUtils.isTrue(Objects.nonNull(dbDept), BusinessErrorCode.DATA_NOT_EXIST, "修改的部门不存在");
        // 2.校验部门编码是否唯一
        String deptCode = form.getDeptCode();
        AssertUtils.isTrue(!sysDeptDao.checkDeptCodeUnique(deptId, deptCode), BusinessErrorCode.DATA_EXIST, "部门编码已存在");
        // 3.校验上级部门是否存在
        SysDeptEntity parentDept = sysDeptDao.getDefaultParentDeptByParentId(form.getParentId());
        AssertUtils.isTrue(Objects.nonNull(parentDept), BusinessErrorCode.DATA_NOT_EXIST, "父部门不存在");
        // 转换部门实体
        SysDeptEntity entity = sysDeptConverter.toEntity(form);
        entity.setId(deptId);
        entity.setDeptLevel(parentDept.getDeptLevel() + 1);
        entity.setAncestors(parentDept.getAncestors() + "," + parentDept.getId());
        sysDeptDao.updateFormRequest(entity);
    }

    /**
     * 更新部门状态
     *
     * @param deptId     部门ID
     * @param status 部门状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long deptId, DeptStatusEnum status) {
        boolean exists = sysDeptDao.existsById(deptId);
        AssertUtils.isTrue(exists, BusinessErrorCode.DATA_NOT_EXIST, "部门不存在");
        sysDeptDao.updateStatus(deptId, status);
    }

    /**
     * 根据ID查询部门
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Override
    public SysDeptResponse findById(Long deptId) {
        return sysDeptConverter.toResponse(sysDeptDao.findById(deptId));
    }

    /**
     * 获取部门树形结构
     *
     * @param query 部门树形结构请求参数
     * @return 部门树形结构
     */
    @Override
    public List<INode<Long>> getDeptTree(SysDeptTreeQuery query) {
        List<SysDeptEntity> list = sysDeptDao.queryListRequest(query);
        List<INode<Long>> treeNodeList = new ArrayList<>();
        for (SysDeptEntity entity : list) {
            TreeNode<Long> node = new TreeNode<>(entity.getId(), entity.getParentId(), entity.getDeptSort());
            node.setExtra(sysDeptConverter.toMap(entity));
            treeNodeList.add(node);
        }
        return TreeUtils.buildList(treeNodeList, false);
    }

}