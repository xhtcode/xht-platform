package com.xht.auth.security.web.authentication.qr.service;

import com.xht.auth.security.web.authentication.qr.domain.request.QrCodeLoginConfirmRequest;
import com.xht.auth.security.web.authentication.qr.domain.response.QrCodeGenerateResponse;
import com.xht.auth.security.web.authentication.qr.domain.response.QrCodeInfoScanResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 二维码登录服务接口
 *
 * @author xht
 */
public interface IQrLoginService {

    /**
     * 生成二维码登录码
     * 创建一个新的二维码，包含唯一的二维码ID，用于后续的扫码登录流程
     *
     * @return 二维码生成响应对象，包含二维码ID和相关信息
     */
    QrCodeGenerateResponse generateQrCode(HttpServletRequest request, HttpServletResponse response);

    /**
     * 二维码登录扫码
     * 根据二维码ID扫码登录，返回登录成功信息
     *
     * @param qrCodeId 二维码ID
     * @return 二维码登录扫码响应对象，包含登录状态和相关信息
     */
    QrCodeInfoScanResponse qrCodeScan(String qrCodeId);

    /**
     * 二维码登录确认
     * 根据二维码ID确认登录，返回登录成功信息
     *
     * @param request 登录确认请求对象，包含二维码ID和用户信息
     */
    void qrCodeConfirm(QrCodeLoginConfirmRequest request);
}