package com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.mapper;


import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.domain.TimeBasePolicy;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.module.TimeBasePolicyDTO;
import org.mapstruct.Mapper;

@Mapper
public interface TimeBasePolicyMapper extends IBaseMapper<TimeBasePolicyDTO, TimeBasePolicy> {
}
