package com.adopt.revenuemanagement.core.mapper.invoice;

import com.adopt.revenuemanagement.core.dto.invoice.DebitDocumentDto;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.core.mapper.customer.CustomerMapper;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring", uses = {CustomerMapper.class})
public abstract class DebitDocumentMapper implements IBaseMapper<DebitDocumentDto, DebitDocument> {

    @Override
    public abstract DebitDocumentDto domainToDTO(DebitDocument debitDocument, CycleAvoidingMappingContext context);

    @Override
    public abstract DebitDocument dtoToDomain(DebitDocumentDto dtoData, CycleAvoidingMappingContext context);
}
