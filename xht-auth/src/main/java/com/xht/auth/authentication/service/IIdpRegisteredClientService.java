package com.xht.auth.authentication.service;

import com.xht.auth.authentication.domain.form.IdpRegisteredClientForm;
import com.xht.auth.authentication.domain.form.IdpRegisteredClientPwdForm;
import com.xht.auth.authentication.domain.query.IdpRegisteredClientQuery;
import com.xht.auth.authentication.domain.response.IdpRegisteredClientResponse;
import com.xht.framework.common.domain.response.PageResponse;

import java.util.List;

/**
 * OAuth2客户端管理
 *
 * @author xht
 **/
public interface IIdpRegisteredClientService {

    /**
     * 创建OAuth2客户端
     *
     * @param form OAuth2客户端信息
     */
    void create(IdpRegisteredClientForm form);

    /**
     * 批量删除OAuth2客户端
     *
     * @param ids OAuth2客户端ID集合
     */
    void removeByIds(List<Long> ids);

    /**
     * 修改OAuth2客户端
     *
     * @param oauth2Id OAuth2客户端标识
     * @param form     OAuth2客户端信息
     */
    void updateById(Long oauth2Id, IdpRegisteredClientForm form);

    /**
     * 根据客户端ID修改客户端密钥
     *
     * @param pwdForm 客户端密钥信息
     */
    void updateClientSecret(IdpRegisteredClientPwdForm pwdForm);

    /**
     * 获取OAuth2客户端详情
     *
     * @param oauth2Id OAuth2客户端标识
     * @return OAuth2客户端详情
     */
    IdpRegisteredClientResponse findById(Long oauth2Id);

    /**
     * 分页查询OAuth2客户端
     *
     * @param query 查询请求参数
     * @return 分页结果
     */
    PageResponse<IdpRegisteredClientResponse> findPageList(IdpRegisteredClientQuery query);

}
