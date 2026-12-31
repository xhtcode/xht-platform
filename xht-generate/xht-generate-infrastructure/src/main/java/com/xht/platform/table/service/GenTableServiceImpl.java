package com.xht.platform.table.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xht.framework.common.domain.response.PageResponse;
import com.xht.framework.exception.BusinessException;
import com.xht.framework.exception.core.BusinessErrorCode;
import com.xht.framework.mybatis.utils.PageTool;
import com.xht.framework.utils.AssertUtils;
import com.xht.framework.utils.CollectionUtils;
import com.xht.framework.utils.spring.SpringContextUtils;
import com.xht.platform.datasource.dao.GenDataSourceDao;
import com.xht.platform.datasource.entity.GenDataSourceEntity;
import com.xht.platform.datasource.enums.DataBaseTypeEnum;
import com.xht.platform.generate.bo.ColumnBO;
import com.xht.platform.generate.bo.TableBO;
import com.xht.platform.strategy.IDataBaseQuery;
import com.xht.platform.table.converter.GenTableColumnConverter;
import com.xht.platform.table.converter.GenTableColumnQueryConverter;
import com.xht.platform.table.converter.GenTableConverter;
import com.xht.platform.table.dao.GenTableColumnDao;
import com.xht.platform.table.dao.GenTableColumnQueryDao;
import com.xht.platform.table.dao.GenTableDao;
import com.xht.platform.table.domain.form.*;
import com.xht.platform.table.domain.query.DataBaseQuery;
import com.xht.platform.table.domain.query.GenTableInfoQuery;
import com.xht.platform.table.domain.response.GenTableColumnQueryResponse;
import com.xht.platform.table.domain.response.GenTableColumnResponse;
import com.xht.platform.table.domain.response.GenTableResponse;
import com.xht.platform.table.domain.vo.TableColumnVO;
import com.xht.platform.table.entity.GenTableColumnEntity;
import com.xht.platform.table.entity.GenTableColumnQueryEntity;
import com.xht.platform.table.entity.GenTableEntity;
import com.xht.platform.utils.GenInfoHelper;
import com.xht.platform.utils.JDBCConfig;
import com.xht.platform.utils.JDBCUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


/**
 * 表信息管理Service实现
 *
 * @author xht
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GenTableServiceImpl implements IGenTableService, InitializingBean {

    private final GenTableDao genTableDao;

    private final GenDataSourceDao genDataSourceDao;

    private final GenTableColumnDao genTableColumnDao;

    private final GenTableColumnQueryDao genTableColumnQueryDao;

    private final GenTableConverter genTableConverter;

    private final GenTableColumnConverter genTableColumnConverter;

    private final GenTableColumnQueryConverter genTableColumnQueryConverter;

    private final Map<DataBaseTypeEnum, IDataBaseQuery> queryMap = new ConcurrentHashMap<>();

    /**
     * 导入表
     *
     * @param form 表信息表单请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importTable(ImportTableForm form) {
        List<String> tableNames = form.getTableNames();
        Long dataSourceId = form.getDataSourceId();
        GenDataSourceEntity dataSourceEntity = genDataSourceDao.findById(dataSourceId);
        AssertUtils.notNull(dataSourceEntity, "数据源不存在");
        JDBCUtils jdbcUtils = null;
        try {
            JDBCConfig jdbcConfig = JDBCConfig.Builder.of(dataSourceEntity.getUrl(), dataSourceEntity.getUsername(), dataSourceEntity.getPassword(), dataSourceEntity.getDbType().getDriverClassName()).build();
            jdbcUtils = JDBCUtils.create(jdbcConfig);
            DataBaseTypeEnum dbType = dataSourceEntity.getDbType();
            IDataBaseQuery dataBaseQuery = queryMap.get(dbType);
            AssertUtils.notNull(dataBaseQuery, String.format("暂不支持该数据类型：%s", dbType));
            JdbcTemplate jdbcTemplate = jdbcUtils.getJdbcTemplate();
            List<GenTableEntity> saveTableEntity = new ArrayList<>();
            List<GenTableColumnEntity> saveColumnEntity = new ArrayList<>();
            List<GenTableColumnQueryEntity> queryColumnEntity = new ArrayList<>();
            for (String tableName : tableNames) {
                TableBO tableBo = dataBaseQuery.selectTableByTableName(jdbcTemplate, tableName);
                if (Objects.nonNull(tableBo)) {
                    tableBo.setTableId(IdUtil.getSnowflakeNextId());
                    GenTableEntity tableEntity = GenInfoHelper.parseTableInfo(dataSourceEntity, tableBo);
                    tableEntity.setGroupId(form.getGroupId());
                    saveTableEntity.add(tableEntity);
                    List<ColumnBO> columnBOList = dataBaseQuery.selectTableColumnsByTableName(jdbcTemplate, tableName);
                    List<GenTableColumnEntity> genTableColumnEntities = GenInfoHelper.parseColumnInfos(dataSourceEntity, tableBo, columnBOList);
                    saveColumnEntity.addAll(genTableColumnEntities);
                    List<GenTableColumnQueryEntity> queryEntities = GenInfoHelper.genTableColumnQueryEntities(genTableColumnEntities);
                    if (!CollectionUtils.isEmpty(queryEntities)) {
                        queryColumnEntity.addAll(queryEntities);
                    }
                }
            }
            if (!CollectionUtils.isEmpty(saveTableEntity)) {
                genTableDao.saveBatch(saveTableEntity);
            }
            if (!CollectionUtils.isEmpty(saveColumnEntity)) {
                genTableColumnDao.saveBatch(saveColumnEntity);
            }
            if (!CollectionUtils.isEmpty(queryColumnEntity)) {
                genTableColumnQueryDao.saveBatch(queryColumnEntity);
            }
        } catch (Exception e) {
            log.error("导入失败 {}", e.getMessage(), e);
            throw new BusinessException("导入失败", e);
        } finally {
            if (Objects.nonNull(jdbcUtils)) {
                jdbcUtils.close();
            }
        }
    }

    /**
     * 同步表信息
     *
     * @param tableId 表id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncTable(Long tableId) {
        GenTableEntity dbTableInfoEntity = genTableDao.findById(tableId);
        AssertUtils.notNull(dbTableInfoEntity, "数据不存在");
        String tableName = dbTableInfoEntity.getTableName();
        GenDataSourceEntity dataSourceEntity = genDataSourceDao.findById(dbTableInfoEntity.getDataSourceId());
        AssertUtils.notNull(dataSourceEntity, "数据源不存在");
        JDBCUtils jdbcUtils = null;
        try {
            JDBCConfig jdbcConfig = JDBCConfig.Builder.of(dataSourceEntity).build();
            jdbcUtils = JDBCUtils.create(jdbcConfig);
            DataBaseTypeEnum dbType = dataSourceEntity.getDbType();
            IDataBaseQuery dataBaseQuery = queryMap.get(dbType);
            AssertUtils.notNull(dataBaseQuery, String.format("暂不支持该数据类型：%s", dbType));
            JdbcTemplate jdbcTemplate = jdbcUtils.getJdbcTemplate();
            TableBO tableBo = dataBaseQuery.selectTableByTableName(jdbcTemplate, tableName);
            AssertUtils.notNull(tableBo, String.format("表`%s`不存在", tableName));
            GenTableEntity tableEntity = GenInfoHelper.parseTableInfo(dataSourceEntity, tableBo);
            tableEntity.setId(tableId);
            tableBo.setTableId(tableId);
            List<ColumnBO> columnBOList = dataBaseQuery.selectTableColumnsByTableName(jdbcTemplate, tableName);
            List<GenTableColumnEntity> saveColumnEntity = GenInfoHelper.parseColumnInfos(dataSourceEntity, tableBo, columnBOList);
            List<GenTableColumnQueryEntity> queryEntities = GenInfoHelper.genTableColumnQueryEntities(saveColumnEntity);
            genTableColumnDao.deleteByTableId(tableId);
            genTableColumnQueryDao.deleteByTableId(tableId);
            genTableDao.updateById(tableEntity);
            genTableColumnDao.saveBatch(saveColumnEntity);
            if (!CollectionUtils.isEmpty(queryEntities)) {
                genTableColumnQueryDao.saveBatch(queryEntities);
            }
        } catch (Exception e) {
            log.error("表同步失败 {}", e.getMessage(), e);
            throw new BusinessException("表同步失败", e);
        } finally {
            if (Objects.nonNull(jdbcUtils)) {
                jdbcUtils.close();
            }
        }
    }

    /**
     * 根据ID删除表信息
     *
     * @param tableId 表信息ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeById(Long tableId) {
        genTableDao.deleteById(tableId);
        genTableColumnDao.deleteByTableId(tableId);
        genTableColumnQueryDao.deleteByTableId(tableId);
    }

    /**
     * 更新表信息、字段信息及查询字段配置
     *
     * @param form 表信息更新请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(TableColumnForm form) {
        GenTableInfoForm tableInfo = form.getTableInfo();
        List<GenColumnInfoForm> columns = form.getColumnInfos();
        List<GenTableColumnQueryForm> queryColumns = form.getQueryColumns();
        AssertUtils.notEmpty(columns, "字段信息不能为空");
        boolean menuExists = genTableDao.existsById(tableInfo.getId());
        AssertUtils.isTrue(menuExists, BusinessErrorCode.DATA_NOT_EXIST, "表信息不存在");
        for (GenColumnInfoForm column : columns) {
            genTableColumnDao.updateFormRequest(column);
        }
        genTableColumnQueryDao.deleteByTableId(tableInfo.getId());
        if (!CollectionUtils.isEmpty(queryColumns)) {
            List<GenTableColumnQueryForm> saveQueryColumns = new ArrayList<>();
            Map<String, List<GenTableColumnQueryForm>> collect = queryColumns.stream().collect(Collectors.groupingBy(item -> item.getColumnId() + item.getQueryType()));
            collect.forEach((k, v) -> saveQueryColumns.add(v.get(0)));
            genTableColumnQueryDao.saveBatch(genTableColumnQueryConverter.toEntity(saveQueryColumns));
        }
        genTableDao.updateFormRequest(form.getTableInfo());
    }

    /**
     * 根据ID查询表信息
     *
     * @param tableId 表信息ID
     * @return 表信息字段信息
     */
    @Override
    public TableColumnVO findById(Long tableId) {
        TableColumnVO result = new TableColumnVO();
        GenTableResponse tableResponse = genTableConverter.toResponse(genTableDao.findById(tableId));
        result.setTableInfo(Objects.requireNonNullElseGet(tableResponse, GenTableResponse::new));
        List<GenTableColumnResponse> columnResponses = genTableColumnConverter.toResponse(genTableColumnDao.findByTableId(tableId));
        result.setColumnInfos(Objects.requireNonNullElseGet(columnResponses, Collections::emptyList));
        List<GenTableColumnQueryResponse> queryResponseList = genTableColumnQueryConverter.toResponse(genTableColumnQueryDao.findByTableId(tableId));
        result.setQueryColumns(Objects.requireNonNullElseGet(queryResponseList, Collections::emptyList));
        return result;
    }


    /**
     * 分页查询已存在的表信息
     *
     * @param query 查询条件封装对象，包含分页参数和查询条件
     * @return 分页结果封装对象，包含表信息列表和分页信息
     */
    @Override
    public PageResponse<GenTableResponse> findExistsPageList(GenTableInfoQuery query) {
        Page<GenTableEntity> page = genTableDao.findPageList(PageTool.getPage(query), query);
        return genTableConverter.toResponse(page);
    }

    /**
     * 查询尚未导入的表列表
     *
     * @param query 查询条件，包含数据源ID和表名关键字
     * @return 表信息列表
     */
    @Override
    public List<GenTableResponse> selectNoExistsList(DataBaseQuery query) {
        String tableName = query.getTableName();
        Long dataSourceId = query.getDataSourceId();
        GenDataSourceEntity dataSourceEntity = genDataSourceDao.findById(dataSourceId);
        AssertUtils.notNull(dataSourceEntity, "数据源不存在");
        JDBCUtils jdbcUtils = null;
        try {
            JDBCConfig jdbcConfig = JDBCConfig.Builder.of(dataSourceEntity).build();
            jdbcUtils = JDBCUtils.create(jdbcConfig);
            DataBaseTypeEnum dbType = dataSourceEntity.getDbType();
            IDataBaseQuery dataBaseQuery = queryMap.get(dbType);
            AssertUtils.notNull(dataBaseQuery, String.format("暂不支持该数据类型：%s", dbType));
            List<TableBO> tableBOList = dataBaseQuery.selectListTableByLike(jdbcUtils.getJdbcTemplate(), tableName);
            if (CollectionUtils.isEmpty(tableBOList)) {
                return Collections.emptyList();
            }
            List<String> tableNames = genTableDao.findTableNameByDbId(dataSourceId);
            if (CollectionUtils.isEmpty(tableNames)) {
                return genTableConverter.toListResponse(tableBOList);
            }
            return genTableConverter.toListResponse(tableBOList.stream().filter(item -> !tableNames.contains(item.getTableName())).toList());
        } catch (Exception e) {
            log.error("数据库连接失败 {}", e.getMessage(), e);
            throw new BusinessException("数据库连接失败");
        } finally {
            if (Objects.nonNull(jdbcUtils)) {
                jdbcUtils.close();
            }
        }
    }


    /**
     * 初始化数据库查询策略映射
     */
    @Override
    public void afterPropertiesSet() {
        Map<String, IDataBaseQuery> beansOfType = SpringContextUtils.getBeansOfType(IDataBaseQuery.class);
        for (IDataBaseQuery value : beansOfType.values()) {
            queryMap.put(value.support(), value);
        }
    }
}
