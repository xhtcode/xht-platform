package com.xht.auth.security;

import com.xht.auth.security.web.authentication.AbstractXhtAuthenticationToken;
import com.xht.framework.common.constant.HttpConstants;
import com.xht.framework.common.enums.LogStatusEnum;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.core.properties.XhtConfigProperties;
import com.xht.framework.log.event.LoginLogApplicationEvent;
import com.xht.framework.log.event.LoginRequestInfo;
import com.xht.framework.utils.IpUtils;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import com.xht.framework.utils.mdc.TraceIdUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 登录日志工具类
 *
 * @author xht
 **/
public final class LoginLogUtils {

    /**
     * 异常登录类型
     */
    private static final String LOGIN_TYPE_UNKNOWN = "异常登录";

    /**
     * 未知账号
     */
    private static final String LOGIN_USER_UNKNOWN = "未知账号";

    /**
     * 保存登录成功日志
     *
     * @param request HTTP请求对象，用于获取请求信息和IP地址
     * @param authentication 认证对象，包含用户身份信息
     */
    public static void saveSuccessLog(HttpServletRequest request, Authentication authentication) {
        String userName = authentication.getName();
        LoginLogApplicationEvent event = new LoginLogApplicationEvent(userName, LogStatusEnum.NORMAL);
        if (authentication instanceof AbstractXhtAuthenticationToken authenticationToken) {
            event.setLoginType(Optional.of(authenticationToken).map(AbstractXhtAuthenticationToken::getLoginType).map(LoginTypeEnum::getValue).orElse(LOGIN_TYPE_UNKNOWN));
        } else {
            event.setLoginType(LOGIN_TYPE_UNKNOWN);
        }
        formatLog(event, request, null);
        SpringContextUtils.publishEvent(event);
    }

    /**
     * 保存登录失败日志
     *
     * @param request HTTP请求对象，用于获取请求信息和IP地址
     * @param authenticationRequest 认证请求对象，包含用户身份信息
     * @param errorMessage 登录失败原因描述
     */
    public static void saveErrorLog(HttpServletRequest request, Authentication authenticationRequest, String errorMessage) {
        if (Objects.isNull(authenticationRequest)) {
            return;
        }
        String userName = authenticationRequest.getName();
        LoginLogApplicationEvent event = new LoginLogApplicationEvent(userName, LogStatusEnum.ERROR);
        if (authenticationRequest instanceof AbstractXhtAuthenticationToken authenticationToken) {
            event.setLoginType(Optional.of(authenticationToken).map(AbstractXhtAuthenticationToken::getLoginType).map(LoginTypeEnum::getValue).orElse(LOGIN_TYPE_UNKNOWN));
        } else {
            event.setLoginType(LOGIN_TYPE_UNKNOWN);
        }
        formatLog(event, request, errorMessage);
        SpringContextUtils.publishEvent(event);
    }

    /**
     * 保存令牌端点登录成功日志（密码模式、手机号模式）
     *
     * @param request            HTTP请求对象，可为null
     * @param userName           登录账号（密码模式为用户名，手机号模式为手机号）
     * @param loginType          登录类型
     * @param accessToken        访问令牌
     * @param loginResponseInfo  登录响应信息
     */
    public static void saveTokenSuccessLog(HttpServletRequest request, String userName, LoginTypeEnum loginType,
                                           String accessToken, Map<String, Object> loginResponseInfo) {
        String logUserName = StringUtils.hasText(userName) ? userName : LOGIN_USER_UNKNOWN;
        LoginLogApplicationEvent event = new LoginLogApplicationEvent(logUserName, LogStatusEnum.NORMAL);
        event.setLoginType(Objects.nonNull(loginType) ? loginType.getValue() : LOGIN_TYPE_UNKNOWN);
        event.setAccessToken(accessToken);
        event.setLoginResponseInfo(loginResponseInfo);
        formatLog(event, request, null);
        SpringContextUtils.publishEvent(event);
    }

    /**
     * 保存令牌端点登录失败日志（密码模式、手机号模式）
     *
     * @param request      HTTP请求对象，可为null
     * @param userName     登录账号（密码模式为用户名，手机号模式为手机号）
     * @param loginType    登录类型
     * @param errorMessage 登录失败原因描述
     */
    public static void saveTokenErrorLog(HttpServletRequest request, String userName, LoginTypeEnum loginType,
                                         String errorMessage) {
        String logUserName = StringUtils.hasText(userName) ? userName : LOGIN_USER_UNKNOWN;
        LoginLogApplicationEvent event = new LoginLogApplicationEvent(logUserName, LogStatusEnum.ERROR);
        event.setLoginType(Objects.nonNull(loginType) ? loginType.getValue() : LOGIN_TYPE_UNKNOWN);
        formatLog(event, request, errorMessage);
        SpringContextUtils.publishEvent(event);
    }

    /**
     * 格式化登录日志
     * @param event 登录日志事件对象
     * @param request HTTP请求对象，用于获取请求信息和IP地址
     * @param errorMessage 登录失败原因描述
     */
    private static void formatLog(LoginLogApplicationEvent event, HttpServletRequest request, String errorMessage) {
        event.setApplicationName(SpringContextUtils.getApplicationName());
        event.setTraceId(TraceIdUtils.getTraceId());
        event.setAppName(SpringContextUtils.getConfigProperties().map(XhtConfigProperties::getAppName).orElse(null));
        event.setLoginTime(LocalDateTime.now());
        if (Objects.nonNull(request)) {
            event.setLoginIp(IpUtils.getClientIP(request));
            event.setLoginRequestInfo(new LoginRequestInfo(ServletUtils.getParamMap(request), ServletUtils.getHeaderMap(request)));
            event.setUserAgent(ServletUtils.getHeader(request, HttpConstants.Header.USER_AGENT.getValue()));
        }
        event.setLoginFailReason(errorMessage);
    }

}
