package com.adopt.revenuemanagement.core.service;

import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMappping;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMapppingRepository;
import com.adopt.revenuemanagement.core.repository.customer.VasPlanChargeRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocRepository;
import com.adopt.revenuemanagement.core.security.dto.LoggedInUser;
import com.adopt.revenuemanagement.core.service.common.TransactionUtil;
import com.adopt.revenuemanagement.core.service.prepaid.BooleanWithMessage;
import com.adopt.revenuemanagement.core.vasplan.VasPlan;
import com.adopt.revenuemanagement.core.vasplan.VasPlanCharge;
import com.adopt.revenuemanagement.core.vasplan.VasPlanRepository;
import com.adopt.revenuemanagement.productmanagement.Plan.domain.CustPlanMapppingPojo;
import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ChangeVasPackMessage;
import com.adopt.revenuemanagement.rabbitmq.messages.SaveVasSharedDataMessage;
import com.adopt.revenuemanagement.rabbitmq.messages.UpdateVasSharedDataMessage;
import com.adopt.revenuemanagement.scheduler.PostpaidManualPaymentAdjustmentScheduler;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VasPlanService {


    @Autowired
    private VasPlanChargeRepository vasPlanChargeRepository;
    @Autowired
    private VasPlanRepository vasPlanRepository;
    @Autowired
    private DebitDocRepository debitDocRepository;

    @Autowired
    private CustPlanMapppingRepository custPlanMapppingRepository;

    @Autowired
    private TransactionUtil transactionUtil;

//    private static final Logger log = LoggerFactory.getLogger(VasPlanService.class);
    @Transactional
    public void saveVasPlan(SaveVasSharedDataMessage dataMessage) {
        try {
            // 1️⃣ Create VasPlan entity from incoming message
            VasPlan vasPlan = new VasPlan();
            vasPlan.setId(dataMessage.getId());
            vasPlan.setName(dataMessage.getName());
            vasPlan.setPauseDaysLimit(dataMessage.getPauseDaysLimit());
            vasPlan.setPauseTimeLimit(dataMessage.getPauseTimeLimit());
            vasPlan.setTatId(dataMessage.getTatId());
            vasPlan.setInventoryReplaceAfterYears(dataMessage.getInventoryReplaceAfterYears());
            vasPlan.setInventoryPaidMonths(dataMessage.getInventoryPaidMonths());
            vasPlan.setInventoryCount(dataMessage.getInventoryCount());
            vasPlan.setShiftLocationYears(dataMessage.getShiftLocationYears());
            vasPlan.setShiftLocationMonths(dataMessage.getShiftLocationMonths());
            vasPlan.setShiftLocationCount(dataMessage.getShiftLocationCount());
            vasPlan.setPaymentType(dataMessage.getPaymentType());
            vasPlan.setVasAmount(dataMessage.getVasAmount());
            vasPlan.setMvnoId(dataMessage.getMvnoId());
            vasPlan.setIsdelete(dataMessage.getIsdelete());
            vasPlan.setIsdefault(dataMessage.getIsdefault());

            // 2️⃣ Save VasPlan
            vasPlan = vasPlanRepository.save(vasPlan);

            // 3️⃣ If charges are present, save in vasplanchargerel
            if (dataMessage.getChargeList() != null && !dataMessage.getChargeList().isEmpty()) {
                for (VasPlanCharge chargePojo : dataMessage.getChargeList()) {
                    VasPlanCharge chargeEntity = new VasPlanCharge();
                    chargeEntity.setId(chargePojo.getId());
                    chargeEntity.setCharge(chargePojo.getCharge());
                    chargeEntity.setBillingCycle(chargePojo.getBillingCycle());
                    chargeEntity.setChargePrice(chargePojo.getChargePrice());
                    chargeEntity.setCreatedate(chargePojo.getCreatedate());
                    chargeEntity.setVasPlan(vasPlan);
                    vasPlanChargeRepository.save(chargeEntity);
                }
            }

            log.info("Saved VAS Plan and Charges from Kafka message: {}");
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error saving VAS Plan from Kafka message", e);
            throw e;
        }
    }


    @Transactional
    public void updateVasPlan(UpdateVasSharedDataMessage message) {
        try {
            // 1. Load existing VasPlan
            VasPlan existingPlan = vasPlanRepository.findById(message.getId())
                    .orElseThrow(() -> new RuntimeException("VasPlan not found with ID " + message.getId()));

            // 2. Update basic fields
            existingPlan.setName(message.getName());
            existingPlan.setPauseDaysLimit(message.getPauseDaysLimit());
            existingPlan.setPauseTimeLimit(message.getPauseTimeLimit());
            existingPlan.setTatId(message.getTatId());
            existingPlan.setInventoryReplaceAfterYears(message.getInventoryReplaceAfterYears());
            existingPlan.setInventoryPaidMonths(message.getInventoryPaidMonths());
            existingPlan.setInventoryCount(message.getInventoryCount());
            existingPlan.setShiftLocationYears(message.getShiftLocationYears());
            existingPlan.setShiftLocationMonths(message.getShiftLocationMonths());
            existingPlan.setShiftLocationCount(message.getShiftLocationCount());
            existingPlan.setPaymentType(message.getPaymentType());
            existingPlan.setVasAmount(message.getVasAmount());
            existingPlan.setMvnoId(message.getMvnoId());
            existingPlan.setIsdelete(message.getIsdelete());
            existingPlan.setIsdefault(message.getIsdefault());

            // 3. Update charge list if provided
            if (message.getChargeList() != null) {
                existingPlan.getChargeList().clear();

                // add new ones
                for (VasPlanCharge charge : message.getChargeList()) {
                    charge.setVasPlan(existingPlan);
                    existingPlan.getChargeList().add(charge);
                }
            }

            vasPlanRepository.save(existingPlan);

             log.info("VasPlan updated successfully for ID: {}"+ message.getId());

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error updating VAS Plan from Kafka message", e);
            throw e;
        }
    }

    public BooleanWithMessage checkInventory(Integer custId) {
        List<CustPlanMapppingPojo> currentPlans = custPlanMapppingRepository.findAllCurrentPlansByCustId(custId);
        Integer mvnoId = getMvnoIdFromCurrentStaff();

        List<VasPlan> defaultVasPlans = vasPlanRepository.findDefaultVasPlansByMvnoIdIn(Arrays.asList(mvnoId, 1));
        if (defaultVasPlans.isEmpty()) {
            return new BooleanWithMessage(false, CommonConstants.BooleanMessages.DEFAULT_VAS_NOT_FOUND);
        }

        VasPlan selectedVasPlan;

        if (currentPlans.isEmpty()) {
            selectedVasPlan = defaultVasPlans.get(0);
            return checkInventoryPaymentLimit(custId, selectedVasPlan).isAllowed()
                    ? new BooleanWithMessage(true, CommonConstants.BooleanMessages.DEFAULT_VAS_ALLOWED)
                    : checkInventoryPaymentLimit(custId, selectedVasPlan);
        }

        Optional<Integer> optionalVasId = currentPlans.stream()
                .map(CustPlanMapppingPojo::getVasId)
                .filter(Objects::nonNull)
                .findFirst();

        if (!optionalVasId.isPresent()) {
            return new BooleanWithMessage(false, CommonConstants.BooleanMessages.VAS_PACK_ID_NOT_FOUND);
        }

        selectedVasPlan = vasPlanRepository.findById(optionalVasId.get()).orElse(null);
        if (selectedVasPlan == null) {
            return new BooleanWithMessage(false, CommonConstants.BooleanMessages.DEFAULT_VAS_NOT_FOUND);
        }

        return checkInventoryPaymentLimit(custId, selectedVasPlan).isAllowed()
                ? new BooleanWithMessage(true, CommonConstants.BooleanMessages.ALL_CONDITIONS_SATISFIED)
                : checkInventoryPaymentLimit(custId, selectedVasPlan);
    }

    public BooleanWithMessage checkInventoryPaymentLimit(Integer custId, VasPlan vasPlan) {
        if (vasPlan.getInventoryPaidMonths() == 0) {
            return new BooleanWithMessage(false, CommonConstants.BooleanMessages.INVENTORY_ELIGABLE_MONTH_UNLIMITED);
        }

        List<CustPlanMapppingPojo> plans = custPlanMapppingRepository.findAllCurrentPlansByCustIdWithoutVas(custId).stream()
                .filter(p -> p.getPlanId() != null)
                .collect(Collectors.toList());

        if (plans.isEmpty()) {
            return new BooleanWithMessage(false, CommonConstants.BooleanMessages.INVENTORY_LIMIT_NOT_ALLOWED);
        }

        Integer planId = plans.get(0).getPlanId();
        long paidInvoiceCount = debitDocRepository.countFullyPaidInvoicesNative(custId, planId);

        return paidInvoiceCount < vasPlan.getInventoryPaidMonths()
                ? new BooleanWithMessage(false, CommonConstants.BooleanMessages.INVENTORY_LIMIT_NOT_ALLOWED)
                : new BooleanWithMessage(true, CommonConstants.BooleanMessages.INVENTORY_PAYMENT_LIMIT_ALLOWED);
    }

    public Integer getMvnoIdFromCurrentStaff() {
        Integer mvnoId = null;
        try {
            SecurityContext securityContext = SecurityContextHolder.getContext();
            if (null != securityContext.getAuthentication()) {
                mvnoId = ((LoggedInUser) securityContext.getAuthentication().getPrincipal()).getMvnoId();
            }
        } catch (Exception e) {
            //        ApplicationLogger.logger.error("MVNO - getMvnoIdFromCurrentStaff" + e.getMessage(), e);
        }
        return mvnoId;
    }

    public void upgradeVasPlan(ChangeVasPackMessage vasPackMessage) {
        try {

            if (!vasPackMessage.getOldVasPackId().isEmpty()) {
                    log.info("Come in for update old vas  "+vasPackMessage.getOldVasPackId());
                    Thread.sleep(1000);
                    transactionUtil.updateExpiryVasPlan(vasPackMessage.getOldVasPackId(),LocalDateTime.now().minusHours(1));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
