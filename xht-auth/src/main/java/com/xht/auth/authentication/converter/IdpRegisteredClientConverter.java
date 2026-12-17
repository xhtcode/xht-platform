package com.xht.auth.authentication.converter;

import com.xht.auth.authentication.domain.form.IdpRegisteredClientForm;
import com.xht.auth.authentication.domain.response.IdpRegisteredClientResponse;
import com.xht.auth.authentication.entity.IdpRegisteredClientEntity;
import com.xht.framework.mybatis.converter.BasicConverter;
import com.xht.framework.oauth2.enums.Oauth2ClientAutoApproveEnum;
import org.mapstruct.*;

/**
 * OAuth2客户端管理
 *
 * @author xht
 **/
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IdpRegisteredClientConverter extends BasicConverter<IdpRegisteredClientEntity, IdpRegisteredClientForm, IdpRegisteredClientResponse> {

    /**
     * 将创建请求对象转换为实体对象
     *
     * @param form 创建请求对象，非null
     * @return 转换后的实体对象，非null
     */
    @Override
    @Mapping(source = "autoApprove", target = "autoApprove", qualifiedByName = "convertAutoApprove")
    IdpRegisteredClientEntity toEntity(IdpRegisteredClientForm form);

    /**
     * 将实体对象转换为响应对象
     *
     * @param entity 实体对象，包含从数据库获取的数据，非null
     * @return 转换后的响应对象，用于返回给客户端，非null
     */
    @Override
    @Mapping(source = "autoApprove.value", target = "autoApprove")
    IdpRegisteredClientResponse toResponse(IdpRegisteredClientEntity entity);

    /**
     * 转换自动授权枚举值
     */
    @Named("convertAutoApprove")
    default Oauth2ClientAutoApproveEnum convertAutoApprove(Integer code) {
        return Oauth2ClientAutoApproveEnum.of(code);
    }

}
