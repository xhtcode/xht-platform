package com.xht.auth.security.oauth2.server.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;

import java.util.Map;

@Slf4j
public abstract class OAuth2ErrorMsgUtil {

    private static final Map<String, String> ERROR_MAP = Map.ofEntries(
            Map.entry(OAuth2ErrorCodes.INVALID_REQUEST, "请求参数错误，缺少必填参数、参数格式非法或重复"),
            Map.entry(OAuth2ErrorCodes.UNAUTHORIZED_CLIENT, "该客户端无权使用当前授权方式"),
            Map.entry(OAuth2ErrorCodes.ACCESS_DENIED, "拒绝访问，用户拒绝授权或权限不足"),
            Map.entry(OAuth2ErrorCodes.UNSUPPORTED_RESPONSE_TYPE, "不支持的 response_type 响应类型"),
            Map.entry(OAuth2ErrorCodes.INVALID_SCOPE, "请求的 scope 无效、未知或超出客户端允许范围"),
            Map.entry(OAuth2ErrorCodes.INSUFFICIENT_SCOPE, "token 权限不足，缺少访问资源所需 scope"),
            Map.entry(OAuth2ErrorCodes.INVALID_TOKEN, "token 无效：已过期、已撤销、签名错误或格式损坏"),
            Map.entry(OAuth2ErrorCodes.SERVER_ERROR, "授权服务器内部异常"),
            Map.entry(OAuth2ErrorCodes.TEMPORARILY_UNAVAILABLE, "授权服务器临时不可用，可能过载或维护中"),
            Map.entry(OAuth2ErrorCodes.INVALID_CLIENT, "客户端认证失败：clientId 不存在、密钥错误或认证方式不支持"),
            Map.entry(OAuth2ErrorCodes.INVALID_GRANT, "授权凭证无效：code 已使用/过期、refresh_token 失效、回调地址不匹配"),
            Map.entry(OAuth2ErrorCodes.UNSUPPORTED_GRANT_TYPE, "不支持当前 grant_type 授权模式"),
            Map.entry(OAuth2ErrorCodes.UNSUPPORTED_TOKEN_TYPE, "令牌撤销接口不支持该类型 token"),
            Map.entry(OAuth2ErrorCodes.INVALID_REDIRECT_URI, "重定向地址 redirect_uri 非法，未在客户端注册"),
            Map.entry(OAuth2ErrorCodes.INVALID_DPOP_PROOF, "DPoP 证明 JWT 校验失败")
    );

    /**
     * 根据 error 码获取提示文案
     */
    public static String getMessage(String errorCode, String defaultValue) {
        return ERROR_MAP.getOrDefault(errorCode, defaultValue);
    }
}
