package com.adopt.revenuemanagement.productmanagement.servicePlan.mapper;

import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import com.adopt.revenuemanagement.productmanagement.PlanService.domain.Services;
import com.adopt.revenuemanagement.productmanagement.servicePlan.model.ServicesDTO;
import org.mapstruct.Mapper;

@Mapper
public interface ServicesMapper  extends IBaseMapper<ServicesDTO, Services> {
}
