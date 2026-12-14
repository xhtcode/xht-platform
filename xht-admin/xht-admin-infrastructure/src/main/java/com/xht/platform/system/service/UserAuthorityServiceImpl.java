package com.xht.platform.system.service;

import com.xht.framework.cache.repository.RedisRepository;
import com.xht.platform.system.dao.mapper.UserAuthorityMapper;
import com.xht.platform.system.domain.bo.UserAuthorityBO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 描述 ：用户权限快照服务实现
 * <p>
 * 权限快照带 Redis 缓存，有效期见 {@link #AUTHORITY_CACHE_MINUTES}。
 * 业务已确认权限变更无实时性要求，因此不做变更广播，靠缓存自然过期生效。
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthorityServiceImpl implements IUserAuthorityService {

    /**
     * 权限快照缓存 key 前缀
     */
    private static final String AUTHORITY_CACHE_KEY = "xht:user:authority:";

    /**
     * 权限快照缓存时长（分钟）
     * <p>权限变更后最长延迟该时长生效；调小会增加数据库压力，调大会延长生效延迟。</p>
     */
    private static final long AUTHORITY_CACHE_MINUTES = 5L;

    private final UserAuthorityMapper userAuthorityMapper;

    private final RedisRepository redisRepository;

    /**
     * 查询用户权限快照（带缓存）
     *
     * @param userId 用户ID
     * @return 权限快照，用户不存在或已删除返回 null
     */
    @Override
    public UserAuthorityBO findByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        String cacheKey = AUTHORITY_CACHE_KEY + userId;
        UserAuthorityBO cached = redisRepository.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        UserAuthorityBO authority = loadFromDb(userId);
        if (authority != null) {
            redisRepository.set(cacheKey, authority, AUTHORITY_CACHE_MINUTES, TimeUnit.MINUTES);
        }
        return authority;
    }

    /**
     * 从数据库组装权限快照
     *
     * @param userId 用户ID
     * @return 权限快照，用户不存在或已删除返回 null
     */
    private UserAuthorityBO loadFromDb(Long userId) {
        UserAuthorityBO authority = userAuthorityMapper.findBaseInfo(userId);
        if (authority == null) {
            log.warn("用户不存在或已删除，无法组装权限快照，userId={}", userId);
            return null;
        }
        Set<String> roleCodes = userAuthorityMapper.findRoleCodesByUserId(userId);
        Set<String> menuCodes = userAuthorityMapper.findMenuCodesByUserId(userId);
        authority.setRoleCodes(roleCodes == null ? Collections.emptySet() : roleCodes);
        authority.setMenuButtonCodes(menuCodes == null ? Collections.emptySet() : menuCodes);
        return authority;
    }

}
