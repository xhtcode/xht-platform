package com.xht.auth.configuration.properties;

import cn.hutool.core.util.StrUtil;
import com.xht.framework.cache.core.CacheConstant;
import com.xht.framework.cache.utils.Keys;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录方式配置属性
 * 统一管理各类登录方式开关、请求参数字段名称，包含：表单登录、二维码登录、手机号验证码登录
 * 配置前缀：xht.security.login
 *
 * @author xht
 */
@Data
@Component
@ConfigurationProperties(prefix = "xht.security.login")
public class XhtLoginProperties {

    /**
     * 静态资源登录URL
     */
    private String staticLoginUrl;

    /**
     * 二维码登录配置
     */
    private QrCodeLoginProperties qrCode = new QrCodeLoginProperties();

    /**
     * 账号密码表单登录配置
     */
    private FormLoginProperties form = new FormLoginProperties();

    /**
     * 手机号验证码登录配置
     */
    private PhoneLogin phone = new PhoneLogin();

    /**
     * 二维码登录配置
     * 继承 EnableProperties，自带启用/禁用开关，默认开启
     */
    @Data
    public static class QrCodeLoginProperties {

        /**
         * 二维码过期时间
         */
        private Long timeout = 60 * 10L;

        /**
         * 二维码redis缓存信息前缀
         */
        private String keyPrefix = "xht:login:qrcode";

        /**
         * 获取二维码缓存信息key
         *
         * @param key 二维码信息
         * @return 二维码缓存信息key
         */
        public String formatterKey(String... key) {
            String keyPrefix = StrUtil.removeSuffix(this.keyPrefix, CacheConstant.REDIS_KEY_DELIMITED);
            return Keys.createKey(keyPrefix, key);
        }

    }

    /**
     * 账号密码表单登录配置
     * 继承 EnableProperties，自带启用/禁用开关，默认开启
     */
    @Data
    public static class FormLoginProperties {

        /**
         * 登录请求URL
         */
        private String LoginUrl = "/sso/unLogin";

        /**
         * 登录请求中【用户名】参数名称
         */
        private String usernameParameter = "username";

        /**
         * 登录请求中【密码】参数名称
         */
        private String passwordParameter = "password";

        /**
         * 登录请求中【验证码唯一标识 key】参数名称
         * 用于后端从缓存中匹配对应的验证码
         */
        private String captchaKeyParameter = "captchaKey";

        /**
         * 登录请求中【用户输入验证码值】参数名称
         */
        private String captchaCodeParameter = "captchaCode";

        /**
         * 登录请求中【服务协议勾选标识】参数名称
         */
        private String agreementParameter = "agreement";
    }

    /**
     * 手机号验证码登录配置
     * 继承 EnableProperties，自带启用/禁用开关，默认开启
     */
    @Data
    public static class PhoneLogin {

        /**
         * 登录请求URL
         */
        private String LoginUrl = "/sso/phoneLogin";

        /**
         * 登录请求中【手机号码】参数名称
         */
        private String phoneParameter = "phone";

        /**
         * 登录请求中【短信验证码】参数名称
         */
        private String phoneCodeParameter = "phoneCode";

        /**
         * 登录请求中【服务协议勾选标识】参数名称
         */
        private String agreementParameter = "agreement";
    }
}
