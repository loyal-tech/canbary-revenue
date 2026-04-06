package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;


import com.adopt.revenuemanagement.core.entity.role.domain.Role;
import com.adopt.revenuemanagement.core.entity.staff.StaffUser;
import com.adopt.revenuemanagement.core.entity.staff.Teams;
import com.adopt.revenuemanagement.mastermanagement.BusinessUnit.domain.BusinessUnit;
import com.adopt.revenuemanagement.mastermanagement.ServiceArea.domain.ServiceArea;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class SaveStaffUserSharedDataMessage {
    private Integer id;
    private String username;
    private String password;
    private String firstname;
    private String lastname;
    private String status;
    private String last_login_time;
    private Integer partnerid;
    private Set<Role> roles = new HashSet<>();
//    private Set<Teams> team = new HashSet<>();
    private Boolean isDelete = false;
    private ServiceArea servicearea;
    private BusinessUnit businessUnit;
    private Integer mvnoId;
    private Integer branchId;
    private List<ServiceArea> serviceAreaNameList = new ArrayList<>();
    private List<BusinessUnit> businessUnitNameList = new ArrayList<>();

    private Integer parentStaffId;
    private String email;
    private String phone;
    private Integer lcoId;
    private String countryCode;
    private Integer createdById;
    private Integer lastModifiedById;
    private List<Teams  > teamsList = new ArrayList<>();

    public SaveStaffUserSharedDataMessage() {
    }

    public SaveStaffUserSharedDataMessage(StaffUser staffUser){

        this.id = staffUser.getId();
        this.username = staffUser.getUsername();
        this.status = staffUser.getStatus();
        this.last_login_time = String.valueOf(staffUser.getLast_login_time());
        this.createdById = staffUser.getCreatedById();
        this.lastModifiedById = staffUser.getLastModifiedById();
        this.password = staffUser.getPassword();
        this.branchId = staffUser.getBranchId();
        this.mvnoId = staffUser.getMvnoId();
//        this.businessUnitNameList = staffUser.getBusinessUnitNameList();
//        this.serviceAreaNameList = staffUser.getServiceAreaNameList();
        this.countryCode = staffUser.getCountryCode();
        this.phone = staffUser.getPhone();
        this.email =staffUser.getEmail();
        //if(staffUser.getRoles()!=null){
            //this.roles = staffUser.getRoles();
        //;}
//        if(staffUser.getStaffUserparent()!=null){
//            this.parentStaffId = staffUser.getStaffUserparent().getId();
//        }
        if(staffUser.getPartnerid()!=null){
            this.partnerid = staffUser.getPartnerid();
        }
        this.isDelete = staffUser.getIsDelete();
        this.lcoId = staffUser.getLcoId();
//        if(staffUser.getTeam()!=null){
//            for(Teams teams : staffUser.getTeam()){
//                Teams teamsobj = new Teams();
//                teamsobj.setId(teams.getId());
//                teamsobj.setName(teams.getName());
//                teamsobj.setMvnoId(teams.getMvnoId());
//                teamsobj.setStatus(teams.getStatus());
//                teamsobj.setMvnoId(teams.getMvnoId());
//                teamsobj.setLcoId(teams.getLcoId());
//                this.teamsList.add(teamsobj);
//            }
//        }
        this.isDelete = staffUser.getIsDelete();
        this.mvnoId =staffUser.getMvnoId();
        this.firstname = staffUser.getFirstname();
        this.lastname = staffUser.getLastname();
        if(staffUser.getLast_login_time()!=null) {
            this.last_login_time = staffUser.getLast_login_time().toString();
        }
        this.status = staffUser.getStatus();

    }



}
