package com.adopt.revenuemanagement.core.mapper.common;

import com.adopt.revenuemanagement.core.dto.invoice.CreditDocChargeRelDTO;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDocChargeRel;
import com.adopt.revenuemanagement.mastermanagement.BankManagement.domain.BankManagement;
import com.adopt.revenuemanagement.mastermanagement.BankManagement.model.BankManagementDTO;
import org.mapstruct.Context;

import java.util.List;

public interface IBaseMapper<DTO, DATA> {
//    Object domainToDTO(DATA data, @Context CycleAvoidingMappingContext context);

    DTO domainToDTO(DATA data, @Context CycleAvoidingMappingContext context);
    DATA dtoToDomain(DTO dtoData, @Context CycleAvoidingMappingContext context);

    List<BankManagementDTO> domainToDTO(List<BankManagement> bankManagementList, @Context CycleAvoidingMappingContext context);
//    List<DTO> domainToDTO(List<DATA> data, @Context CycleAvoidingMappingContext context);

//    @Mappings({
//            @Mapping(target = "mvnoId", ignore = true)
//    })
//    DATA updateDTOToDomain(DTO dto, @MappingTarget DATA data, @Context CycleAvoidingMappingContext context);
}

