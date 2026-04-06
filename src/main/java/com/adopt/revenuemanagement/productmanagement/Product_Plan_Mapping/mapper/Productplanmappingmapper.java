package com.adopt.revenuemanagement.productmanagement.Product_Plan_Mapping.mapper;

import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.Product_Plan_Mapping.domain.Productplanmapping;
import com.adopt.revenuemanagement.productmanagement.Product_Plan_Mapping.dto.Productplanmappingdto;
import org.mapstruct.Mapper;

@Mapper
public interface Productplanmappingmapper extends IBaseMapper<Productplanmappingdto, Productplanmapping> {
}
