package com.adopt.revenuemanagement.core.acl.model;


import com.adopt.revenuemanagement.core.acl.domain.CustomACLEntry;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import javax.persistence.Transient;

@JsonIdentityInfo(
		generator = ObjectIdGenerators.PropertyGenerator.class,
		property = "id")
public class CustomACLEntryDTO {

	private Integer id;

    private int classid;
        
	private Integer roleId;	
    
    private int permit;



	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getClassid() {
		return classid;
	}

	public void setClassid(int classid) {
		this.classid = classid;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public int getPermit() {
		return permit;
	}

	public void setPermit(int permit) {
		this.permit = permit;
	}
	
	public CustomACLEntryDTO(CustomACLEntry aclEntry) {
		this.id = aclEntry.getId();
		this.classid = aclEntry.getClassid();
		this.permit = aclEntry.getPermit();
		if(aclEntry.getRoleid() != null)
			this.roleId = aclEntry.getRoleid().getId().intValue();
	}

	public CustomACLEntryDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	
}
