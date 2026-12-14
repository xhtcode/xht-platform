package com.xht.auth.security.core.userdetails;

import com.xht.auth.authentication.dao.IdpAccountDao;
import com.xht.auth.authentication.entity.IdpAccountEntity;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import com.xht.framework.security.core.userdetails.BasicUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 用户信息获取器
 * <p>
 * 只负责认证域数据（账号、密码、状态、用户类型）。
 * 角色与菜单权限由资源服务器按 userId 自行解析，本服务不查询也不写入令牌。
 *
 * @author xht
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class IdpUserDetailsService extends BasicUserDetailsService {

    private final IdpAccountDao idpAccountDao;

    /**
     * 根据用户名和登录类型查询账号信息
     *
     * @param username  用户名（或手机号）
     * @param loginType 登录类型
     * @return 用户信息
     * @throws UsernameNotFoundException 账号不存在时抛出
     */
    @Override
    public BasicUserDetails loadUserByUsername(String username, LoginTypeEnum loginType) throws UsernameNotFoundException {
        IdpAccountEntity idpAccountEntity = idpAccountDao.findByUsernameAndLoginType(username, loginType);
        if (idpAccountEntity == null) {
            throw new UsernameNotFoundException(String.format("用户名%s不存在", username));
        }
        return convert(idpAccountEntity, loginType);
    }

    /**
     * 将账号信息转换为 Spring Security 所需的用户详情对象
     *
     * @param accountEntity 账号信息
     * @param loginType     登录类型
     * @return 用户详情对象（不含权限，权限由资源服务器解析）
     */
    private BasicUserDetails convert(IdpAccountEntity accountEntity, LoginTypeEnum loginType) {
        // 昵称暂以账号兜底，业务昵称由 admin 侧解析后处理
        BasicUserDetails basicUserDetails = new BasicUserDetails(accountEntity.getId(),
                accountEntity.getUserType(),
                accountEntity.getUserName(),
                accountEntity.getUserName(),
                accountEntity.getPassWord(),
                Collections.emptySet()
        );
        basicUserDetails.setUserMobile(accountEntity.getUserMobile());
        basicUserDetails.setUserEmail(accountEntity.getUserEmail());
        basicUserDetails.setUserStatus(accountEntity.getUserStatus());
        basicUserDetails.setIdCard(accountEntity.getIdCard());
        basicUserDetails.setRealName(accountEntity.getRealName());
        basicUserDetails.setDataSource(accountEntity.getDataSource());
        basicUserDetails.setUserAvatar(accountEntity.getUserAvatar());
        basicUserDetails.setRoleCodes(Collections.emptySet());
        basicUserDetails.setMenuButtonCodes(Collections.emptySet());
        basicUserDetails.setLoginType(loginType);
        return basicUserDetails;
    }

}
