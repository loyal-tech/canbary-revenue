package com.adopt.revenuemanagement.core.acl.model;

import lombok.Data;

import java.util.List;

@Data
public class AclClassDTO {

    private Long id;

    private String classname;

    private String dispname;

    private Long disporder;

    private Long operallid;

    private List<AclOperationsDTO> aclOperationsList;

}
