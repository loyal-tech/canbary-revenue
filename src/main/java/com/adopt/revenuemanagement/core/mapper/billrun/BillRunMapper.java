package com.adopt.revenuemanagement.core.mapper.billrun;

import com.adopt.revenuemanagement.core.dto.billrun.BillRunPojo;
import com.adopt.revenuemanagement.core.dto.customer.CustomerDto;
import com.adopt.revenuemanagement.core.entity.Billrun.BillRun;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import org.mapstruct.Context;
import org.mapstruct.Mapper;

@Mapper
public interface BillRunMapper extends IBaseMapper<BillRunPojo, BillRun> {
    @Override
    public abstract BillRunPojo domainToDTO(BillRun data, @Context CycleAvoidingMappingContext context);

    @Override
    public abstract BillRun dtoToDomain(BillRunPojo dtoData, @Context CycleAvoidingMappingContext context);
}
