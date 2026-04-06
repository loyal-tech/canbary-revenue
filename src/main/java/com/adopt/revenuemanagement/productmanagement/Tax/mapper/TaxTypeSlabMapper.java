package com.adopt.revenuemanagement.productmanagement.Tax.mapper;

import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.Tax.domain.TaxTypeSlab;
import com.adopt.revenuemanagement.productmanagement.Tax.dto.TaxTypeSlabPojo;
import org.mapstruct.Mapper;

@Mapper
public interface TaxTypeSlabMapper extends IBaseMapper<TaxTypeSlabPojo, TaxTypeSlab> {
}
