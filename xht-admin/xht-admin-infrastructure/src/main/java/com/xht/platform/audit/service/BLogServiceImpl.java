package com.xht.platform.audit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.platform.common.audit.dto.BLogDTO;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.platform.audit.converter.BLogConverter;
import com.xht.platform.audit.dao.BLogDao;
import com.xht.platform.audit.domain.query.BLogQuery;
import com.xht.platform.audit.domain.response.BLogResponse;
import com.xht.platform.audit.entity.BLogEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统日志
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class BLogServiceImpl implements IBLogService {

    private final BLogConverter bLogConverter;

    private final BLogDao bLogDao;

    /**
     * 创建系统日志
     *
     * @param bLogDTO 系统日志表单请求参数
     */
    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BLogDTO bLogDTO) {
        BLogEntity entity = bLogConverter.toEntity(bLogDTO);
        bLogDao.save(entity);
    }

    /**
     * 获取系统日志详情
     *
     * @param id 系统日志ID
     * @return 系统日志详情
     */
    @Override
    public BLogResponse findById(Long id) {
        BLogEntity bLogEntity = bLogDao.findById(id);
        return bLogConverter.toResponse(bLogEntity);
    }

    /**
     * 分页查询系统日志
     *
     * @param query 系统日志查询请求参数
     * @return 系统日志分页信息
     */
    @Override
    public PageResponse<BLogResponse> findPageList(BLogQuery query) {
        Page<BLogEntity> page = bLogDao.findPageList(PageTool.getPage(query), query);
        return bLogConverter.toResponse(page);
    }
}
