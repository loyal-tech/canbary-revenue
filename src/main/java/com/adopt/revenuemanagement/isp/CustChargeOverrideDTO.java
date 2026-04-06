package com.adopt.revenuemanagement.isp;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CustChargeOverrideDTO {
	
	private Integer custid;
	
	private List<CustChargeDetailsPojo> custChargeDetailsPojoList;

	private Integer billableCustomerId=null;

	private String paymentOwner;

	private Integer paymentOwnerId;

	private Boolean isRenew;

	private Integer parentId;

	private Integer taxInPer;

	private Boolean isMvnoCharge;

	private List<Integer> debitDocDetailIds;

	private LocalDateTime ispFromDate;

	private LocalDateTime  ispToDate;

	private Integer mvnoId;

}
