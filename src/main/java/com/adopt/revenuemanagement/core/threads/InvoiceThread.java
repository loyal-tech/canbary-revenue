package com.adopt.revenuemanagement.core.threads;

import com.adopt.revenuemanagement.core.service.prepaid.PrepaidInvoiceService;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@NoArgsConstructor
@Service
public class InvoiceThread implements Runnable{

    private CustomerBillingMessage message;

    private LocalDateTime currentDate;

    private PrepaidInvoiceService prepaidInvoiceService;

    public InvoiceThread(final CustomerBillingMessage message, PrepaidInvoiceService prepaidInvoiceService, LocalDateTime currentDate) {
        this.message = message;
        this.currentDate = currentDate;
        this.prepaidInvoiceService = prepaidInvoiceService;
    }

    @Override
    public void run() {
        log.info("----------------------------Message receive for billing invoice: "+message.getMessageId()+" currentDate: "+currentDate);
        prepaidInvoiceService.createPrepaidInvoice(message,null);
    }
}
