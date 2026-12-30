package com.xht.framework.log.autoconfigure;

import com.xht.framework.log.aspect.MethodTimeAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 日志自动装配
 *
 * @author xht
 **/
@Slf4j
@Configuration(proxyBeanMethods = false)
public class LogAutoConfiguration {

    public LogAutoConfiguration() {
        log.debug("【xht-log-spring-boot-starter】 启动成功！");
    }

    /**
     * 方法执行时间统计切面
     *
     * @return {@link MethodTimeAspect} 方法计时切面实例
     */
    @Bean
    public MethodTimeAspect methodTimeAspect() {
        return new MethodTimeAspect();
    }

}