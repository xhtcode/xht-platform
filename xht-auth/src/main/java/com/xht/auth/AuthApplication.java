package com.xht.auth;

import com.xht.auth.constant.AuthorizationConstant;
import com.xht.framework.swagger.autoconfigure.EnableCustomSwagger;
import com.xht.framework.utils.spring.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import java.util.Objects;

/**
 * 认证服务启动类
 *
 * @author xht
 **/
@Slf4j
@EnableCustomSwagger
@EnableDiscoveryClient
@SpringBootApplication
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        String[] activeProfiles = SpringContextUtils.getActiveProfiles();
        if (Objects.nonNull(activeProfiles)) {
            for (String profile : activeProfiles) {
                if (profile.equals(AuthorizationConstant.FRONTEND_BUNDLE)) {
                    log.info("前端构建产物随 jar 内置到 classpath:/static");
                }
                if (profile.equals(AuthorizationConstant.FRONTEND_NO_BUNDLE)) {
                    log.info("前端构建产物不随 jar 内置到 classpath:/static");
                }
            }
        }
    }

}
