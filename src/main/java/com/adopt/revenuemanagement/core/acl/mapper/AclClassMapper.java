package com.adopt.revenuemanagement.core.acl.mapper;

import com.adopt.revenuemanagement.core.acl.domain.AclClass;
import com.adopt.revenuemanagement.core.acl.model.AclClassDTO;
import com.adopt.revenuemanagement.core.mapper.common.IBaseMapper;
import org.mapstruct.Mapper;

@Mapper
public interface AclClassMapper extends IBaseMapper<AclClassDTO, AclClass> {
}
