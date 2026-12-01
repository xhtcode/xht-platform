package com.xht.platform.system.dao.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.mybatis.mapper.BaseMapperX;
import com.xht.platform.system.domain.query.SysRoleQuery;
import com.xht.platform.system.domain.response.SysRoleResponse;
import com.xht.platform.system.entity.SysRoleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 角色Mapper接口
 *
 * @author xht
 */
@Mapper
public interface SysRoleMapper extends BaseMapperX<SysRoleEntity> {

    /**
     * 查询角色分页列表
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @return 角色分页列表
     */
    Page<SysRoleResponse> findPageList(@Param("page") Page<SysRoleEntity> page, @Param("query") SysRoleQuery queryWrapper);
}
