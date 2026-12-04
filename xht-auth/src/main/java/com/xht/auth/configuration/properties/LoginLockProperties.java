package com.xht.auth.configuration.properties;

import com.xht.framework.exception.BusinessException;
import com.xht.framework.utils.CollectionUtils;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 登录锁定属性
 * <p>
 * 控制密码/短信登录失败后的账号锁定策略：按「失败次数-锁定时长」映射锁定账号，
 * 锁定时长写入 Redis key 的过期时间。
 *
 * @author xht
 */
@Data
@Component
@ConfigurationProperties(prefix = "xht.security.login-lock")
public class LoginLockProperties {

    /**
     * 是否启用登录失败锁定
     */
    private Boolean enable = true;

    /**
     * 失败次数与锁定时长映射：key 为第几次失败，value 为锁定时长（分钟）
     * <p>
     * 例：第5次失败锁10分钟、第6次失败锁11分钟 → {5:10, 6:11}
     */
    private Map<Integer, Long> lockMinutesMap = new HashMap<>();

    /**
     * Redis key 前缀
     */
    private String keyPrefix = "xht:login:lock";

    /**
     * 查询失败次数对应的锁定时长
     * <p>
     * 按失败次数精确匹配配置；配置映射为空时返回 null，
     * 未配置该失败次数时抛出业务异常。
     *
     * @param failCount 失败次数
     * @return 锁定时长（分钟），配置映射为空时返回 null
     */
    public Long getLockMinutes(int failCount) {
        if (CollectionUtils.isEmpty(lockMinutesMap)) {
            return null;
        }
        Long exact = lockMinutesMap.get(failCount);
        if (Objects.nonNull(exact)) {
            return exact;
        }
        throw new BusinessException("登录失败次数统计未配置");
    }

}
