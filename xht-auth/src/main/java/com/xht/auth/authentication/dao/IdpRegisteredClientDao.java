package com.xht.auth.authentication.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.auth.authentication.domain.form.IdpRegisteredClientForm;
import com.xht.auth.authentication.domain.query.IdpRegisteredClientQuery;
import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.framework.mybatis.repository.MapperRepository;

/**
 * 描述：客户端管理
 *
 * @author xht
 **/
public interface IdpRegisteredClientDao extends MapperRepository<IdpRegisteredClientEntity, Long> {

    /**
     * 根据客户端id查询客户端信息
     *
     * @param clientId 客户端标识
     * @return 客户端信息
     */
    IdpRegisteredClientEntity findClientDetailsById(String clientId);

    /**
     * 更新OAuth2客户端信息
     *
     * @param oauth2Id 客户端ID
     * @param form     客户端修改信息
     */
    void updateFormRequest(Long oauth2Id, IdpRegisteredClientForm form);

    /**
     * 根据客户端ID修改客户端密钥
     *
     * @param id           客户端ID
     * @param clientSecret 密钥
     */
    void updateClientSecret(Long id, String clientSecret);

    /**
     * 判断客户端标识是否存在
     *
     * @param clientId 客户端标识
     * @param id       排除的客户端ID
     * @return 是否存在 true：存在 false：不存在
     */
    Boolean existsByClientId(String clientId, Long id);

    /**
     * 分页查询OAuth2客户端
     *
     * @param page  分页信息
     * @param query 查询参数
     * @return 分页结果
     */
    Page<IdpRegisteredClientEntity> findPageList(Page<IdpRegisteredClientEntity> page, IdpRegisteredClientQuery query);

    /**
     * 清除客户端缓存
     *
     * @param clientId 客户端标识
     */
    void evictClientCache(String clientId);

}
