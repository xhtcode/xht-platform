package com.xht.auth.authentication.service.impl;

import com.xht.auth.authentication.converter.IdpRegisteredClientConverter;
import com.xht.auth.authentication.dao.IdpRegisteredClientDao;
import com.xht.auth.authentication.domain.form.IdpRegisteredClientForm;
import com.xht.auth.authentication.domain.form.IdpRegisteredClientPwdForm;
import com.xht.auth.authentication.domain.query.IdpRegisteredClientQuery;
import com.xht.auth.authentication.domain.response.IdpRegisteredClientResponse;
import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.auth.authentication.service.IIdpRegisteredClientService;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.BusinessException;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.framework.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * OAuth2客户端管理
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class IdpRegisteredClientServiceImpl implements IIdpRegisteredClientService {

    private final IdpRegisteredClientDao idpRegisteredClientDao;

    private final IdpRegisteredClientConverter idpRegisteredClientConverter;

    private final PasswordEncoder passwordEncoder;

    /**
     * 创建OAuth2客户端
     *
     * @param form OAuth2客户端信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(IdpRegisteredClientForm form) {
        validation(form);
        Boolean exists = idpRegisteredClientDao.existsByClientId(form.getClientId(), null);
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "客户端标识已存在.");
        IdpRegisteredClientEntity entity = idpRegisteredClientConverter.toEntity(form);
        entity.setClientIdIssuedAt(LocalDateTime.now());
        entity.setClientSecret(passwordEncoder.encode(form.getClientSecret()));
        idpRegisteredClientDao.save(entity);
    }

    /**
     * 批量删除OAuth2客户端
     *
     * @param ids OAuth2客户端ID集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            IdpRegisteredClientEntity entity = idpRegisteredClientDao.findById(id);
            idpRegisteredClientDao.deleteById(id);
            if (Objects.nonNull(entity)) {
                idpRegisteredClientDao.evictClientCache(entity.getClientId());
            }
        }
    }

    /**
     * 修改OAuth2客户端
     *
     * @param oauth2Id OAuth2客户端标识
     * @param form     OAuth2客户端信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long oauth2Id, IdpRegisteredClientForm form) {
        validation(form);
        IdpRegisteredClientEntity oldEntity = idpRegisteredClientDao.findById(oauth2Id);
        AssertUtils.notNull(oldEntity, BusinessErrorCode.DATA_NOT_EXIST, "客户端不存在");
        Boolean exists = idpRegisteredClientDao.existsByClientId(form.getClientId(), oauth2Id);
        AssertUtils.isTrue(!exists, BusinessErrorCode.DATA_EXIST, "客户端标识已存在.");
        idpRegisteredClientDao.updateFormRequest(oauth2Id, form);
        idpRegisteredClientDao.evictClientCache(oldEntity.getClientId());
        if (!Objects.equals(oldEntity.getClientId(), form.getClientId())) {
            idpRegisteredClientDao.evictClientCache(form.getClientId());
        }
    }

    /**
     * 根据客户端ID修改客户端密钥
     *
     * @param pwdForm 客户端密钥信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateClientSecret(IdpRegisteredClientPwdForm pwdForm) {
        AssertUtils.notNull(pwdForm.getId(), "客户端ID不能为空");
        AssertUtils.hasText(pwdForm.getClientSecret(), "客户端密钥不能为空");
        IdpRegisteredClientEntity entity = idpRegisteredClientDao.findById(pwdForm.getId());
        if (Objects.isNull(entity)) {
            throw new BusinessException(BusinessErrorCode.DATA_NOT_EXIST, "客户端不存在");
        }
        AssertUtils.isTrue(!passwordEncoder.matches(pwdForm.getClientSecret(), entity.getClientSecret()), "客户端密钥不能与原密钥相同");
        String encode = passwordEncoder.encode(pwdForm.getClientSecret());
        idpRegisteredClientDao.updateClientSecret(entity.getId(), encode);
        idpRegisteredClientDao.evictClientCache(entity.getClientId());
    }

    /**
     * 验证表单
     *
     * @param form 表单
     */
    private void validation(IdpRegisteredClientForm form) {
        Set<String> authorizationGrantTypes = form.getAuthorizationGrantTypes();
        if (!CollectionUtils.isEmpty(authorizationGrantTypes)
                && authorizationGrantTypes.contains(AuthorizationGrantType.AUTHORIZATION_CODE.getValue())) {
            AssertUtils.notEmpty(form.getRedirectUris(), "回调地址不能为空");
            AssertUtils.notNull(form.getAutoApprove(), "自动放行状态不能为空");
        }
    }

    /**
     * 获取OAuth2客户端详情
     *
     * @param oauth2Id OAuth2客户端标识
     * @return OAuth2客户端详情
     */
    @Override
    public IdpRegisteredClientResponse findById(Long oauth2Id) {
        IdpRegisteredClientEntity entity = idpRegisteredClientDao.findById(oauth2Id);
        return idpRegisteredClientConverter.toResponse(entity);
    }

    /**
     * 分页查询OAuth2客户端
     *
     * @param query 查询参数
     * @return 分页结果
     */
    @Override
    public PageResponse<IdpRegisteredClientResponse> findPageList(IdpRegisteredClientQuery query) {
        return idpRegisteredClientConverter.toResponse(idpRegisteredClientDao.findPageList(PageTool.getPage(query), query));
    }

}
