package com.xht.auth.security.web.authentication.qr.service.impl;

import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import com.xht.auth.security.web.authentication.qr.domain.QrCodeInfo;
import com.xht.auth.security.web.authentication.qr.domain.request.QrCodeLoginConfirmRequest;
import com.xht.auth.security.web.authentication.qr.domain.response.QrCodeGenerateResponse;
import com.xht.auth.security.web.authentication.qr.domain.response.QrCodeInfoScanResponse;
import com.xht.auth.security.web.authentication.qr.enums.QrCodeStatusEnum;
import com.xht.auth.security.web.authentication.qr.exception.QyLoginException;
import com.xht.auth.security.web.authentication.qr.manager.QrDataManager;
import com.xht.auth.security.web.authentication.qr.service.IQrLoginService;
import com.xht.framework.oauth2.utils.SecurityUtils;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 二维码登录接口实现
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QrLoginServiceImpl implements IQrLoginService {

    private final QrDataManager qrDataManager;

    private final RequestCache requestCache = new HttpSessionRequestCache();

    /**
     * 生成二维码登录码
     * 创建一个新的二维码，包含唯一的二维码ID，用于后续的扫码登录流程
     *
     * @return 二维码生成响应对象，包含二维码ID和相关信息
     */
    @Override
    public QrCodeGenerateResponse generateQrCode(HttpServletRequest request, HttpServletResponse response) {
        // 生成二维码唯一id
        QrCodeInfo qrCodeInfo = qrDataManager.generateQrId(requestCache, request, response);
        String qrCodeId = qrCodeInfo.getQrCodeId();
        // 生成二维码并转为base64
        String pngQrCode = QrCodeUtil.generateAsBase64(qrCodeId, new QrConfig(), "png");
        return new QrCodeGenerateResponse(qrCodeId, pngQrCode);
    }

    /**
     * 二维码登录扫码
     * 根据二维码ID扫码登录，返回登录成功信息
     *
     * @param qrCodeId 二维码ID
     * @return 二维码登录扫码响应对象，包含登录状态和相关信息
     */
    @Override
    public QrCodeInfoScanResponse qrCodeScan(String qrCodeId) {
        String userName = SecurityUtils.getUserName();
        BasicUserDetails user = SecurityUtils.getUser();
        QrCodeInfo qrCodeInfo = qrDataManager.getQrCodeInfo(qrCodeId).orElseThrow(() -> new QyLoginException("无效二维码."));
        // 验证状态
        if (!Objects.equals(qrCodeInfo.getQrCodeStatus(), QrCodeStatusEnum.WAITING)) {
            throw new QyLoginException("二维码已被其他人扫描，无法重复扫描.");
        }
        qrCodeInfo.setUserName(user.getName());
        qrCodeInfo.setNickName(user.getNickName());
        qrCodeInfo.setAvatarUrl(user.getUserAvatar());
        qrCodeInfo.setQrCodeTicket("2");
        qrCodeInfo.setQrCodeStatus(QrCodeStatusEnum.SCANNED);
        qrDataManager.updateQrCodeInfo(qrCodeInfo);
        QrCodeInfoScanResponse qrCodeInfoScanResponse = new QrCodeInfoScanResponse();
        qrCodeInfoScanResponse.setQrCodeId(qrCodeId);
        qrCodeInfoScanResponse.setUserName(userName);
        return qrCodeInfoScanResponse;
    }

    /**
     * 二维码登录确认
     * 根据二维码ID确认登录，返回登录成功信息
     *
     * @param request 登录确认请求对象，包含二维码ID和用户信息
     */
    @Override
    public void qrCodeConfirm(QrCodeLoginConfirmRequest request) {
        String qrCodeId = request.getQrCodeId();
        String qrCodeTicket = request.getQrCodeTicket();
        boolean loginConsent = request.getConsent();
        BasicUserDetails user = SecurityUtils.getUser();
        QrCodeInfo qrCodeInfo = qrDataManager.getQrCodeInfo(qrCodeId).orElseThrow(() -> new QyLoginException("无效二维码."));
        if (!loginConsent) {
            qrDataManager.removeQrInfo(qrCodeInfo);
            throw new QyLoginException("用户取消了授权");
        }
        if (!Objects.equals(qrCodeInfo.getQrCodeStatus(), QrCodeStatusEnum.SCANNED)) {
            throw new QyLoginException("二维码已被其他人扫描，无法重复扫描.");
        }
        if (!Objects.equals(qrCodeInfo.getQrCodeTicket(), qrCodeTicket)) {
            throw new QyLoginException("登录确认失败，请重新扫描二维码.");
        }
        if (!Objects.equals(qrCodeInfo.getUserName(), user.getName())) {
            throw new QyLoginException("非法请求，二维码盗刷");
        }
        qrCodeInfo.setQrCodeStatus(QrCodeStatusEnum.CONFIRMED);
        // 存储用户信息 更新二维码信息
        qrDataManager.saveUserData(qrCodeInfo, user);
        qrDataManager.updateQrCodeInfo(qrCodeInfo);
    }

}