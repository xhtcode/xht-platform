package com.xht.auth.security;

import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.auth.authentication.enums.LoginLogStatusEnum;
import com.xht.auth.event.LoginLogApplicationEvent;
import com.xht.auth.security.web.authentication.AbstractXhtAuthenticationToken;
import com.xht.framework.common.constant.HttpConstants;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.core.properties.XhtConfigProperties;
import com.xht.framework.security.domain.RequestUserBO;
import com.xht.framework.utils.IpUtils;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import com.xht.framework.utils.mdc.TraceIdUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * 登录日志工具类
 *
 * @author xht
 **/
@Slf4j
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
     * 保存登录成功日志（页面表单登录、手机号登录）
     *
     * @param request        HTTP请求对象，用于获取请求信息和IP地址
     * @param authentication 认证对象，包含用户身份信息
     */
    public static void saveSuccessLog(HttpServletRequest request, Authentication authentication) {
        if (Objects.isNull(authentication)) {
            return;
        }
        IdpLoginLogEntity entity = new IdpLoginLogEntity();
        entity.setTraceId(TraceIdUtils.getTraceId());
        entity.setAppName(resolveAppName(null));
        entity.setLoginStatus(LoginLogStatusEnum.SUCCESS);
        entity.setUserName(StringUtils.emptyToDefault(authentication.getName(), LOGIN_USER_UNKNOWN));
        entity.setLoginType(resolveLoginType(authentication));
        entity.setTokenValue(null);
        entity.setResultMsg(null);
        entity.setLoginTime(LocalDateTime.now());
        fillInfo(request, entity);
        publish(entity);
    }

    /**
     * 保存登录失败日志（页面表单登录、手机号登录）
     *
     * @param request               HTTP请求对象，用于获取请求信息和IP地址
     * @param authenticationRequest 认证请求对象，包含用户身份信息
     * @param errorMessage          登录失败原因描述
     */
    public static void saveErrorLog(HttpServletRequest request, Authentication authenticationRequest, String errorMessage) {
        if (Objects.isNull(authenticationRequest)) {
            return;
        }
        IdpLoginLogEntity entity = new IdpLoginLogEntity();
        entity.setTraceId(TraceIdUtils.getTraceId());
        entity.setAppName(resolveAppName(null));
        entity.setLoginStatus(LoginLogStatusEnum.FAIL);
        entity.setUserName(StringUtils.emptyToDefault(authenticationRequest.getName(), LOGIN_USER_UNKNOWN));
        entity.setLoginType(resolveLoginType(authenticationRequest));
        entity.setTokenValue(null);
        entity.setResultMsg(errorMessage);
        entity.setLoginTime(LocalDateTime.now());
        fillInfo(request, entity);
        publish(entity);
    }

    /**
     * 保存令牌端点登录成功日志（密码模式、手机号模式）
     *
     * @param request       HTTP请求对象，可为null
     * @param requestUserBO 用户请求信息
     * @param appName       应用名称（取 OAuth2 客户端名称）
     * @param userName      登录账号（密码模式为用户名，手机号模式为手机号）
     * @param tokenValue    访问令牌
     */
    public static void saveTokenSuccessLog(HttpServletRequest request, RequestUserBO requestUserBO, String appName, String userName, String tokenValue) {
        IdpLoginLogEntity entity = new IdpLoginLogEntity();
        entity.setTraceId(TraceIdUtils.getTraceId());
        entity.setAppName(resolveAppName(appName));
        entity.setLoginStatus(LoginLogStatusEnum.SUCCESS);
        entity.setUserName(StringUtils.emptyToDefault(userName, LOGIN_USER_UNKNOWN));
        entity.setLoginType(requestUserBO.getGrantType());
        entity.setTokenValue(tokenValue);
        entity.setResultMsg(null);
        entity.setLoginTime(LocalDateTime.now());
        fillInfo(request, entity);
        publish(entity);
    }

    /**
     * 保存令牌端点登录失败日志（密码模式、手机号模式）
     *
     * @param request       HTTP请求对象，可为null
     * @param requestUserBO 用户请求信息
     * @param appName       应用名称（取 OAuth2 客户端名称）
     * @param userName      登录账号（密码模式为用户名，手机号模式为手机号）
     * @param errorMessage  登录失败原因描述
     */
    public static void saveTokenErrorLog(HttpServletRequest request, RequestUserBO requestUserBO, String appName, String userName, String errorMessage) {
        IdpLoginLogEntity entity = new IdpLoginLogEntity();
        entity.setTraceId(TraceIdUtils.getTraceId());
        entity.setAppName(resolveAppName(appName));
        entity.setLoginStatus(LoginLogStatusEnum.FAIL);
        entity.setUserName(StringUtils.emptyToDefault(userName, LOGIN_USER_UNKNOWN));
        entity.setLoginType(requestUserBO.getGrantType());
        entity.setTokenValue(null);
        entity.setResultMsg(errorMessage);
        entity.setLoginTime(LocalDateTime.now());
        fillInfo(request, entity);
        publish(entity);
    }

    /**
     * 填充请求相关信息（客户端IP、登录IP、User-Agent及解析结果）
     *
     * @param request HTTP请求对象，可为null
     * @param entity  登录日志实体
     */
    private static void fillInfo(HttpServletRequest request, IdpLoginLogEntity entity) {
        if (Objects.isNull(request)) {
            return;
        }
        entity.setClientIp(IpUtils.getMultistageReverseProxyIp(request.getRemoteAddr()));
        entity.setLoginIp(IpUtils.getClientIP(request));
        String userAgent = ServletUtils.getHeader(request, HttpConstants.Header.USER_AGENT.getValue());
        entity.setUserAgent(userAgent);
        fillUserAgentInfo(entity, userAgent);
    }

    /**
     * 解析应用名称，为空时取当前服务配置的应用名称
     *
     * @param appName 应用名称
     * @return 应用名称
     */
    private static String resolveAppName(String appName) {
        return StringUtils.hasText(appName)
                ? appName
                : SpringContextUtils.getConfigProperties().map(XhtConfigProperties::getAppName).orElse(null);
    }

    /**
     * 解析 User-Agent 中的操作系统与浏览器信息
     *
     * @param entity    登录日志实体
     * @param userAgent 浏览器/客户端标识
     */
    private static void fillUserAgentInfo(IdpLoginLogEntity entity, String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return;
        }
        try {
            UserAgent ua = UserAgentUtil.parse(userAgent);
            if (Objects.isNull(ua)) {
                return;
            }
            if (Objects.nonNull(ua.getOs())) {
                entity.setOs(ua.getOs().getName());
            }
            if (Objects.nonNull(ua.getBrowser())) {
                entity.setBrowser(ua.getBrowser().getName());
            }
        } catch (Exception e) {
            log.debug("解析User-Agent失败, userAgent={}", userAgent, e);
        }
    }

    /**
     * 解析认证对象的登录类型
     *
     * @param authentication 认证对象
     * @return 登录类型
     */
    private static String resolveLoginType(Authentication authentication) {
        if (authentication instanceof AbstractXhtAuthenticationToken authenticationToken) {
            return Optional.ofNullable(authenticationToken.getLoginType()).map(LoginTypeEnum::getValue).orElse(LOGIN_TYPE_UNKNOWN);
        }
        return LOGIN_TYPE_UNKNOWN;
    }

    /**
     * 发布登录日志事件
     *
     * @param entity 登录日志实体
     */
    private static void publish(IdpLoginLogEntity entity) {
        try {
            SpringContextUtils.publishEvent(new LoginLogApplicationEvent(entity));
        } catch (Exception e) {
            log.warn("发布登录日志事件失败, userName={}", entity.getUserName(), e);
        }
    }

}
