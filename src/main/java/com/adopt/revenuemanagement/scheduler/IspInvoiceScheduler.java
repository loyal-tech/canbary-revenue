package com.adopt.revenuemanagement.scheduler;

import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.service.SchedulerLockService;
import com.adopt.revenuemanagement.isp.IspInvoiceService;
import com.adopt.revenuemanagement.scheduler.audit.SchedulerAudit;
import com.adopt.revenuemanagement.scheduler.audit.SchedulerAuditService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@EnableScheduling
public class IspInvoiceScheduler {

    private static final Logger logger = LoggerFactory.getLogger(IspInvoiceScheduler.class);

    @Autowired
    private SchedulerLockService schedulerLockService;

    @Autowired
    private SchedulerAuditService schedulerAuditService;

    @Autowired
    private IspInvoiceService ispInvoiceService;

    @Scheduled(cron = "${cronjobtimeforispautobill}")
    public void cronjobtimeforispautobill() {
        logger.info("XXXXXXXXXXXX---------- ISP_AUTO_BILL_SCHEDULER START ---------XXXXXXXXXXXX");
        SchedulerAudit schedulerAudit = new SchedulerAudit();
        schedulerAudit.setStartTime(LocalDateTime.now());
        schedulerAudit.setSchedulerName(Constants.SCHEDULER_AUDIT.ISP_AUTO_BILL_SCHEDULER);
        if (!schedulerLockService.isSchedulerLocked(CommonConstants.ISP_AUTO_BILL)) {
            schedulerLockService.acquireSchedulerLock(CommonConstants.ISP_AUTO_BILL);
            try {
                logger.info("********* ISP_AUTO_BILL_SCHEDULER **************");
                ispInvoiceService.ispInvoiceGenerate();
                schedulerAudit.setEndTime(LocalDateTime.now());
                schedulerAudit.setDescription("Isp Auto Bill Scheduler Run Success");
                schedulerAudit.setStatus(Constants.SCHEDULER_AUDIT.SCHEDULER_STATUS_SUCCESS);
                schedulerAudit.setTotalCount(null);
            } catch (Exception ex) {
                schedulerAudit.setEndTime(LocalDateTime.now());
                schedulerAudit.setDescription(ExceptionUtils.getRootCauseMessage(ex));
                schedulerAudit.setStatus(Constants.SCHEDULER_AUDIT.SCHEDULER_STATUS_FAILURE);
                logger.error(ex.toString(), ex);
                logger.error("**********Scheduler Showing ERROR***********");
            } finally {
                schedulerAuditService.saveEntity(schedulerAudit);
                schedulerLockService.releaseSchedulerLock(CommonConstants.ISP_AUTO_BILL);
                logger.info("XXXXXXXXXXXX---------- ISP_AUTO_BILL_SCHEDULER Scheduler Locked released ---------XXXXXXXXXXXX");
            }
        } else {
            schedulerAudit.setEndTime(LocalDateTime.now());
            schedulerAudit.setDescription("Isp Auto Bill Scheduler Lock held by another instance");
            schedulerAudit.setStatus(Constants.SCHEDULER_AUDIT.SCHEDULER_STATUS_LOCKED);
            schedulerAuditService.saveEntity(schedulerAudit);
            logger.warn("XXXXXXXXXXXX----------Isp Auto Bill Scheduler Locked held by another instance---------XXXXXXXXXXXX");
        }
    }
}
