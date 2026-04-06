package com.adopt.revenuemanagement.productmanagement.Discount.mapper;


import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.Discount.domain.DiscountMapping;
import com.adopt.revenuemanagement.productmanagement.Discount.dto.DiscountMappingPojo;
import org.mapstruct.Mapper;

@Mapper
public interface DiscountPlanMappingMapper extends IBaseMapper<DiscountMappingPojo, DiscountMapping> {
}
