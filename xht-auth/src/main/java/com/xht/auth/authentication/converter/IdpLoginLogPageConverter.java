package com.xht.auth.authentication.converter;

import com.xht.auth.authentication.domain.response.IdpLoginLogResponse;
import com.xht.auth.authentication.entity.IdpLoginLogEntity;
import com.xht.framework.common.converter.IConverter;
import com.xht.framework.log.event.LoginLogApplicationEvent;
import com.xht.framework.mybatis.converter.PageConverter;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * 登录日志转换器
 *
 * @author xht
 **/
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IdpLoginLogPageConverter extends PageConverter<IdpLoginLogEntity, IdpLoginLogResponse>, IConverter<LoginLogApplicationEvent, IdpLoginLogEntity> {

}
