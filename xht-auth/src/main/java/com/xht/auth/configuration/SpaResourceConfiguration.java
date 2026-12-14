package com.xht.auth.configuration;

import com.xht.auth.constant.AuthorizationConstant;
import com.xht.auth.filter.SpaHistoryFallbackFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * 单 jar 部署下的前端静态资源托管配置
 *
 * <p>前端构建产物随 jar 内置到 classpath:/static，由 Spring Boot 默认静态资源处理器提供；
 * 此处仅注册 history 路由回退过滤器，解决刷新非根路径时的 404。</p>
 *
 * @author xht
 */
@Profile(AuthorizationConstant.FRONTEND_BUNDLE)
@Configuration(proxyBeanMethods = false)
public class SpaResourceConfiguration {

    /**
     * 注册前端 history 路由回退过滤器
     *
     * @return 回退过滤器
     */
    @Bean
    public SpaHistoryFallbackFilter spaHistoryFallbackFilter() {
        return new SpaHistoryFallbackFilter();
    }

}
