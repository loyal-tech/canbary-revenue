package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;

import com.adopt.revenuemanagement.core.dto.customer.CustPlanMapppingDto;
import lombok.Data;

import java.util.List;

@Data
public class UpdateCustplanMappingMessage {

    List<CustPlanMapppingDto> custPlanMapppingDtos;
}
