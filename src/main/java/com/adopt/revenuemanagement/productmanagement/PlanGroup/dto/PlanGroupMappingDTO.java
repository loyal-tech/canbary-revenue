package com.adopt.revenuemanagement.productmanagement.PlanGroup.dto;


import com.adopt.revenuemanagement.core.dto.common.Auditable;
import com.adopt.revenuemanagement.productmanagement.Plan.domain.PostpaidPlan;
import com.adopt.revenuemanagement.productmanagement.Plan.dto.PostpaidPlanPojo;
import lombok.Data;

import javax.persistence.Transient;
import java.util.List;

@Data
public class PlanGroupMappingDTO extends Auditable {

	private Integer planGroupMappingId;
	private Integer planId;
	@Transient
	private PostpaidPlanPojo postpaidPlanPojo;
	private Integer planGroupId;
	private PostpaidPlan plan;
	private Double validity;
	private Integer mvnoId;
	private String service;
	private Double newOfferPrice;
	private List<PlanGroupMappingChargeRelDto> chargeList;

}
