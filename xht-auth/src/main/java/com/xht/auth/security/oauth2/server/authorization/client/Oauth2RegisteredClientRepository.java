package com.xht.auth.security.oauth2.server.authorization.client;

import com.xht.auth.authentication.dao.IdpRegisteredClientDao;
import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.framework.utils.AssertUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 自定义注册客户端仓库
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class Oauth2RegisteredClientRepository implements RegisteredClientRepository {

    private final IdpRegisteredClientDao idpRegisteredClientDao;

    private static final OAuth2RegisteredClientFunction clientFunction = new OAuth2RegisteredClientFunction();

    /**
     * 保存客户端信息
     * <p>当前实现不支持保存操作，调用会抛出不支持操作异常</p>
     *
     * @param registeredClient 客户端信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(RegisteredClient registeredClient) {
        AssertUtils.notNull(registeredClient, "registeredClient cannot be null");
        log.warn("{}.save() operation is not supported ", this.getClass());
        throw new UnsupportedOperationException("save operation is not supported");
    }

    /**
     * 根据主键id查询客户端信息
     *
     * @param id 主键ID
     * @return 客户端信息，不存在返回null
     */
    @Override
    public RegisteredClient findById(String id) {
        AssertUtils.hasText(id, "id cannot be empty");
        return Optional.ofNullable(idpRegisteredClientDao.findClientDetailsById(id))
                .map(clientFunction).orElse(null);
    }

    /**
     * 根据clientId查询客户端信息
     *
     * @param clientId 客户端唯一标识
     * @return 客户端信息，不存在返回null
     */
    @Override
    public RegisteredClient findByClientId(String clientId) {
        AssertUtils.hasText(clientId, "clientId cannot be empty");
        IdpRegisteredClientEntity clientEntity = idpRegisteredClientDao.findClientDetailsById(clientId);
        return Optional.ofNullable(clientEntity)
                .map(clientFunction).orElse(null);
    }

}
