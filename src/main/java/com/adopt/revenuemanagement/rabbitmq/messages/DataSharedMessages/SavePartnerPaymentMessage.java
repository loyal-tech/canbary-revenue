package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;

import com.adopt.revenuemanagement.core.service.partner.PartnerPayment;
import com.adopt.revenuemanagement.core.service.partner.PartnerPaymentDTO;
import lombok.Data;

@Data
public class SavePartnerPaymentMessage {
    private PartnerPayment partnerPayment;
    private PartnerPaymentDTO partnerPaymentDTO;
}
