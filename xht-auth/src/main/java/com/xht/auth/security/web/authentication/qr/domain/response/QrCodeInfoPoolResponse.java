package com.xht.auth.security.web.authentication.qr.domain.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xht.auth.security.web.authentication.qr.enums.QrCodeStatusEnum;
import lombok.Data;

/**
 * 描述： 二维码信息池响应
 *
 * @author xht
 **/
@Data
public class QrCodeInfoPoolResponse {

    /**
     * 二维码ID
     */
    private String qrCodeId;

    /**
     * 二维码状态
     */
    private QrCodeStatusEnum qrCodeStatus;

    /**
     * 扫描人头像
     */
    private String avatarUrl;

    /**
     * 扫描人昵称
     */
    private String userName;

    @JsonIgnore
    public String getQrCodeStatusDesc() {
        return qrCodeStatus.getDesc();
    }
}
