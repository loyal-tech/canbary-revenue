package com.adopt.revenuemanagement.productmanagement.Tax.mapper;


import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.Tax.domain.TaxTypeTier;
import com.adopt.revenuemanagement.productmanagement.Tax.dto.TaxTypeTierPojo;
import org.mapstruct.Mapper;

@Mapper
public interface TaxTypeTierMapper extends IBaseMapper<TaxTypeTierPojo, TaxTypeTier> {
}
