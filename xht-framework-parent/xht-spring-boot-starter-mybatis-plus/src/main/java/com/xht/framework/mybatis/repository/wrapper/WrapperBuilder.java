package com.xht.framework.mybatis.repository.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.io.Serializable;

/**
 * 描述 ：Wrapper构建
 *
 * @author xht
 **/
public interface WrapperBuilder<T> extends Serializable {

    /**
     * 创建 {@link QueryWrapper }
     *
     * @return {@link QueryWrapper }
     */
    default QueryWrapper<T> createQuery() {
        return new QueryWrapper<>();
    }

    /**
     * 创建 {@link LambdaQueryWrapper }
     *
     * @return {@link LambdaQueryWrapper }
     */
    default LambdaQueryWrapper<T> createLambdaQuery() {
        return new LambdaQueryWrapper<>();
    }

}
