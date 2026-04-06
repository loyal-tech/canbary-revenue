package com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.mapper;


import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.domain.TimeBasePolicyDetails;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.module.TimeBasePolicyDetailsDTO;
import org.mapstruct.Mapper;

@Mapper
public interface CustomerTimebasePolicyDetailsMapper extends IBaseMapper<TimeBasePolicyDetailsDTO, TimeBasePolicyDetails> {
}
