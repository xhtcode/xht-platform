package com.xht.framework.common.domain.query;

import com.xht.framework.common.domain.XhtRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 查询请求接口
 *
 * @author xht
 **/
@Setter
@Getter
@Schema(description = "查询参数")
public abstract class BasicQuery implements XhtQuery, XhtRequest, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 正序排序的字段名
     */
    @Schema(name = "ascName", description = "正序排序的字段名")
    private String ascName;

    /**
     * 倒序排序字段名
     */
    @Schema(name = "descName", description = "倒序排序字段名")
    private String descName;

}
