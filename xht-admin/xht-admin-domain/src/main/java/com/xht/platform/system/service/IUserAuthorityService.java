package com.xht.platform.system.service;

import com.xht.platform.system.domain.bo.UserAuthorityBO;

/**
 * 描述 ：用户权限快照服务
 * <p>
 * 资源服务器解析令牌时按 userId 查询权限，令牌本身不再内嵌角色与菜单权限。
 *
 * @author xht
 **/
public interface IUserAuthorityService {

    /**
     * 查询用户权限快照（带缓存）
     *
     * @param userId 用户ID
     * @return 权限快照，用户不存在或已删除返回 null
     */
    UserAuthorityBO findByUserId(Long userId);

}
