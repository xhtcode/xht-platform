package com.xht.auth.security.web.authentication.qr.domain.response;

import com.xht.auth.security.web.authentication.qr.enums.QrCodeStatusEnum;
import lombok.Data;

/**
 * 描述： 登录二维码信息响应类
 *
 * @author xht
 **/
@Data
public class QrCodeInfoResponse {

    /**
     * 二维码id
     */
    private String qrCodeId;

    /**
     * 扫描用户名称
     */
    private String scanUserName;

    /**
     * 二维码图片地址
     */
    private QrCodeStatusEnum qrCodeStatus;

}
