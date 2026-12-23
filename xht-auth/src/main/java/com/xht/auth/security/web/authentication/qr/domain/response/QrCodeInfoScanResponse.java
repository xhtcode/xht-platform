package com.xht.auth.security.web.authentication.qr.domain.response;

import lombok.Data;

/**
 * 描述：
 *
 * @author xht
 **/
@Data
public class QrCodeInfoScanResponse {

    /**
     * 二维码ID
     */
    private String qrCodeId;

    /**
     * 用户名
     */
    private String userName;

}
