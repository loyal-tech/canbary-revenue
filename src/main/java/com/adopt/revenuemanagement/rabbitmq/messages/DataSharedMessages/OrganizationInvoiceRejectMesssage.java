package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;

import com.adopt.revenuemanagement.core.dto.customer.CustPlanMapppingDto;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class OrganizationInvoiceRejectMesssage {
    List<CustPlanMapppingDto> custPlanMapppingDtos;
}
