package com.adopt.revenuemanagement.autoassign;

import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.core.entity.debitdoc.TrialDebitDocument;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutoAdjustPaymentRequest {
    private CustomerBillingMessage customerBillingMessage;
    private DebitDocument debitDocument;
    private TrialDebitDocument trialDebitDocument;
}

