package com.xht.auth.listener;

import com.xht.auth.authentication.dao.IdpLoginLogDao;
import com.xht.auth.event.LoginLogApplicationEvent;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 *
 * 登录日志监听器
 *
 * @author xht
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginLogApplicationListener implements ApplicationListener<LoginLogApplicationEvent> {

    private final IdpLoginLogDao idpLoginLogDao;

    @Override
    public void onApplicationEvent(@Nonnull LoginLogApplicationEvent event) {
        idpLoginLogDao.save(event.getIdpLoginLogEntity());
    }

}
