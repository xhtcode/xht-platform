package com.xht.auth.security.web.authentication.qr.filter;

import com.xht.auth.security.web.authentication.AbstractXhtAuthenticationFilter;
import com.xht.auth.security.web.authentication.qr.domain.QrCodeInfo;
import com.xht.auth.security.web.authentication.qr.enums.QrCodeStatusEnum;
import com.xht.auth.security.web.authentication.qr.exception.QyLoginException;
import com.xht.auth.security.web.authentication.qr.manager.AbstractQrManager;
import com.xht.auth.security.web.authentication.qr.token.XhtQrLoginToken;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Setter;
import org.springframework.security.core.AuthenticationException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 表单登录过滤器
 *
 * @author xht
 **/
@Setter
public class XhtQrCodeLoginFilter extends AbstractXhtAuthenticationFilter<XhtQrLoginToken> {

    private AbstractQrManager qrDataManager;

    /**
     * 构造函数，初始化表单登录过滤器的登录处理URL
     *
     * @param loginUrl 表单登录的登录处理URL，不能为空
     */
    public XhtQrCodeLoginFilter(String loginUrl) {
        super(loginUrl);
    }

    /**
     * 创建认证Token对象
     * <p>
     * 该方法由子类实现，用于从HTTP请求中提取认证信息并创建对应的认证Token对象。
     * 通常包括获取用户名、密码、验证码等认证凭据，并封装为XhtFormLoginToken实例。
     * </p>
     *
     * @param request HTTP请求对象，包含认证所需的参数
     * @return 认证Token对象，用于后续的身份验证流程
     */
    @Override
    protected XhtQrLoginToken createAuthenticationToken(HttpServletRequest request) {
        String qrCodeId = obtainParameter(request, "qrCodeId");
        QrCodeInfo qrCodeInfo = qrDataManager.getQrCodeInfo(qrCodeId).orElse(null);
        return XhtQrLoginToken.unauthenticated(qrCodeInfo, qrCodeId);
    }

    /**
     * 检查认证Token的有效性
     * <p>
     * 该方法由子类实现，用于在正式认证前对Token进行预检查。
     * 可以包括验证验证码是否正确、检查账号状态、验证请求参数完整性等操作。
     * 如果检查不通过，应抛出相应的认证异常。
     * </p>
     *
     * @param authenticationToken 待检查的认证Token对象
     * @throws AuthenticationException 当Token检查不通过时抛出异常
     */
    @Override
    protected void checkAuthentication(XhtQrLoginToken authenticationToken) {
        QrCodeInfo qrCodeInfo = (QrCodeInfo) authenticationToken.getPrincipal();
        if (Objects.isNull(qrCodeInfo)) {
            throw new QyLoginException("查询不到二维码信息");
        }
        QrCodeStatusEnum qrCodeStatus = qrCodeInfo.getQrCodeStatus();
        boolean qrCodeExpire = qrCodeInfo.getExpiresTime().isBefore(LocalDateTime.now());
        if (qrCodeExpire) {
            qrDataManager.removeQrInfo(qrCodeInfo);
            throw new QyLoginException("二维码已过期");
        }
        if (Objects.equals(qrCodeStatus, QrCodeStatusEnum.WAITING)) {
            throw new QyLoginException("等待用户扫码", qrCodeInfo);
        }
        if (Objects.equals(qrCodeStatus, QrCodeStatusEnum.SCANNED)) {
            throw new QyLoginException("二维码状态无效", qrCodeInfo);
        }
    }


}
