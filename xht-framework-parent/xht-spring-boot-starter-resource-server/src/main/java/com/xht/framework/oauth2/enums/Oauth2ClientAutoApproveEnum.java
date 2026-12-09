package com.xht.framework.oauth2.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.xht.framework.common.enums.XhtEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * OAuth2 client 自动授权枚举值
 *
 * @author xht
 **/
@Getter
@AllArgsConstructor
public enum Oauth2ClientAutoApproveEnum implements XhtEnum<Integer> {

    /**
     * 停用
     */
    NO(0, false),
    /**
     * 正常
     */
    YES(1, true),
    ;

    @JsonValue
    private final Integer value;

    private final Boolean autoApprove;

    public static Oauth2ClientAutoApproveEnum of(Integer code) {
        for (Oauth2ClientAutoApproveEnum value : values()) {
            if (value.value.equals(code)) {
                return value;
            }
        }
        return null;
    }

}
