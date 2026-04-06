package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ProductManagreementMessage;


import com.adopt.revenuemanagement.mastermanagement.ServiceArea.domain.ServiceArea;
import com.adopt.revenuemanagement.productmanagement.PlanGroup.domain.PlanGroupMapping;
import com.adopt.revenuemanagement.productmanagement.PlanGroup.domain.PlanGroupMappingChargeRel;
import com.adopt.revenuemanagement.productmanagement.PlanGroup.domain.ServiceAreaPlanGroupMapping;
import com.adopt.revenuemanagement.productmanagement.Product_Plan_Group_Mapping.ProductPlanGroupMapping;
import lombok.Data;

import java.util.List;

@Data
public class SavePlanGroupSharedDataMessage {
    private Integer planGroupId;
    private String planGroupName;
    private String status;
    private Integer mvnoId;
    private String plantype;
    private String planMode;
    private Boolean isDelete;
    private List<PlanGroupMapping> planMappingList;
    private Double dbr;
    private Long buId;
    private String planGroupType;
    private String category;
    private Integer nextTeamHierarchyMappingId;
    private Integer nextStaff;
    private String accessibility;
    private Boolean allowDiscount;
    private Double offerprice;
    private List<ServiceArea> servicearea;
    private List<ProductPlanGroupMapping> productPlanGroupMappingList;
    private List<PlanGroupMappingChargeRel> planGroupMappingChargeRelsList;
    private List<ServiceAreaPlanGroupMapping> serviceAreaPlanGroupMappingList;
    private Long templateId;
    private Boolean invoiceToOrg;
    private Boolean requiredApproval;
    private Integer createdById;
    private Integer lastModifiedById;
}
