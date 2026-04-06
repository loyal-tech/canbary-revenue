package com.adopt.revenuemanagement.FeignClient;


import com.adopt.revenuemanagement.autoassign.AutoRenewOrAddonPlanRequestDto;
import com.adopt.revenuemanagement.core.dto.common.GenericDataDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "ADOPTAPIGATEWAYBSS-SERVICE",contextId = "AdoptCustomermanagementService")
public interface CMSClient {
    @PostMapping("/api/v1/cms/subscriber/autoApprovalPayment")
    GenericDataDTO autoApprovalPayment(@RequestBody AutoRenewOrAddonPlanRequestDto renewOrAddonPlanRequestDto, @RequestHeader("Authorization") String token);

}
