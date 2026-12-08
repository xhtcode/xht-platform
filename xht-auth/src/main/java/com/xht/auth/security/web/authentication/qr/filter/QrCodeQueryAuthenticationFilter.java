package com.xht.auth.security.web.authentication.qr.filter;

import com.xht.auth.security.web.authentication.qr.domain.QrCodeInfo;
import com.xht.auth.security.web.authentication.qr.domain.response.QrCodeLoginFetchResponse;
import com.xht.auth.security.web.authentication.qr.enums.QrCodeStatusEnum;
import com.xht.auth.security.web.authentication.qr.exception.QyLoginException;
import com.xht.framework.common.domain.R;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.log.LogMessage;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
public class QrCodeQueryAuthenticationFilter extends QrCodeAbstractAuthenticationFilter {

    /**
     * 二维码登录确认标记（请求域），成功处理器据此在响应中回传 confirmed 状态
     */
    public static final String QR_LOGIN_CONFIRMED_ATTR = "qrLoginConfirmed";

    @Setter
    private RememberMeServices rememberMeServices;


    public QrCodeQueryAuthenticationFilter(String defaultFilterProcessesUrl) {
        super(defaultFilterProcessesUrl);
    }

    /**
     * 抽象二维码登录过滤器
     *
     * @param request  请求
     * @param response 响应
     * @param chain    过滤器链
     */
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String username = "测试";
        this.logger.debug(LogMessage.format("Creating new persistent login for user %s", username));
        String qrCodeId = request.getParameter("qrCodeId");
        try {
            QrCodeInfo qrCodeInfo = qrDataManager.getQrCodeInfo(qrCodeId).orElse(null);
            // 无效二维码或二维码已过期
            if (Objects.isNull(qrCodeInfo)) {
                ServletUtils.writeJson(response, R.error().msg("无效二维码").build(createQrCodeResponse(null, null)));
                return;
            }
            boolean qrCodeExpire = qrCodeInfo.getExpiresTime().isBefore(LocalDateTime.now());
            if (qrCodeExpire) {
                qrCodeInfo.setQrCodeStatus(QrCodeStatusEnum.EXPIRED);
                qrDataManager.removeQrInfo(qrCodeInfo);
                // 二维码已过期
                ServletUtils.writeJson(response, R.error().msg("二维码已到期").build(createQrCodeResponse(qrCodeInfo, null)));
                return;
            }
            if (Objects.equals(qrCodeInfo.getQrCodeStatus(), QrCodeStatusEnum.WAITING)) {
                ServletUtils.writeJson(response, R.ok().build(createQrCodeResponse(qrCodeInfo, null)));
                return;
            }
            if (Objects.equals(qrCodeInfo.getQrCodeStatus(), QrCodeStatusEnum.SCANNED)) {
                ServletUtils.writeJson(response, R.ok().build(createQrCodeResponse(qrCodeInfo, null)));
                return;
            }
            BasicUserDetails userData = qrDataManager.getUserData(qrCodeInfo);
            if (userData == null) {
                throw new QyLoginException("用户信息获取失败!");
            }
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userData, null, userData.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            sessionStrategy.onAuthentication(authenticationToken, request, response);
            rememberMeServices.loginSuccess(request, response, authenticationToken);
            qrDataManager.removeQrInfo(qrCodeInfo);
            // 标记本次轮询已完成登录，供成功处理器在响应体中回传 confirmed 状态，前端据此停止轮询
            request.setAttribute(QR_LOGIN_CONFIRMED_ATTR, Boolean.TRUE);
            successHandler.onAuthenticationSuccess(request, response, authenticationToken);
        } catch (Exception e) {
            log.error("二维码登录失败: {}", e.getMessage(), e);
            AuthenticationException authenticationException = new QyLoginException(e.getMessage(), e);
            failureHandler.onAuthenticationFailure(request, response, authenticationException);
        }
    }

    public QrCodeLoginFetchResponse createQrCodeResponse(QrCodeInfo qrCodeInfo, BasicUserDetails userData) {
        QrCodeLoginFetchResponse response = new QrCodeLoginFetchResponse();
        if (Objects.nonNull(qrCodeInfo)) {
            response.setQrCodeStatus(qrCodeInfo.getQrCodeStatus());
            response.setBeforeLoginRequestUri(qrCodeInfo.getBeforeLoginRequestUri());
            response.setBeforeLoginQueryString(qrCodeInfo.getBeforeLoginQueryString());
            response.setName(qrCodeInfo.getName());
        } else {
            response.setQrCodeStatus(QrCodeStatusEnum.EXPIRED);
        }
        return response;
    }

}