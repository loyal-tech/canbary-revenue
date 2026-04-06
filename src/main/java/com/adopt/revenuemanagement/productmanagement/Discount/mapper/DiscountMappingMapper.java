package com.adopt.revenuemanagement.productmanagement.Discount.mapper;


import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.mastermanagement.ServiceArea.domain.ServiceArea;
import com.adopt.revenuemanagement.mastermanagement.ServiceArea.model.ServiceAreaDTO;
import com.adopt.revenuemanagement.productmanagement.Discount.domain.DiscountPlanMapping;
import com.adopt.revenuemanagement.productmanagement.Discount.dto.DiscountPlanMappingPojo;
import org.mapstruct.Mapper;

@Mapper
public interface DiscountMappingMapper extends IBaseMapper<DiscountPlanMappingPojo, DiscountPlanMapping> {
    @Override
    public abstract DiscountPlanMappingPojo domainToDTO(DiscountPlanMapping data, CycleAvoidingMappingContext context);
 @Override
    public abstract DiscountPlanMapping dtoToDomain(DiscountPlanMappingPojo dtoData, CycleAvoidingMappingContext context);


}
