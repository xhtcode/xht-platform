package com.xht.auth.authentication.converter;

import com.xht.auth.authentication.domain.response.IdpAuthorizationConsentResponse;
import com.xht.auth.authentication.entity.IdpAuthorizationConsentEntity;
import com.xht.framework.mybatis.converter.PageConverter;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * 默认授权确认信息转换器
 *
 * @author xht
 **/
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IdpAuthorizationConsentConverter extends PageConverter<IdpAuthorizationConsentEntity, IdpAuthorizationConsentResponse> {

}
