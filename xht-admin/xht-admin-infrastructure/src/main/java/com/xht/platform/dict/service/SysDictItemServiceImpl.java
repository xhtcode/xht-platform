package com.xht.platform.dict.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.cache.repository.RedisRepository;
import com.xht.framework.cache.utils.Keys;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.common.dict.domain.DictVO;
import com.xht.platform.dict.DictConstant;
import com.xht.platform.dict.converter.SysDictItemConverter;
import com.xht.platform.dict.dao.SysDictDao;
import com.xht.platform.dict.dao.SysDictItemDao;
import com.xht.platform.dict.domain.form.SysDictItemForm;
import com.xht.platform.dict.domain.query.SysDictItemQuery;
import com.xht.platform.dict.domain.response.SysDictItemResponse;
import com.xht.platform.dict.entity.SysDictEntity;
import com.xht.platform.dict.entity.SysDictItemEntity;
import com.xht.platform.dict.enums.DictShowDisabledEnum;
import com.xht.platform.dict.enums.DictStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 系统字典项Service实现
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDictItemServiceImpl implements ISysDictItemService {

    private final SysDictDao sysDictDao;

    private final SysDictItemDao sysDictItemDao;

    private final SysDictItemConverter sysDictItemConverter;

    private final RedisRepository redisRepository;

    /**
     * 根据创建请求创建系统字典项
     *
     * @param form 系统字典项表单请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysDictItemForm form) {
        Long dictId = form.getDictId();
        SysDictEntity dictEntity = sysDictDao.findById(dictId);
        AssertUtils.isTrue(Objects.nonNull(dictEntity), BusinessErrorCode.DICT_NOT_EXIST);
        AssertUtils.isTrue(Objects.equals(DictStatusEnum.ENABLE, dictEntity.getStatus()), BusinessErrorCode.DICT_STATUS_ERROR);
        Boolean checkDictCode = sysDictItemDao.checkDictValue(null, dictId, form.getItemLabel());
        AssertUtils.isTrue(!checkDictCode, BusinessErrorCode.DICT_ITEM_CODE_EXIST);
        SysDictItemEntity entity = sysDictItemConverter.toEntity(form);
        entity.setDictCode(dictEntity.getDictCode());
        sysDictItemDao.save(entity);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, entity.getDictCode()));
    }

    /**
     * 根据ID删除系统字典项
     *
     * @param dictItemId 系统字典项ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long dictItemId) {
        SysDictItemEntity sysDictItem = validateDictItemId(dictItemId);
        sysDictItemDao.deleteById(dictItemId);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, sysDictItem.getDictCode()));
    }

    /**
     * 根据ID更新系统字典项
     *
     * @param dictItemId 系统字典项ID
     * @param form       系统字典项更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long dictItemId, SysDictItemForm form) {
        // 校验数据是否存在
        Long dictId = form.getDictId();
        SysDictEntity dictEntity = sysDictDao.findById(dictId);
        AssertUtils.isTrue(Objects.nonNull(dictEntity), BusinessErrorCode.DICT_NOT_EXIST);
        AssertUtils.isTrue(Objects.equals(DictStatusEnum.ENABLE, dictEntity.getStatus()), BusinessErrorCode.DICT_STATUS_ERROR);
        // 校验字典项编码 是否存在
        Boolean checkDictCode = sysDictItemDao.checkDictValue(dictItemId, dictId, form.getItemLabel());
        AssertUtils.isTrue(checkDictCode, BusinessErrorCode.DICT_ITEM_CODE_EXIST);
        SysDictItemEntity dbDictItemEntity = validateDictItemId(dictItemId);
        AssertUtils.isTrue(Objects.equals(dbDictItemEntity.getDictId(), dictId), BusinessErrorCode.DICT_ITEM_NOT_EXIST);
        sysDictItemDao.updateFormRequest(dictItemId, form, dictEntity);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, dictEntity.getDictCode()));
    }

    /**
     * 校验系统字典项是否存在
     *
     * @param dictItemId 系统字典项ID
     * @return 系统字典项实体
     */
    public SysDictItemEntity validateDictItemId(Long dictItemId) {
        // 检查系统字典管理器中是否存在指定ID的字典项
        SysDictItemEntity dictItemEntity = sysDictItemDao.findById(dictItemId);
        AssertUtils.isTrue(Objects.nonNull(dictItemEntity), BusinessErrorCode.DICT_ITEM_NOT_EXIST);
        return dictItemEntity;
    }

    /**
     * 根据ID获取系统字典项
     *
     * @param dictItemId 系统字典项ID
     * @return 系统字典项响应信息
     */
    @Override
    public SysDictItemResponse findById(Long dictItemId) {
        return sysDictItemConverter.toResponse(sysDictItemDao.findById(dictItemId));
    }

    /**
     * 分页查询系统字典项
     *
     * @param query 系统字典项查询请求参数
     * @return 分页响应结果，包含系统字典项响应信息
     */
    @Override
    public PageResponse<SysDictItemResponse> findPageList(SysDictItemQuery query) {
        Page<SysDictItemEntity> page = sysDictItemDao.findPageList(PageTool.getPage(query), query);
        return sysDictItemConverter.toResponse(page);
    }

    /**
     * 根据字典编码获取系统字典项列表
     *
     * @param dictCode 字典编码
     * @return 系统字典项VO列表
     */
    @Override
    public List<DictVO> getByDictCode(String dictCode) {
        AssertUtils.hasText(dictCode, BusinessErrorCode.PARAM_ERROR);
        return redisRepository.getSet(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, dictCode), Keys.randomExpire(30, 60), TimeUnit.MINUTES, () -> {
            SysDictEntity sysDictEntity = sysDictDao.findByDictCode(dictCode);
            AssertUtils.notNull(sysDictEntity, BusinessErrorCode.DICT_NOT_EXIST);
            DictShowDisabledEnum showDisabled = sysDictEntity.getShowDisabled();
            DictStatusEnum dictStatusEnum = Objects.equals(DictShowDisabledEnum.SHOW, showDisabled) ? null : DictStatusEnum.ENABLE;
            List<SysDictItemEntity> dictItemEntities = sysDictItemDao.findByDictCode(dictCode, dictStatusEnum);
            return sysDictItemConverter.toVo(dictItemEntities);
        });
    }

}
