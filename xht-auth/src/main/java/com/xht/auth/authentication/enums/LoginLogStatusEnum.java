package com.xht.auth.authentication.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.xht.framework.common.enums.XhtEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * 登录状态
 *
 * @author xht
 */
@Slf4j
@Getter
@AllArgsConstructor
public enum LoginLogStatusEnum implements XhtEnum<Integer> {
    /**
     * 登录失败
     */
    FAIL(0, "登录失败"),
    /**
     * 登录成功
     */
    SUCCESS(1, "登录成功"),
    /**
     * 登出
     */
    LOGOUT(2, "登出");
    @JsonValue
    private final Integer value;
    private final String desc;
}

