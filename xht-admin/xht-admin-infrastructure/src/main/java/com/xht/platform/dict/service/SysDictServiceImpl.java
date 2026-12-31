package com.xht.platform.dict.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.cache.repository.RedisRepository;
import com.xht.framework.cache.utils.Keys;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.dict.DictConstant;
import com.xht.platform.dict.converter.SysDictConverter;
import com.xht.platform.dict.dao.SysDictDao;
import com.xht.platform.dict.dao.SysDictItemDao;
import com.xht.platform.dict.domain.form.SysDictForm;
import com.xht.platform.dict.domain.query.SysDictQuery;
import com.xht.platform.dict.domain.response.SysDictResponse;
import com.xht.platform.dict.entity.SysDictEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * 字典管理Service实现
 *
 * @author xht
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements ISysDictService {

    private final SysDictDao sysDictDao;

    private final SysDictItemDao sysDictItemDao;

    private final SysDictConverter sysDictConverter;

    private final RedisRepository redisRepository;

    /**
     * 创建字典类型
     *
     * @param form 创建请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysDictForm form) {
        Boolean checkDictCode = sysDictDao.checkDictCode(null, form.getDictCode());
        AssertUtils.isTrue(!checkDictCode, BusinessErrorCode.DICT_CODE_EXIST);
        SysDictEntity entity = sysDictConverter.toEntity(form);
        sysDictDao.save(entity);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, entity.getDictCode()));
    }

    /**
     * 删除字典类型
     *
     * @param dictId ID列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long dictId) {
        AssertUtils.notNull(dictId, BusinessErrorCode.PARAM_ERROR);
        SysDictEntity sysDictEntity = validateDictId(dictId);
        long dictItemCount = sysDictItemDao.countByDictId(dictId);
        AssertUtils.isTrue(dictItemCount < 0, BusinessErrorCode.DICT_EXIST_DICT_ITEM);
        sysDictDao.deleteById(dictId);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, sysDictEntity.getDictCode()));
    }

    /**
     * 根据字典编码清除缓存
     *
     * @param dictCode 字典编码
     */
    @Override
    public void clearCacheByDictCode(String dictCode) {
        AssertUtils.hasText(dictCode, BusinessErrorCode.PARAM_ERROR);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, dictCode));
    }

    /**
     * 修改字典类型
     *
     * @param dictId 字典ID
     * @param form   更新请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long dictId, SysDictForm form) {
        AssertUtils.notNull(dictId, BusinessErrorCode.PARAM_ERROR);
        SysDictEntity exists = validateDictId(dictId);
        // 检查字典项编码是否存在
        Boolean checkDictCode = sysDictDao.checkDictCode(dictId, form.getDictCode());
        AssertUtils.isTrue(!checkDictCode, BusinessErrorCode.DICT_CODE_EXIST);
        // 检查是否需要更新字典项状态和code
        boolean updateItemStatus = Objects.equals(exists.getStatus(), form.getStatus()) && Objects.equals(exists.getDictCode(), form.getDictCode());
        sysDictDao.updateRequest(dictId, form, !updateItemStatus);
        redisRepository.delete(Keys.createKey(DictConstant.DICT_CACHE_PREFIX, exists.getDictCode()));
    }

    /**
     * 验证字典项是否存在 并判断是否是系统内置字典
     *
     * @param dictId 字典ID
     * @return 字典项
     */
    public SysDictEntity validateDictId(Long dictId) {
        // 检查系统字典管理器中是否存在指定ID的字典项
        SysDictEntity dictEntity = sysDictDao.findById(dictId);
        AssertUtils.notNull(dictEntity, BusinessErrorCode.DICT_NOT_EXIST);
        return dictEntity;
    }

    /**
     * 获取字典类型详情
     *
     * @param dictId 字典ID
     * @return 字典详情
     */
    @Override
    public SysDictResponse findById(Long dictId) {
        return sysDictConverter.toResponse(sysDictDao.findById(dictId));
    }

    /**
     * 分页查询字典类型
     *
     * @param query 系统字典查询参数
     * @return 分页结果
     */
    @Override
    public PageResponse<SysDictResponse> findPageList(SysDictQuery query) {
        Page<SysDictEntity> page = sysDictDao.findPageList(PageTool.getPage(query), query);
        return sysDictConverter.toResponse(page);
    }

}
