package com.adopt.revenuemanagement.productmanagement.ServiceParameterMapping.mapper;

import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.ServiceParameterMapping.domain.ServiceParamMapping;
import com.adopt.revenuemanagement.productmanagement.ServiceParameterMapping.model.ServiceParamMappingDTO;
import com.adopt.revenuemanagement.productmanagement.ServiceParameters.mapper.ServiceParametersMapper;
import com.adopt.revenuemanagement.productmanagement.ServiceParameters.service.ServiceParametersService;

import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper
public abstract class ServiceParamMappingMapper implements IBaseMapper<ServiceParamMappingDTO, ServiceParamMapping> {

    @Autowired
    ServiceParametersService serviceParametersService;

    @Autowired
    ServiceParametersMapper serviceParametersMapper;

//    @Override
//    @Mapping(source = "dtoData.serviceparamid", target = "serviceParameter")
//    public abstract ServiceParamMapping dtoToDomain(ServiceParamMappingDTO dtoData, CycleAvoidingMappingContext context);
//
//
//    @Override
//    @Mapping(source = "data.serviceParameter", target = "serviceparamid")
//    public abstract ServiceParamMappingDTO domainToDTO(ServiceParamMapping data, CycleAvoidingMappingContext context);
//
//    Integer fromServiceParameterToId(ServiceParameter entity) {
//        return entity == null ? null : entity.getId().intValue();
//    }
//
//    ServiceParameter fromIdToServiceParameter(Integer entityId) {
//        if (entityId == null) {
//            return null;
//        }
//        ServiceParameter entity;
//        try {
//            ServiceParametersDTO entityDTO = serviceParametersService.getEntityById(entityId.longValue());
//            entity = serviceParametersMapper.dtoToDomain(entityDTO, new CycleAvoidingMappingContext());
//            entity.setId(entityId.longValue());
//        } catch (Exception e) {
//            e.printStackTrace();
//            entity = null;
//        }
//        return entity;
//    }

}
