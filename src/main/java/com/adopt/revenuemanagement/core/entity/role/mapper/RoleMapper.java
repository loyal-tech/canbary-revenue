package com.adopt.revenuemanagement.core.entity.role.mapper;

import com.adopt.revenuemanagement.core.entity.role.domain.Role;
import com.adopt.revenuemanagement.core.entity.role.model.RoleDTO;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;

import org.mapstruct.Mapper;

@Mapper
public interface RoleMapper extends IBaseMapper<RoleDTO, Role> {
}
