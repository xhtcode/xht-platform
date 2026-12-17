package com.xht.auth.authentication.domain.form;

import com.xht.framework.common.domain.form.BasicForm;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * OAuth2客户端密钥表单请求参数
 *
 * @author xht
 **/
@Data
@Schema(description = "OAuth2客户端密钥表单请求参数")
public class IdpRegisteredClientPwdForm extends BasicForm {

    /**
     * 客户端ID
     */
    @NotNull(message = "客户端ID不能为空")
    @Schema(description = "客户端ID")
    private Long id;

    /**
     * 客户端密钥
     */
    @NotBlank(message = "客户端密钥参数不合法")
    @Schema(description = "客户端密钥")
    private String clientSecret;

}
