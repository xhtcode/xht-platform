package com.xht.platform.system.dao.mapper;

import com.xht.platform.system.domain.bo.UserAuthorityBO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

/**
 * 描述 ：用户权限快照 Mapper
 * <p>
 * 仅用于令牌解析时按 userId 组装权限，不参与权限维护的写入。
 *
 * @author xht
 **/
@Mapper
public interface UserAuthorityMapper {

    /**
     * 查询用户基础信息（状态、手机号、部门），作为权限快照的载体
     *
     * @param userId 用户ID
     * @return 只填充基础字段的快照对象，用户不存在返回 null
     */
    UserAuthorityBO findBaseInfo(@Param("userId") Long userId);

    /**
     * 查询用户拥有的角色编码集合
     *
     * @param userId 用户ID
     * @return 角色编码集合，无角色返回空集合
     */
    Set<String> findRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户拥有的菜单按钮权限码集合
     *
     * @param userId 用户ID
     * @return 菜单按钮权限码集合，无权限返回空集合
     */
    Set<String> findMenuCodesByUserId(@Param("userId") Long userId);

}
