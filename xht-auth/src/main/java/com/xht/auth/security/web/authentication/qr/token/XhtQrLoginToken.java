package com.xht.auth.security.web.authentication.qr.token;

import com.xht.auth.security.web.authentication.AbstractXhtAuthenticationToken;
import com.xht.auth.security.web.authentication.qr.domain.QrCodeInfo;
import com.xht.framework.common.enums.LoginTypeEnum;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.Objects;

/**
 * 二维码登录认证令牌
 * 用于二维码扫码登录流程，承载二维码状态、用户主体、凭证及权限信息
 * 未认证阶段：存放二维码票据、二维码状态；认证成功后：存放用户详情、权限集合
 *
 * @author xht
 **/
@Slf4j
@Getter
public class XhtQrLoginToken extends AbstractXhtAuthenticationToken {

    /**
     * 用户主体信息
     * 未认证时：一般为二维码票据 / QrCodeInfo；认证成功后：为用户详情对象
     */
    private final Object principal;

    /**
     * 用户凭证信息
     * 二维码登录场景下可存放临时校验凭证，认证成功后会被清除
     */
    private Object credentials;

    /**
     * 构造【未认证】二维码登录令牌
     * 用于认证流程前期（PC 轮询、扫码阶段），标记认证未通过
     *
     * @param principal   主体信息（二维码票据或 QrCodeInfo）
     * @param credentials 凭证信息
     */
    public XhtQrLoginToken(Object principal, Object credentials) {
        super(LoginTypeEnum.QR_CODE, null);
        this.principal = principal;
        this.credentials = credentials;
        setAuthenticated(false);
    }

    /**
     * 构造【已认证】二维码登录令牌
     * 认证校验通过后构建，携带用户权限；登录类型固定为二维码登录
     *
     * @param principal   用户详情主体
     * @param credentials 凭证信息
     * @param authorities 用户权限集合
     */
    public XhtQrLoginToken(Object principal, Object credentials, Collection<? extends GrantedAuthority> authorities) {
        super(LoginTypeEnum.QR_CODE, authorities);
        this.principal = principal;
        this.credentials = credentials;
        super.setAuthenticated(true);
    }

    /**
     * 静态工厂：创建未认证二维码登录令牌
     * 用于扫码登录校验前，传入二维码信息、状态、凭证
     *
     * @param principal   主体信息
     * @param credentials 凭证
     * @return 未认证 XhtQrLoginToken
     */
    public static XhtQrLoginToken unauthenticated(Object principal, Object credentials) {
        return new XhtQrLoginToken(principal, credentials);
    }

    /**
     * 静态工厂：创建已认证二维码登录令牌
     * 由 QrCodeAuthenticationProvider 校验成功后调用，返回给认证管理器
     *
     * @param principal   用户详情主体
     * @param credentials 凭证
     * @param authorities 用户权限集合
     * @return 已认证 XhtQrLoginToken
     */
    public static XhtQrLoginToken authenticated(Object principal, Object credentials, Collection<? extends GrantedAuthority> authorities) {
        return new XhtQrLoginToken(principal, credentials, authorities);
    }

    /**
     * 清除敏感凭证
     * 认证成功后 Spring Security 会自动调用，清空凭证防止内存泄漏
     */
    @Override
    public void eraseCredentials() {
        super.eraseCredentials();
        this.credentials = null;
    }

    /**
     * 禁止外部直接修改认证标记
     * 认证状态只能通过带权限集合的构造函数设置为已认证
     *
     * @param isAuthenticated 是否认证
     */
    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
        Assert.isTrue(!isAuthenticated,
                "Cannot set this token to trusted - use constructor which takes a GrantedAuthority list instead");
        super.setAuthenticated(false);
    }

    /**
     * 获取登录用户名
     * 从 principal 中解析 QrCodeInfo，取出用户名
     *
     * @return 用户名，principal 为空时返回 null
     */
    @Override
    public String getName() {
        if (Objects.isNull(this.principal)) {
            return null;
        }
        if (this.principal instanceof QrCodeInfo qrCodeInfo) {
            return qrCodeInfo.getUserName();
        }
        return super.getName();
    }
}
