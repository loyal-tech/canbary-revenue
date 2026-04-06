package com.adopt.revenuemanagement.CommonList.mapper;


import com.adopt.revenuemanagement.CommonList.domain.CommonList;
import com.adopt.revenuemanagement.CommonList.model.CommonListDTO;
import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class CommonListMapper implements IBaseMapper<CommonListDTO, CommonList> {
    @Mapping(target = "displayId", source = "id")
    @Mapping(target = "displayName", source = "text")
    public abstract CommonListDTO domainToDTO(CommonList data, @Context CycleAvoidingMappingContext context);

    public abstract CommonList dtoToDomain(CommonListDTO dtoData, @Context CycleAvoidingMappingContext context);

}
