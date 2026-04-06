package com.adopt.revenuemanagement.productmanagement.Tax.mapper;


import com.adopt.revenuemanagement.core.dto.customer.CustPlanMapppingDto;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMappping;
import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.Tax.domain.Tax;
import com.adopt.revenuemanagement.productmanagement.Tax.dto.TaxPojo;
import org.mapstruct.Context;
import org.mapstruct.Mapper;

@Mapper
public interface TaxMapper extends IBaseMapper<TaxPojo, Tax> {
    @Override
    public abstract TaxPojo domainToDTO(Tax data, @Context CycleAvoidingMappingContext context);

    @Override
    public abstract Tax dtoToDomain(TaxPojo dtoData, @Context CycleAvoidingMappingContext context);

}
