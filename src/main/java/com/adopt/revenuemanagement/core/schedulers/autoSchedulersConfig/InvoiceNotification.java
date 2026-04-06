package com.adopt.revenuemanagement.core.schedulers.autoSchedulersConfig;

import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.schedulers.ScheduledTask;
import com.adopt.revenuemanagement.core.schedulers.SchedulerManagement;
import com.adopt.revenuemanagement.core.service.ExportInvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component(Constants.SCHEDULERS_NAME.AUTO_INVOICE_NOTIFICATION)
public class InvoiceNotification implements ScheduledTask {

    @Autowired
    private ExportInvoiceService exportInvoiceService;
    @Override
    public void execute(SchedulerManagement schedulerManagement) {
        exportInvoiceService.startInvoiceNotificationThread(true, null);
    }
}
