package com.xht.framework.mybatis.injector;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlSource;

/**
 * 描述：
 *
 * @author xht
 **/
public class ExistsById extends AbstractMethod {

    private static final String SQL_SCRIPT = "SELECT COUNT(1) FROM %s WHERE %s=#{%s} %s";

    protected ExistsById() {
        super("existsById");
    }

    /**
     * 注入自定义 MappedStatement
     *
     * @param mapperClass mapper 接口
     * @param modelClass  mapper 泛型
     * @param tableInfo   数据库表反射信息
     * @return MappedStatement
     */
    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        SqlSource sqlSource = super.createSqlSource(configuration, String.format(SQL_SCRIPT,
                tableInfo.getTableName(),
                tableInfo.getKeyColumn(),
                tableInfo.getKeyProperty(),
                tableInfo.getLogicDeleteSql(true, true)), Object.class);
        return this.addSelectMappedStatementForOther(mapperClass, methodName, sqlSource, Boolean.class);
    }
}
