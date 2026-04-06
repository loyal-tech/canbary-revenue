package com.adopt.revenuemanagement.core.mapper.customer;

import com.adopt.revenuemanagement.core.dto.customer.CustPlanMapppingDto;
import com.adopt.revenuemanagement.core.dto.customer.CustomerDto;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMappping;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import org.mapstruct.Context;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public abstract class CustPlanMapppingMapper implements IBaseMapper<CustPlanMapppingDto, CustPlanMappping> {
    public abstract CustPlanMapppingDto domainToDTO(CustPlanMappping data, @Context CycleAvoidingMappingContext context);

    @Override
    public abstract CustPlanMappping dtoToDomain(CustPlanMapppingDto dtoData, @Context CycleAvoidingMappingContext context);
}
