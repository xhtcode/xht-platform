package com.xht.auth.event;

import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

/**
 * 登录日志 事件
 *
 * @author system
 */
@Setter
@Getter
public class LoginLogApplicationEvent extends ApplicationEvent {

    /**
     * 构造函数
     *
     * @param source 登录账号
     */
    public LoginLogApplicationEvent(IdpLoginLogEntity idpLoginLogEntity) {
        super(idpLoginLogEntity);
        this.idpLoginLogEntity = idpLoginLogEntity;
    }

    private IdpLoginLogEntity idpLoginLogEntity;

}