package com.adopt.revenuemanagement.productmanagement.ServiceParameters.mapper;


import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.ServiceParameters.domain.ServiceParameter;
import com.adopt.revenuemanagement.productmanagement.ServiceParameters.model.ServiceParametersDTO;

import org.mapstruct.Mapper;

@Mapper
public interface ServiceParametersMapper extends IBaseMapper<ServiceParametersDTO, ServiceParameter> {
}
