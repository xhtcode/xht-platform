package com.xht.auth.authentication.domain.query;

import com.xht.framework.common.domain.query.PageBasicQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * OAuth2客户端管理分页查询参数
 *
 * @author xht
 **/
@Data
@Schema(description = "OAuth2客户端分页查询参数")
public class IdpRegisteredClientQuery extends PageBasicQuery {

    /**
     * 客户端标识
     */
    @Schema(description = "客户端标识")
    private String clientId;

    /**
     * 客户端名称
     */
    @Schema(description = "客户端名称")
    private String clientName;

}
