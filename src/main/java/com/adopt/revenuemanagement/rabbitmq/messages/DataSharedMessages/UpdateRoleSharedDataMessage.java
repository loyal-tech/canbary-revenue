package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;

import com.adopt.revenuemanagement.core.acl.domain.CustomACLEntry;
import lombok.Data;

import java.util.List;

@Data
public class UpdateRoleSharedDataMessage {
    private Long id;
    private String rolename;
    private String status;
    private Boolean sysRole = false;
    private List<CustomACLEntry> aclEntry;

    private Boolean isDelete;
    private Integer mvnoId;
    private Integer lcoId;
    private Integer createdById;
    private Integer lastModifiedById;
}
