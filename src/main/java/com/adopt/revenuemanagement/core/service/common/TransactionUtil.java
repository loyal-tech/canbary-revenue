package com.adopt.revenuemanagement.core.service.common;

import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.entity.customers.CustomerChargeHistory;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDebitDocMapping;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDocumentDTOForAdjustment;
import com.adopt.revenuemanagement.core.repository.customer.CustomerChargeHistoryRepository;
import com.adopt.revenuemanagement.core.repository.ledger.CreditDebtMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransactionUtil {

    @PersistenceContext
    EntityManager entityManager;

    @Autowired
    private CustomerChargeHistoryRepository customerChargeHistoryRepository;

    @Autowired
    private CreditDebtMappingRepository creditDebtMappingRepository;

    @Transactional
    public void updateCreditDocuments(List<CreditDocumentDTOForAdjustment> creditDocs) {
        if (creditDocs.isEmpty()) return;

        // Extract IDs and adjusted amounts
        Map<Integer, Double> idToAdjustedAmount = creditDocs.stream()
                .collect(Collectors.toMap(CreditDocumentDTOForAdjustment::getId, CreditDocumentDTOForAdjustment::getAdjustedAmount));

        // Perform batch update
        entityManager.createQuery(
                        "UPDATE CreditDocument c SET c.adjustedAmount = CASE c.id " +
                                idToAdjustedAmount.entrySet().stream()
                                        .map(entry -> "WHEN " + entry.getKey() + " THEN " + entry.getValue())
                                        .collect(Collectors.joining(" ")) +
                                " ELSE c.adjustedAmount END WHERE c.id IN (:ids)")
                .setParameter("ids", idToAdjustedAmount.keySet())
                .executeUpdate();
    }



    @Transactional
    public void markDebitsAsFullyPaid(List<Integer> debitIds) {
        if (!debitIds.isEmpty()) {
            entityManager.createQuery("UPDATE DebitDocument d SET d.paymentStatus = :status WHERE d.id IN :ids")
                    .setParameter("status", CommonConstants.DEBIT_DOC_STATUS.FULLY_PAID)
                    .setParameter("ids", debitIds)
                    .executeUpdate();
        }
    }
    @Transactional
    public int updateCustomerNextBillDateNonVas(Integer customerId, LocalDate nextBill) {

        String sql = "UPDATE tbltcustchargehistory ch " +
                "JOIN tblcustpackagerel pm ON pm.custpackageid = ch.cust_plan_mapping_id " +
                "SET ch.next_charge_billdate = :nextBill " +
                "WHERE ch.cust_id = :customerId " +
                "AND pm.vasid IS NULL " +
                "AND pm.cust_plan_status = 'Active'";

        int updated = entityManager.createNativeQuery(sql)
                .setParameter("nextBill", nextBill)
                .setParameter("customerId", customerId)
                .executeUpdate();

        System.out.println("Updated nextBill rows = " + updated);
        return updated;
    }


    @Transactional
    public void markDebitsAsPartiallyPaid(List<Integer> debitIds) {
        if (!debitIds.isEmpty()) {
            entityManager.createQuery("UPDATE DebitDocument d SET d.paymentStatus = :status WHERE d.id IN :ids")
                    .setParameter("status", CommonConstants.DEBIT_DOC_STATUS.PARTIALY_PAID)
                    .setParameter("ids", debitIds)
                    .executeUpdate();
        }
    }

    @Transactional
    public void markCreditsAsFullyAdjusted(List<Integer> creditIds) {
        if (!creditIds.isEmpty()) {
            entityManager.createQuery("UPDATE CreditDocument c SET c.status = :status WHERE c.id IN :ids")
                    .setParameter("status", CommonConstants.CREDIT_DOC_STATUS.FULLY_ADJUSTED)
                    .setParameter("ids", creditIds)
                    .executeUpdate();
        }
    }

    @Transactional
    public void markCreditsAsPartiallyAdjusted(List<Integer> creditIds) {
        if (!creditIds.isEmpty()) {
            entityManager.createQuery("UPDATE CreditDocument c SET c.status = :status WHERE c.id IN :ids")
                    .setParameter("status", CommonConstants.CREDIT_DOC_STATUS.PARTIAL_ADJUSTED)
                    .setParameter("ids", creditIds)
                    .executeUpdate();
        }
    }

    @Transactional
    public void saveCreditDebitMappings(List<CreditDebitDocMapping> mappings) {
        if (!mappings.isEmpty()) {
            creditDebtMappingRepository.saveAll(mappings);
        }
    }

    @Transactional
    public void markTrailDebitsAsFullyPaid(List<Integer> debitIds) {
        if (!debitIds.isEmpty()) {
            entityManager.createQuery("UPDATE TrialDebitDocument d SET d.paymentStatus = :status WHERE d.id IN :ids")
                    .setParameter("status", CommonConstants.DEBIT_DOC_STATUS.FULLY_PAID)
                    .setParameter("ids", debitIds)
                    .executeUpdate();
        }
    }

    @Transactional
    public void markTrailDebitsAsPartiallyPaid(List<Integer> debitIds) {
        if (!debitIds.isEmpty()) {
            entityManager.createQuery("UPDATE TrialDebitDocument d SET d.paymentStatus = :status WHERE d.id IN :ids")
                    .setParameter("status", CommonConstants.DEBIT_DOC_STATUS.PARTIALY_PAID)
                    .setParameter("ids", debitIds)
                    .executeUpdate();
        }
    }

    @Transactional
    public void updateCustomerChargeHistory(List<Integer> custChargehistoryIds ,Double amount  , Double taxAmount) {
        if (!custChargehistoryIds.isEmpty()) {
            entityManager.createQuery("UPDATE CustomerChargeHistory c SET c.chargeAmount = :chargeAmount, c.taxAmount =:taxAmount  WHERE c.id IN :custChargehistoryIds")
                    .setParameter("custChargehistoryIds",custChargehistoryIds)
                    .setParameter("chargeAmount", amount)
                    .setParameter("taxAmount", taxAmount)
                    .executeUpdate();
        }
    }

    @Transactional
    public void updateExpiryVasPlan(List<Integer> custpackIds , LocalDateTime newExpiryDate) {
        if (!custpackIds.isEmpty()) {
            entityManager.createQuery("UPDATE CustPlanMappping c SET c.expiryDate = :newExpiryDate, c.status = 'Expired'  WHERE c.id IN :custpackIds")
                    .setParameter("custpackIds",custpackIds)
                    .setParameter("newExpiryDate",newExpiryDate)
                    .executeUpdate();
        }
    }

    @Transactional
    public void updateOldCustpackInvoice(List<Integer> custpackIds) {
        if (!custpackIds.isEmpty()) {
            entityManager.createQuery("UPDATE CustPlanMappping c SET c.isInvoiceCreated = true  WHERE c.id IN :custpackIds")
                    .setParameter("custpackIds",custpackIds)
                    .executeUpdate();
        }
    }
}
