package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class CaftoCustomerMessage {

    private Integer customerId;

    private Integer loggedInUser;

    private String status;

    private String cafApproveStatus;

    private String discountexpdate;
}
