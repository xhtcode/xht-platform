package com.xht.auth.security.loginlock;

/**
 * 登录锁定服务
 *
 * @author xht
 **/
public interface ILoginLockService {

    /**
     * 检查账号是否处于锁定期，锁定则抛出锁定异常并提示剩余时间
     *
     * @param userName 登录账号
     */
    void checkLocked(String userName);

    /**
     * 记录一次登录失败，按配置的失败次数-时长映射锁定账号
     *
     * @param userName 登录账号
     */
    void recordFailure(String userName);

    /**
     * 登录成功后清除失败次数与锁定状态
     *
     * @param userName 登录账号
     */
    void clear(String userName);

}
