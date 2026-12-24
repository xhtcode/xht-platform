package com.xht.auth.security.web.authentication.qr.exception;

import com.xht.auth.security.web.authentication.qr.domain.QrCodeInfo;
import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

/**
 * 自定义二维码登录异常
 *
 * @author xht
 **/
@Getter
public class QyLoginException extends AuthenticationException {

    private QrCodeInfo qrCodeInfo;

    public QyLoginException(String msg) {
        super(msg);
    }

    public QyLoginException(String msg, QrCodeInfo qrCodeInfo) {
        super(msg);
        this.qrCodeInfo = qrCodeInfo;
    }

    public QyLoginException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
