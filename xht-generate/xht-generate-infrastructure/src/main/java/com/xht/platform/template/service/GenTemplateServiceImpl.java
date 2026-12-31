package com.xht.platform.template.service;

import cn.hutool.core.util.StrUtil;
import com.xht.framework.exception.BusinessException;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.constant.GenConstant;
import com.xht.platform.template.converter.GenTemplateConverter;
import com.xht.platform.template.dao.GenTemplateDao;
import com.xht.platform.template.dao.GenTemplateGroupDao;
import com.xht.platform.template.domain.form.GenTemplateForm;
import com.xht.platform.template.domain.response.GenTemplateResponse;
import com.xht.platform.template.entity.GenTemplateEntity;
import com.xht.platform.template.entity.GenTemplateGroupEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;


/**
 * 模板管理Service实现
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GenTemplateServiceImpl implements IGenTemplateService {

    private final GenTemplateDao genTemplateDao;

    private final GenTemplateConverter genTemplateConverter;

    private final GenTemplateGroupDao genTemplateGroupDao;

    /**
     * 创建模板
     *
     * @param form 模板表单请求参数
     * @return 模板ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(GenTemplateForm form) {
        formatTemplate(form);
        GenTemplateGroupEntity groupEntity = genTemplateGroupDao.findByIdOptional(form.getGroupId()).orElseThrow(() -> new BusinessException("模板组不存在"));
        GenTemplateEntity entity = genTemplateConverter.toEntity(form);
        genTemplateDao.save(entity);
        genTemplateGroupDao.updateTemplateCountById(groupEntity.getId(), groupEntity.getTemplateCount(), groupEntity.getTemplateCount() + 1);
        return entity.getId();
    }


    /**
     * 根据ID删除模板
     *
     * @param id 模板ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long id) {
        GenTemplateEntity genTemplate = genTemplateDao.findById(id);
        if (Objects.nonNull(genTemplate)) {
            GenTemplateGroupEntity groupEntity = genTemplateGroupDao
                    .findByIdOptional(genTemplate.getGroupId())
                    .orElseThrow(() -> new BusinessException("模板组不存在"));
            genTemplateDao.deleteById(id);
            genTemplateGroupDao.updateTemplateCountById(groupEntity.getId(), groupEntity.getTemplateCount(), groupEntity.getTemplateCount() - 1);
        }
    }

    /**
     * 根据ID更新模板
     *
     * @param form 模板更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(GenTemplateForm form) {
        formatTemplate(form);
        boolean exists = genTemplateGroupDao.existsById(form.getGroupId());
        AssertUtils.isTrue(exists, BusinessErrorCode.DATA_NOT_EXIST, "模板组不存在");
        boolean menuExists = genTemplateDao.existsById(form.getId());
        AssertUtils.isTrue(menuExists, BusinessErrorCode.DATA_NOT_EXIST, "模板不存在");
        genTemplateDao.updateFormRequest(form);
    }

    /**
     * 格式化模板路径与文件名：路径统一以分隔符开头和结尾，文件名去除前缀分隔符
     *
     * @param form 模板表单请求参数
     */
    private void formatTemplate(GenTemplateForm form) {
        form.setTemplateFilePath(StrUtil.addSuffixIfNot(form.getTemplateFilePath(), GenConstant.PATH_SEPARATOR));
        form.setTemplateFilePath(StrUtil.addPrefixIfNot(form.getTemplateFilePath(), GenConstant.PATH_SEPARATOR));
        form.setTemplateFileName(StrUtil.removeAllPrefix(form.getTemplateFileName(), GenConstant.PATH_SEPARATOR));
    }


    /**
     * 根据ID查询模板
     *
     * @param id 模板ID
     * @return 模板信息
     */
    @Override
    public GenTemplateResponse findById(Long id) {
        return genTemplateConverter.toResponse(genTemplateDao.findById(id));
    }

    /**
     * 根据模板组ID获取模板列表
     *
     * @param groupId 模板组ID
     * @return 模板响应列表
     */
    @Override
    public List<GenTemplateResponse> listByGroupId(Long groupId) {
        return genTemplateConverter.toResponse(genTemplateDao.findByGroupId(groupId));
    }


}
