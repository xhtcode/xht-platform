package com.xht.auth.authentication.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.auth.authentication.converter.IdpLoginLogPageConverter;
import com.xht.auth.authentication.dao.IdpLoginLogDao;
import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.auth.authentication.service.ITokenService;
import com.xht.framework.exception.BusinessException;
import com.xht.framework.exception.core.GlobalErrorStatusCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.oauth2.token.TokenInfoLightningCache;
import com.xht.framework.oauth2.utils.SecurityUtils;
import com.xht.framework.utils.StringUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 令牌服务实现类
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements ITokenService {

    private final OAuth2AuthorizationService authorizationService;

    private final TokenInfoLightningCache tokenInfoLightningCache;

    private final IdpLoginLogDao idpLoginLogDao;

    private final IdpLoginLogPageConverter idpLoginLogPageConverter;


    /**
     * 获取当前登录用户最近登录日志
     *
     * @return 登录日志列表（最近10条）
     */
    @Override
    public List<IdpLoginLogResponse> getUserLoginLog() {
        Page<IdpLoginLogEntity> page = PageTool.getPage(1, 10);
        IPage<IdpLoginLogEntity> loginLogPage = idpLoginLogDao.findPageByUserName(page, SecurityUtils.getUserName());
        return idpLoginLogPageConverter.toResponse(loginLogPage.getRecords());
    }


    /**
     * 检查令牌有效性
     *
     * @param token 令牌
     */
    @Override
    public void checkToken(String token) {
        if (StringUtils.isEmpty(token)) {
            throw new BusinessException(GlobalErrorStatusCode.UNAUTHORIZED);
        }
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        // 如果令牌不存在，返回 401 错误
        if (Objects.isNull(Optional.ofNullable(authorization).map(OAuth2Authorization::getAccessToken).orElse(null))) {
            throw new BusinessException(GlobalErrorStatusCode.UNAUTHORIZED);
        }
    }

    /**
     * 删除令牌
     *
     * @param token 令牌
     */
    @Override
    public void removeToken(String token) {
        if (StringUtils.isEmpty(token)) {
            log.warn("token 令牌为空，无法删除!");
            return;
        }
        // 删除 Token 信息缓存
        tokenInfoLightningCache.deleteTokenInfo(token);
        // 根据 Token 查询授权信息
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        // 处理自定义退出事件，保存相关日志
        SpringContextUtils.publishEvent(new LogoutSuccessEvent(new PreAuthenticatedAuthenticationToken("admin", "1234456")));
        // 清空 Access Token
        if (Objects.nonNull(authorization)) {
            // 处理自定义退出事件，保存相关日志
            SpringContextUtils.publishEvent(new LogoutSuccessEvent(new PreAuthenticatedAuthenticationToken(authorization.getPrincipalName(), authorization.getRegisteredClientId())));
            authorizationService.remove(authorization);
        }
    }

}
