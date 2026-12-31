package com.xht.platform.type.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.type.TypeMappingCache;
import com.xht.platform.type.converter.GenTypeMappingConverter;
import com.xht.platform.type.dao.GenTypeMappingDao;
import com.xht.platform.type.domain.form.GenTypeMappingForm;
import com.xht.platform.type.domain.query.GenTypeMappingQuery;
import com.xht.platform.type.domain.response.GenTypeMappingResponse;
import com.xht.platform.type.entity.GenTypeMappingEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 字段映射管理Service实现
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GenTypeMappingServiceImpl implements IGenTypeMappingService {

    private final GenTypeMappingDao genTypeMappingDao;

    private final TypeMappingCache typeMappingCache;

    private final GenTypeMappingConverter genTypeMappingConverter;

    /**
     * 创建字段映射
     *
     * @param form 字段映射表单请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(GenTypeMappingForm form) {
        GenTypeMappingEntity entity = genTypeMappingConverter.toEntity(form);
        genTypeMappingDao.save(entity);
    }


    /**
     * 根据ID删除字段映射
     *
     * @param id 字段映射ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long id) {
        genTypeMappingDao.deleteById(id);
    }

    /**
     * 根据ID更新字段映射
     *
     * @param form 字段映射更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(GenTypeMappingForm form) {
        boolean menuExists = genTypeMappingDao.existsById(form.getId());
        AssertUtils.isTrue(menuExists, BusinessErrorCode.DATA_NOT_EXIST, "字段映射不存在");
        genTypeMappingDao.updateFormRequest(form);
    }

    /**
     * 根据ID查询字段映射
     *
     * @param id 字段映射ID
     * @return 字段映射信息
     */
    @Override
    public GenTypeMappingResponse findById(Long id) {
        return genTypeMappingConverter.toResponse(genTypeMappingDao.findById(id));
    }

    /**
     * 分页查询字段映射
     *
     * @param query 字段映射查询请求参数
     * @return 字段映射分页信息
     */
    @Override
    public PageResponse<GenTypeMappingResponse> findPageList(GenTypeMappingQuery query) {
        Page<GenTypeMappingEntity> page = genTypeMappingDao.findPageList(PageTool.getPage(query), query);
        return genTypeMappingConverter.toResponse(page);
    }

    /**
     * 根据数据库类型查询所有字段映射关系
     *
     * @param query 字段映射查询请求参数
     * @return 字段映射信息
     */
    @Override
    public List<GenTypeMappingResponse> findAll(GenTypeMappingQuery query) {
        List<GenTypeMappingEntity> typeMappingList = typeMappingCache.getTypeMappingList(query.getDbType());
        return genTypeMappingConverter.toResponse(typeMappingList);
    }


}
