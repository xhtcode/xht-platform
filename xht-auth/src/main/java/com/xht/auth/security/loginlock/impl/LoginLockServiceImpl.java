package com.xht.auth.security.loginlock.impl;

import com.xht.auth.configuration.properties.LoginLockProperties;
import com.xht.auth.security.loginlock.ILoginLockService;
import com.xht.framework.cache.repository.RedisRepository;
import com.xht.framework.cache.utils.Keys;
import com.xht.framework.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.LockedException;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录锁定服务实现
 * <p>
 * 失败次数与锁定状态均存于 Redis：失败次数 key 用于统计连续失败，
 * 锁定 key 的过期时间即为锁定时长，登录时通过 TTL 判断是否仍处锁定期。
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginLockServiceImpl implements ILoginLockService {

    private final RedisRepository redisRepository;

    private final LoginLockProperties loginLockProperties;

    /**
     * 检查账号是否处于锁定期，锁定则抛出锁定异常并提示剩余时间
     *
     * @param userName 登录账号
     */
    @Override
    public void checkLocked(String userName) {
        if (isDisabled() || StringUtils.isEmpty(userName)) {
            return;
        }
        String lockKey = getLockKey(userName);
        Long expire = redisRepository.getExpire(lockKey);
        // REDIS TTL：-2 表示 key 不存在，-1 表示永不过期，大于 0 为剩余秒数
        if (expire != null && expire > 0) {
            long remainMinutes = Math.max(1, (expire + 59) / 60);
            throw new LockedException("账号已锁定，请 " + remainMinutes + " 分钟后再试");
        }
    }

    /**
     * 记录一次登录失败，按配置的失败次数-时长映射锁定账号
     *
     * @param userName 登录账号
     */
    @Override
    public void recordFailure(String userName) {
        if (isDisabled() || StringUtils.isEmpty(userName)) {
            return;
        }
        String failCountKey = getFailCountKey(userName);
        Object cached = redisRepository.get(failCountKey);
        int failCount = cached == null ? 1 : Integer.parseInt(cached.toString()) + 1;
        // 失败次数保留到登录成功再清除，避免计数提前过期导致锁定时长倒退
        redisRepository.set(failCountKey, failCount);
        Long lockMinutes = loginLockProperties.getLockMinutes(failCount);
        // 失败次数未达到配置的最小阈值，不锁定
        if (lockMinutes == null) {
            return;
        }
        redisRepository.set(getLockKey(userName), failCount, lockMinutes, TimeUnit.MINUTES);
        log.warn("账号{}第{}次登录失败，锁定{}分钟", userName, failCount, lockMinutes);
    }

    /**
     * 登录成功后清除失败次数与锁定状态
     *
     * @param userName 登录账号
     */
    @Override
    public void clear(String userName) {
        if (StringUtils.isEmpty(userName)) {
            return;
        }
        redisRepository.delete(getFailCountKey(userName));
        redisRepository.delete(getLockKey(userName));
    }

    /**
     * 判断是否未启用登录锁定
     *
     * @return true-未启用登录锁定，false-已启用登录锁定
     */
    private boolean isDisabled() {
        return !Boolean.TRUE.equals(loginLockProperties.getEnable());
    }

    /**
     * 获取失败次数统计 key
     *
     * @param userName 登录账号
     * @return Redis key
     */
    private String getFailCountKey(String userName) {
        return Keys.createKey(loginLockProperties.getKeyPrefix(), "fail", userName);
    }

    /**
     * 获取锁定状态 key
     *
     * @param userName 登录账号
     * @return Redis key
     */
    private String getLockKey(String userName) {
        return Keys.createKey(loginLockProperties.getKeyPrefix(), "lock", userName);
    }

}
