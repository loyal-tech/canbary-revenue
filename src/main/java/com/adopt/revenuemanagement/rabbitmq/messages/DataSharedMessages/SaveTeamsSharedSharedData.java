package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;

import com.adopt.revenuemanagement.core.entity.partner.Partner;
import com.adopt.revenuemanagement.core.entity.staff.StaffUser;
import com.adopt.revenuemanagement.core.entity.staff.Teams;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class SaveTeamsSharedSharedData {


    private Long id;


    private String name;


    private String status;


    private Set<StaffUser> staffUser = new HashSet<>();


    private Boolean isDeleted = false;


    private Partner partner;


    private Integer mvnoId;


    private Teams parentTeams;

    private String cafStatus;

    private String teamType;

    private Integer lcoId;
    private Integer createdById;
    private Integer lastModifiedById;
}


