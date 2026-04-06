package com.adopt.revenuemanagement.scheduler;


import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.entity.partner.Partner;
import com.adopt.revenuemanagement.core.entity.partner.PartnerDebitDocument;
import com.adopt.revenuemanagement.core.entity.partner.PartnerLedgerDetails;
import com.adopt.revenuemanagement.core.repository.partner.PartnerDebitDocRepository;
import com.adopt.revenuemanagement.core.repository.partner.PartnerLedgerDetailsRepository;
import com.adopt.revenuemanagement.core.repository.partner.PartnerRepository;
import com.adopt.revenuemanagement.core.service.ClientServ.domain.ClientService;
import com.adopt.revenuemanagement.core.service.ClientServ.repository.ClientServiceRepository;
import com.adopt.revenuemanagement.core.service.ClientServ.service.ClientServiceSrv;
import com.adopt.revenuemanagement.core.service.common.InvoiceUtil;
import com.adopt.revenuemanagement.core.service.partner.PartnerService;
import com.adopt.revenuemanagement.core.service.prepaid.PrepaidInvoiceService;
import org.apache.tomcat.jni.Local;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.w3c.dom.stylesheets.LinkStyle;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PartnerCommissionInvoiceScheduler {

    @Autowired
    private PartnerService partnerService;

    @Scheduled(cron ="${cronJobTimeForPartnerCommissionInvoice}}")
    public void generatePartnerCommissionInvoice()
    {
        LocalDate startOfMonth = LocalDate.now().minusMonths(12).with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = LocalDate.now();
        LocalDate nextBillDate=LocalDate.now();
        partnerService.generatePartnerCommissionInvoice(nextBillDate,startOfMonth,endOfMonth,null);
    }
}
