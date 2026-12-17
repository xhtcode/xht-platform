package com.xht.auth.security.web.authentication;

import com.xht.auth.security.LoginLogUtils;
import com.xht.auth.security.web.OAuth2ErrorHelper;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.oauth2.token.response.Oauth2ErrorResponse;
import com.xht.framework.oauth2.utils.SecurityUtils;
import com.xht.framework.security.constant.SecurityConstant;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import com.xht.framework.utils.ServletUtils;
import com.xht.framework.utils.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.util.Optional;

/**
 * Token认证失败处理器
 *
 * @author xht
 **/
@Slf4j
public class TokenEndpointFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) {
        log.error("Token认证失败处理器 :{}", exception.getMessage(), exception);
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        Oauth2ErrorResponse errorResponse = new Oauth2ErrorResponse();
        if (exception instanceof OAuth2AuthenticationException oauth2AuthenticationException) {
            OAuth2Error error = oauth2AuthenticationException.getError();
            String errorCode = error.getErrorCode();
            errorResponse.setError(errorCode);
            errorResponse.setErrorDescription(error.getDescription());
            errorResponse.setErrorUri(error.getUri());
            OAuth2ErrorHelper helper = new OAuth2ErrorHelper(error);
            httpStatus = helper.getHttpStatus();
            errorResponse.setCode(helper.getCode());
            errorResponse.setMessage(helper.getMessage());
        } else {
            errorResponse.setCode(500);
            errorResponse.setMessage(exception.getMessage());
        }
        Authentication authenticationRequest = exception.getAuthenticationRequest();
        boolean saveLog = true;
        String grantType = StringUtils.emptyToDefault(request.getParameter(SecurityConstant.REQUEST_OAUTH2_GRANT_TYPE), "unknown");
        String loginUserName = "";
        String loginType = switch (grantType) {
            case "password" -> {
                loginUserName = request.getParameter(SecurityConstant.REQUEST_USERNAME);
                yield LoginTypeEnum.PASSWORD.getValue();
            }
            case "phone" -> {
                loginUserName = request.getParameter(SecurityConstant.REQUEST_PHONE);
                yield LoginTypeEnum.PHONE.getValue();
            }
            case "authorization_code" -> "OAuth2 登录";
            default -> {
                saveLog = false;
                yield "未知" + grantType;
            }
        };
        if (saveLog) {
            Object principal = authenticationRequest.getPrincipal();
            String clientName = "";
            if (principal instanceof OAuth2ClientAuthenticationToken oAuth2ClientAuthenticationToken) {
                Optional<RegisteredClient> registeredClient = Optional.ofNullable(oAuth2ClientAuthenticationToken.getRegisteredClient());
                clientName = registeredClient.map(RegisteredClient::getClientName)
                        .orElse(null);
                loginUserName = registeredClient.map(RegisteredClient::getClientId)
                        .orElse(null);
            }

            boolean login = SecurityUtils.isLogin();
            if (login) {
                BasicUserDetails user = SecurityUtils.getUser();
                loginUserName = user.getUsername();
            }
            LoginLogUtils.saveTokenErrorLog(request, loginType, clientName, loginUserName, errorResponse.getErrorDescription());
        }
        ServletUtils.writeJson(response, httpStatus, errorResponse);
    }
}
