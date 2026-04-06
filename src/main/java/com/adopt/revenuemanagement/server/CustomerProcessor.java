package com.adopt.revenuemanagement.server;

import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMappping;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMapppingRepository;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.service.postpaid.PostpaidInvoiceService;
import com.adopt.revenuemanagement.core.service.prepaid.PrepaidInvoiceService;
import com.adopt.revenuemanagement.rabbitmq.MessageReceiverWithThread;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ProductManagreementMessage.ChangePlanMessage;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@NoArgsConstructor
public class CustomerProcessor implements Runnable{

    private static final Logger logger = LoggerFactory.getLogger(InvoiceProcessor.class);

    private CustomerBillingMessage msg;
    private MessageReceiverWithThread messageReceiverWithThread;

    private Customers customers;
    @PersistenceContext
    EntityManager entityManager;



    public CustomerProcessor(MessageReceiverWithThread messageReceiverWithThread, CustomerBillingMessage customerBillingMessage, Customers customers)
    {
        this.messageReceiverWithThread=messageReceiverWithThread;
        this.msg=customerBillingMessage;
        this.customers=customers;
    }

    @Override
    public void run() {
        messageReceiverWithThread.processMessage(msg,customers);
    }
}
