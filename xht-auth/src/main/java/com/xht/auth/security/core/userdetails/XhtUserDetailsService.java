package com.xht.auth.security.core.userdetails;

import com.xht.auth.authentication.dao.IAuthenticationDao;
import com.xht.auth.authentication.domain.dto.UserLoginDTO;
import com.xht.framework.common.enums.LoginTypeEnum;
import com.xht.framework.security.constant.SecurityConstant;
import com.xht.framework.security.core.userdetails.BasicUserDetails;
import com.xht.framework.security.core.userdetails.BasicUserDetailsService;
import com.xht.framework.utils.CollectionUtils;
import com.xht.framework.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户信息获取器
 * <p>
 * 通过 SQL 直接查询 sys_user 及其角色、菜单、部门数据，组装认证所需的用户详情。
 *
 * @author xht
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class XhtUserDetailsService extends BasicUserDetailsService {

    private final IAuthenticationDao authenticationDao;

    /**
     * 根据用户名和登录类型查询用户信息
     *
     * @param username  用户名（或手机号）
     * @param loginType 登录类型
     * @return 用户信息
     * @throws UsernameNotFoundException 用户不存在时抛出
     */
    @Override
    public BasicUserDetails loadUserByUsername(String username, LoginTypeEnum loginType) throws UsernameNotFoundException {
        UserLoginDTO loginVo = authenticationDao.findByUsernameAndLoginType(username, loginType);
        if (loginVo == null) {
            throw new UsernameNotFoundException(String.format("用户名%s不存在", username));
        }
        Set<String> roleCodes = authenticationDao.findRoleCodesByUserId(loginVo.getId());
        Set<String> menuCodes = authenticationDao.findMenuCodesByUserId(loginVo.getId());
        loginVo.setRoleCodes(roleCodes);
        loginVo.setMenuButtonCodes(menuCodes);
        return convert(loginVo, loginType);
    }

    /**
     * 将查询到的用户信息转换为 Spring Security 所需的用户详情对象
     *
     * @param loginVo   用户登录信息
     * @param loginType 登录类型
     * @return 用户详情对象
     */
    private BasicUserDetails convert(UserLoginDTO loginVo, LoginTypeEnum loginType) {
        // @formatter:off
        Set<String> authoritiesSet = buildAuthoritiesSet(loginVo);
        Set<GrantedAuthority> authorities = createAuthorityList(authoritiesSet);
        BasicUserDetails basicUserDetails = new BasicUserDetails(loginVo.getId(),
                loginVo.getUserType(),
                loginVo.getUserName(),
                loginVo.getNickName(),
                loginVo.getPassWord(),
                authorities
        );
        basicUserDetails.setUserMobile(loginVo.getUserPhone());
        basicUserDetails.setUserStatus(loginVo.getUserStatus());
        basicUserDetails.setUserAvatar(loginVo.getUserAvatar());
        basicUserDetails.setRealName(loginVo.getRealName());
        basicUserDetails.setIdCard(loginVo.getIdCard());
        basicUserDetails.setDeptId(loginVo.getDeptId());
        basicUserDetails.setDeptName(loginVo.getDeptName());
        basicUserDetails.setDataSource(loginVo.getDataSource());
        basicUserDetails.setRoleCodes(loginVo.getRoleCodes());
        basicUserDetails.setMenuButtonCodes(loginVo.getMenuButtonCodes());
        basicUserDetails.setLoginType(loginType);
        return basicUserDetails;
        // @formatter:on
    }

    /**
     * 将权限字符串集合转换为 GrantedAuthority 对象列表
     *
     * @param authorities 权限字符串集合，可为 null 或空集合
     * @return 转换后的 GrantedAuthority 列表，若输入为 null 则返回空集合
     */
    private Set<GrantedAuthority> createAuthorityList(Set<String> authorities) {
        // @formatter:off
        if (authorities == null) {
            return Collections.emptySet();
        }
        return authorities.stream()
                .filter(StringUtils::hasText)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
        // @formatter:on
    }

    /**
     * 构建用户权限集合（包含角色和功能权限）
     *
     * @param loginVo 用户信息
     * @return 包含角色前缀的权限集合
     */
    private Set<String> buildAuthoritiesSet(UserLoginDTO loginVo) {
        Set<String> authoritiesSet = new HashSet<>();
        // 添加角色权限（带角色前缀）
        Set<String> roleCodes = loginVo.getRoleCodes();
        if (!CollectionUtils.isEmpty(roleCodes)) {
            roleCodes.forEach(role -> authoritiesSet.add(SecurityConstant.ROLE_PREFIX + role));
        }
        // 添加功能权限
        Set<String> menuButtonCodes = loginVo.getMenuButtonCodes();
        if (!CollectionUtils.isEmpty(menuButtonCodes)) {
            authoritiesSet.addAll(menuButtonCodes);
        }
        return authoritiesSet;
    }

}
