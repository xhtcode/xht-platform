package com.xht.platform.config;

import com.xht.framework.oauth2.introspection.ResourceOpaqueTokenIntrospector;
import com.xht.framework.oauth2.token.TokenInfoLightningCache;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import com.xht.platform.system.domain.bo.UserAuthorityBO;
import com.xht.platform.system.service.IUserAuthorityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;

/**
 * 描述 ：资源服务器令牌解析装配
 * <p>
 * 框架默认的 {@link ResourceOpaqueTokenIntrospector} 只把令牌里的 {@code USER_INFO} 反序列化成
 * {@link BasicUserDetails}。权限不再内嵌令牌后，需要在解析结果上按 userId 补齐角色与菜单权限。
 * <p>
 * 这里用 {@code @Primary} 覆盖框架注册的同类型 Bean，框架代码无需改动。
 *
 * @author xht
 **/
@Slf4j
@Configuration(proxyBeanMethods = false)
public class PermissionIntrospectorConfiguration {

    /**
     * 本地权限令牌解析器
     * <p>标注 {@code @Primary}，使资源服务器的构造注入优先使用本实现。</p>
     *
     * @param tokenInfoLightningCache     令牌缓存
     * @param resourceServerProperties    资源服务器配置（取 opaque token 内省参数）
     * @param userAuthorityService        用户权限快照服务
     * @return 令牌解析器
     */
    @Primary
    @Bean
    public OpaqueTokenIntrospector localPermissionTokenIntrospector(TokenInfoLightningCache tokenInfoLightningCache,
                                                                   OAuth2ResourceServerProperties resourceServerProperties,
                                                                   IUserAuthorityService userAuthorityService) {
        log.info("启用本地权限令牌解析器：令牌不再内嵌权限，按 userId 解析角色与菜单");
        return new LocalPermissionTokenIntrospector(tokenInfoLightningCache, resourceServerProperties, userAuthorityService);
    }

    /**
     * 启动自检：确认本地解析器已取代框架默认实现
     * <p>
     * 若 {@code @Primary} 未生效，令牌解析仍走框架默认实现，权限会全部为空，
     * 表现为所有受 {@code @CheckRole} / {@code @CheckMenu} 保护的接口 403。
     * 这里选择启动即失败，避免故障推迟到线上请求才暴露。
     *
     * @param introspector 实际注入的令牌解析器（应为本地实现）
     * @return 启动自检任务
     */
    @Bean
    public ApplicationRunner permissionIntrospectorChecker(OpaqueTokenIntrospector introspector) {
        return args -> {
            if (!(introspector instanceof LocalPermissionTokenIntrospector)) {
                throw new IllegalStateException("本地权限令牌解析器未生效，实际注入的是 " + introspector.getClass().getName()
                        + "，请检查 @Primary 是否被覆盖或存在多个 OpaqueTokenIntrospector Bean");
            }
            log.info("权限解析自检通过，令牌解析器={}", introspector.getClass().getName());
        };
    }

    /**
     * 在框架解析结果上补齐本地权限
     */
    static class LocalPermissionTokenIntrospector extends ResourceOpaqueTokenIntrospector {

        private final IUserAuthorityService userAuthorityService;

        LocalPermissionTokenIntrospector(TokenInfoLightningCache tokenInfoLightningCache,
                                        OAuth2ResourceServerProperties resourceServerProperties,
                                        IUserAuthorityService userAuthorityService) {
            super(tokenInfoLightningCache, resourceServerProperties.getOpaquetoken());
            this.userAuthorityService = userAuthorityService;
        }

        /**
         * 解析令牌并补齐权限
         * <p>
         * 客户端凭证模式下没有用户上下文，直接返回；用户不存在或已删除时保持原样，
         * 由后续的权限校验拒绝请求，而不是在此处抛异常。
         *
         * @param token 访问令牌
         * @return 认证主体
         */
        @Override
        public OAuth2AuthenticatedPrincipal introspect(String token) {
            OAuth2AuthenticatedPrincipal principal = super.introspect(token);
            if (!(principal instanceof BasicUserDetails user) || user.getUserId() == null) {
                return principal;
            }
            UserAuthorityBO authority = userAuthorityService.findByUserId(user.getUserId());
            if (authority == null) {
                log.warn("令牌对应用户不存在或已删除，保持空权限，userId={}", user.getUserId());
                return principal;
            }
            user.setRoleCodes(authority.getRoleCodes());
            user.setMenuButtonCodes(authority.getMenuButtonCodes());
            user.setUserMobile(authority.getUserPhone());
            if (authority.getUserStatus() != null) {
                user.setUserStatus(authority.getUserStatus());
            }
            return user;
        }
    }

}
