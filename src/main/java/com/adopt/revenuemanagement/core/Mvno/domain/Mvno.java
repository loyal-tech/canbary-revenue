package com.adopt.revenuemanagement.core.Mvno.domain;


import com.adopt.revenuemanagement.core.data.IBaseData;
import com.adopt.revenuemanagement.core.dto.common.Auditable;
import com.adopt.revenuemanagement.core.security.AuditableListener;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.ToString;
import org.javers.core.metamodel.annotation.DiffIgnore;

import javax.persistence.*;

@Data
@Entity
@ToString
@Table(name = "tblmmvno")
@EntityListeners(AuditableListener.class)
public class Mvno extends Auditable implements IBaseData<Long> {
	
	@Id
    @Column(name = "MVNOID", nullable = false, length = 40)
    private Long id;
	
	@Column(name = "NAME", nullable = false, length = 64)
    private String name;

	@Column(name = "full_name", nullable = false,length = 255)
	private String fullName;

	@Column(name = "USERNAME", nullable = false, length = 200)
	private String username;

	@Column(name = "PASSWORD", nullable = false, length = 200)
	private String password;
	
	@Column(name = "SUFFIX", nullable = false, length = 16)
    private String suffix;

	@Column(name = "DESCRIPTION", nullable = false, length = 255)
    private String description;
	
	@Column(name = "EMAIL", nullable = false, length = 255)
    private String email;
	
	@Column(name = "PHONE", nullable = false, length = 255)
    private String phone;
    
	@Column(name = "STATUS", nullable = false, length = 40)
	private String status;
	
	@Column(name = "LOGOFILE", nullable = false, length = 255)
	private String logfile;
	
	@Column(name = "MVNOHEADER", nullable = false, length = 255)
	private String mvnoHeader;
	
	@Column(name = "MVNOFOOTER", nullable = false, length = 255)
	private String mvnoFooter;
	
	@Column(columnDefinition = "Boolean default false", nullable = false)
    private Boolean isDelete = false;

	@Column(name = "cust_invoice_ref_id")
	private Integer custInvoiceRefId;
	@Column(name = "mvno_payment_due_days")
	private Integer mvnoPaymentDueDays;
	@Column(name="clientid")
	private String clientId;

	@Column(name="ADDRESS")
	private String address;

	@Column(name = "isp_commission_percentage")
	private Double ispCommissionPercentage;

	@Column(name = "isp_bill_day")
	private Integer ispBillDay;

	@Column(name = "bill_type")
	private String billType;

	@JsonIgnore
	@Override
	public Long getPrimaryKey() {
        return id;
	}

	@Override
    public void setDeleteFlag(boolean deleteFlag) {
        this.isDelete = deleteFlag;
    }

    @Override
    public boolean getDeleteFlag() {
        return this.isDelete;
    }

}
