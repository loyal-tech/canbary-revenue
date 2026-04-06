package com.adopt.revenuemanagement.core.acl.mapper;


import com.adopt.revenuemanagement.core.acl.domain.CustomACLEntry;
import com.adopt.revenuemanagement.core.acl.model.CustomACLEntryDTO;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;

import org.mapstruct.Mapper;

@Mapper
public interface CustomACLEntryMapper extends IBaseMapper<CustomACLEntryDTO, CustomACLEntry> {
}
