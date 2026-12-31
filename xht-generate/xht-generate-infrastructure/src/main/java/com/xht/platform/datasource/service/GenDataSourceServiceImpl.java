package com.xht.platform.datasource.service;

import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.utils.AssertUtils;
import com.xht.platform.datasource.converter.GenDataSourceConverter;
import com.xht.platform.datasource.dao.GenDataSourceDao;
import com.xht.platform.datasource.domain.form.GenDataSourceForm;
import com.xht.platform.datasource.domain.query.GenDataSourceQuery;
import com.xht.platform.datasource.domain.response.GenDataSourceResponse;
import com.xht.platform.datasource.entity.GenDataSourceEntity;
import com.xht.platform.utils.JDBCConfig;
import com.xht.platform.utils.JDBCUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;


/**
 * 数据源管理Service实现
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GenDataSourceServiceImpl implements IGenDataSourceService {

    private final GenDataSourceDao genDataSourceDao;

    private final GenDataSourceConverter genDataSourceConverter;

    /**
     * 创建数据源
     *
     * @param form 数据源表单请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(GenDataSourceForm form) {
        GenDataSourceEntity entity = genDataSourceConverter.toEntity(form);
        genDataSourceDao.save(entity);
    }


    /**
     * 根据ID删除数据源
     *
     * @param id 数据源ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long id) {
        genDataSourceDao.deleteById(id);
    }

    /**
     * 根据ID更新数据源
     *
     * @param form 数据源更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(GenDataSourceForm form) {
        boolean menuExists = genDataSourceDao.existsById(form.getId());
        AssertUtils.isTrue(menuExists, BusinessErrorCode.DATA_NOT_EXIST, "数据源不存在");
        genDataSourceDao.updateFormRequest(form);
    }

    /**
     * 根据ID查询数据源
     *
     * @param id 数据源ID
     * @return 数据源信息
     */
    @Override
    public GenDataSourceResponse findById(Long id) {
        return genDataSourceConverter.toResponse(genDataSourceDao.findById(id));
    }

    /**
     * 按条件查询数据源
     *
     * @param query 数据源查询请求参数
     * @return 数据源列表
     */
    @Override
    public List<GenDataSourceResponse> findList(GenDataSourceQuery query) {
        List<GenDataSourceEntity> page = genDataSourceDao.findList(query);
        return genDataSourceConverter.toResponse(page);
    }

    /**
     * 测试连接
     *
     * @param id 数据源ID
     * @return 测试结果 true:成功 false:失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean connection(Long id) {
        GenDataSourceEntity entity = genDataSourceDao.findById(id);
        if (entity != null) {
            JDBCUtils jdbcUtils = null;
            boolean result = false;
            try {
                JDBCConfig config = JDBCConfig.Builder.of(entity.getUrl(), entity.getUsername(), entity.getPassword(), entity.getDbType().getDriverClassName()).build();
                jdbcUtils = JDBCUtils.create(config);
                entity.setTestResult("success");
                result = true;
            } catch (Exception e) {
                entity.setTestResult("fail");
            } finally {
                if (Objects.nonNull(jdbcUtils)) {
                    jdbcUtils.close();
                }
            }
            entity.setLastTestTime(LocalDateTime.now());
            genDataSourceDao.updateById(entity);
            return result;
        }
        return false;
    }


}
