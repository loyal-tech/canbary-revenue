package com.adopt.revenuemanagement.isp;

import com.adopt.revenuemanagement.core.Mvno.domain.Mvno;
import com.adopt.revenuemanagement.core.Mvno.repository.MvnoRepository;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO;
import com.adopt.revenuemanagement.core.entity.customers.*;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.core.repository.customer.CustomersRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocDetailRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocRepository;
import com.adopt.revenuemanagement.core.service.postpaid.PostPaidInvoiceUtil;
import com.adopt.revenuemanagement.core.util.CurrencyUtil;
import com.adopt.revenuemanagement.productmanagement.Charge.domain.Charge;
import com.adopt.revenuemanagement.productmanagement.Charge.repocitory.ChargeRepository;

import com.adopt.revenuemanagement.scheduler.audit.SchedulerAudit;
import com.adopt.revenuemanagement.scheduler.audit.SchedulerAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class IspInvoiceService {


    @Autowired
    private ChargeRepository chargeRepository;
    @Autowired
    private DebitDocRepository debitDocRepository;
    @Value("${project.currency: Rs.}")
    private String curr;

    @Value("${project.currency.cent: Rs.}")
    private String centCurr;
    @Autowired
    private PostPaidInvoiceUtil postPaidInvoiceUtil;

    @Autowired
    private MvnoRepository mvnoRepository;

    @Autowired
    private DebitDocDetailRepository debitDocDetailRepository;
    @Autowired
    private CustomersRepository customersRepository;
    @Autowired
    private SchedulerAuditService schedulerAuditService;


    public DebitDocument createIspInvoice(CustChargeOverrideDTO custChargeOverrideDTO) {
        if (custChargeOverrideDTO != null) {
            Customers customers = customersRepository.getByCustomerId(custChargeOverrideDTO.getCustid());
            List<DebitDocDetails> debitDocDetailsList = new ArrayList<>();
            DebitDocument debitDocument = new DebitDocument();
            DebitDocDetails debitDocDetails = new DebitDocDetails();
            for (CustChargeDetailsPojo custChargeDetailsPojo : custChargeOverrideDTO.getCustChargeDetailsPojoList()) {
                debitDocDetails = setDebitDocDetails(custChargeOverrideDTO, customers, custChargeDetailsPojo);
                debitDocDetailsList.add(debitDocDetails);
            }

            if (!CollectionUtils.isEmpty(debitDocDetailsList)) {
                debitDocument = setDebitDocBasicDetails(custChargeOverrideDTO, debitDocument, debitDocDetailsList, customers);
                log.warn("Invoice Details startDate: " + debitDocument.getStartdate() + " endDate: " + debitDocument.getEndate());
            }
            debitDocument = debitDocRepository.save(debitDocument);
            for (DebitDocDetails details : debitDocDetailsList) {
                details.setDebitdocumentid(debitDocument.getId()); // or setDebitdocumentid(debitDocument.getId()) if using ID
            }
            debitDocDetailRepository.saveAll(debitDocDetailsList);
            updateDebitDocDetailsForMvnoInoivce(custChargeOverrideDTO.getDebitDocDetailIds(), debitDocument.getId());
            return debitDocument;

        }
        return null;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void updateDebitDocDetailsForMvnoInoivce(List<Integer> debitDocDetailsIds, Integer debitDocId) {
        try {
            debitDocDetailRepository.updateMvNodeBitDocumentId(debitDocId, debitDocDetailsIds);
        } catch (Exception ex) {
            log.error("Exception to update mvnoDocId in customer invoices: " + ex.getMessage());
        }
    }

    public DebitDocDetails setDebitDocDetails(CustChargeOverrideDTO custChargeOverrideDTO, Customers customers, CustChargeDetailsPojo custChargeDetailsPojo) {
        log.info("Initiated setDebitDocDetails process for isp invoice  for  customer :  " + customers.getUsername());
        DebitDocDetails debitDocDetails = new DebitDocDetails();
        Object result = chargeRepository.findChargeByIdNative(Long.valueOf(custChargeDetailsPojo.getChargeid()));
        Object[] row = (Object[]) result;
        Integer chargeId = Math.toIntExact(((Number) row[0]).longValue());
        String chargeName = (String) row[1];
        String chargeType = (String) row[2];
        debitDocDetails.setChargecycle(String.valueOf(custChargeDetailsPojo.getBillingCycle()));
        debitDocDetails.setChargename(chargeName);
        debitDocDetails.setChargeid(chargeId);
        debitDocDetails.setChargetype(chargeType);

        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription("ISP Customer Invoice");
        debitDocDetails.setProrationtype("F");
        debitDocDetails.setStartdate(custChargeOverrideDTO.getIspFromDate());
        debitDocDetails.setEnddate(custChargeOverrideDTO.getIspToDate());
        boolean discountAlreadyAppliend = false;


//        List<DebitDocDetailDTO> debitDocDetails1 = debitDocRepository.getDebitDocDTOByMvnoAndBillDate(custChargeOverrideDTO.getMvnoId(), custChargeOverrideDTO.getIspFromDate().atStartOfDay(), custChargeOverrideDTO.getIspToDate().atStartOfDay());

        Map<String, Object> sums = debitDocRepository.getDebitDocDetailSums(custChargeOverrideDTO.getDebitDocDetailIds());

        BigDecimal totalAmountBD = (BigDecimal) sums.get("total_amount_sum");
        BigDecimal totalTaxBD = (BigDecimal) sums.get("total_tax_sum");
        BigDecimal totalSubtotalBD = (BigDecimal) sums.get("total_subtotal_sum");

        Double totalAmount = totalAmountBD != null ? totalAmountBD.doubleValue() : 0.0;
        Double totalTax = totalTaxBD != null ? totalTaxBD.doubleValue() : 0.0;
        Double subtotal = totalSubtotalBD != null ? totalSubtotalBD.doubleValue() : 0.0;

        debitDocDetails.setSubtotal(subtotal);
//        chargeHistory.setTaxAmount(0.0);      //Will not work as set 0 will set 0 in all tax
        debitDocDetails.setTax(totalTax);
        //double discountedAmount = debitDocDetails.getSubtotal() + debitDocDetails.getTax();
//        if(debitDocDetails.getDiscountPercentage() != null) {
//            //debitDocDetails.setDiscount(calculateDiscount(discountedAmount, debitDocDetails.getDiscountPercentage()));
//            if(chargeHistory.getDiscount()!=null) //-ve discount should not be in invoice
//                debitDocDetails.setDiscount(chargeHistory.getDiscount());
//            else
//                debitDocDetails.setDiscount(0d);
//        }
//        else
        debitDocDetails.setDiscount(0d);


        debitDocDetails.setTotalamount(totalAmount);
//        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax() + (debitDocDetails.getInstallmentInterest() != null ? debitDocDetails.getInstallmentInterest() : 0));
        log.debug("Setting Total amount in debitDocDetails with tax for   customer : " + customers.getUsername() + " as :" + (debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax()));
        return debitDocDetails;
    }

    public DebitDocument setDebitDocBasicDetails(CustChargeOverrideDTO custChargeOverrideDTO, DebitDocument debitDocument1, List<DebitDocDetails> debitDocDetailsList, Customers customers) {
        // double totalCharge = debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getSubtotal).sum();
        DebitDocument debitDocument = new DebitDocument();
        double totalCharge = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getSubtotal).sum() * 10000) / 10000.0;
        double totalTax = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getTax).sum() * 10000) / 10000.0;
        double totalDiscount = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getDiscount).sum() * 10000) / 10000.0;
        double totalInstallmentCharge = (double) Math.round(debitDocDetailsList.stream().mapToDouble(d -> d.getInstallmentCharge() != null ? d.getInstallmentCharge() : 0.0).sum() * 10000) / 10000.0;
        double total = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getTotalamount).sum() * 10000) / 10000.0;
        double installmentAmount = totalCharge * totalInstallmentCharge;
        debitDocument.setDebitDocDetailsList(debitDocDetailsList);
        debitDocument.setSubtotal(totalCharge);
        debitDocument.setTax(totalTax);
        debitDocument.setInstallmentInterest(installmentAmount);
        debitDocument.setTotalamount(total);
        debitDocument.setDiscount(totalDiscount);
        debitDocument.setTotalCustomerDiscount(totalDiscount);
        debitDocument.setBilldate(LocalDateTime.now());
        debitDocument.setAdjustedAmount(0d);
        debitDocument.setCustomer(customers);
        debitDocument.setBillrunstatus(Constants.INVOICE_STATUS.GENERATED.status());
        debitDocument.setBillrunid(debitDocument.getBillrunid());
        debitDocument.setBillableToName(debitDocument.getBillableToName());
        debitDocument.setIsDelete(false);
        debitDocument.setBuId(customers.getBuId());
        //debitDocument.setDocnumber(numberSequenceUtil.getInvoiceNumber(isLco, customers.getPartner(), customers.getMvnoId()));
        debitDocument.setDocnumber("");
        debitDocument.setUsedByThread(false);
        debitDocument.setLcoId(customers.getLcoId());
        debitDocument.setPendingAmt(debitDocument.getTotalamount());
        debitDocument.setTotaldue(debitDocument.getTotalamount());
        debitDocument.setCreatedate(LocalDateTime.now());
        if (customers.getCreatedById() != null) {
            debitDocument.setCreatedById(customers.getCreatedById());
            debitDocument.setNextStaff(customers.getCreatedById());
        } else {
            debitDocument.setCreatedById(1);
        }
        debitDocument.setUpdatedate(LocalDateTime.now());
        if (customers.getLastModifiedByName() != null) {
            debitDocument.setLastModifiedByName(customers.getLastModifiedByName());
            debitDocument.setCreatedByName(customers.getCreatedByName());
            debitDocument.setLastModifiedById(customers.getLastModifiedById());
        } else {
            debitDocument.setLastModifiedByName("admin");
            debitDocument.setCreatedByName("admin");
            debitDocument.setLastModifiedById(1);

        }
        if (customers.getLastBillDate() != null)
            debitDocument.setFirstbill("N");
        else
            debitDocument.setFirstbill("Y");
        debitDocument.setPaymentStatus(Constants.INVOICE_PAYMENT_STATUS.UNPAID.status());
        if (!debitDocDetailsList.isEmpty() && debitDocDetailsList.get(0).getChargetype().equalsIgnoreCase("CUSTOMER_DIRECT")) {
            debitDocument.setIsDirectChargeInvoice(true);
        } else {
            debitDocument.setIsDirectChargeInvoice(false);
        }
        debitDocument.setStaffid(customers.getCreatedById());
        debitDocument.setPromiseToPayHoldDays("0");
        debitDocument.setIsPromiseToPayInOldCPR(false);
        debitDocument.setStatus("pending");
        debitDocument.setIsCNEnable(false);
        // debitDocument.setLocalbilldate(debitDocument.getBilldate().getDayOfMonth() + " " + debitDocument.getBilldate().getMonth().name() + " " + debitDocument.getBilldate().getYear());

        debitDocument.setStartdate(custChargeOverrideDTO.getIspFromDate());
        debitDocument.setEndate(custChargeOverrideDTO.getIspToDate());
        debitDocument.setLocalstartdate(debitDocument.getStartdate().getDayOfMonth() + " " + debitDocument.getStartdate().getMonth().name() + " " + debitDocument.getStartdate().getYear());
        LocalDateTime dueDate = postPaidInvoiceUtil.getDueDate(debitDocument.getStartdate(), customers.getMvnoId());
        debitDocument.setDuedate(dueDate);

        debitDocument.setLocalenddate(debitDocument.getEndate().getDayOfMonth() + " " + debitDocument.getEndate().getMonth().name() + " " + debitDocument.getEndate().getYear());
        if (customers.getCurrency() != null) {
            String centCurrDynamic = getSubunitName(customers.getCurrency());
            debitDocument.setTotalamountinwords(convertToAmount((debitDocument.getTotalamount() * 100) / 100, customers.getCurrency(), centCurrDynamic) + " Only");
            debitDocument.setTotaldueinwords(convertToAmount(debitDocument.getTotaldue(), customers.getCurrency(), centCurrDynamic) + " Only");
        } else {
            debitDocument.setTotalamountinwords(convertToAmount((debitDocument.getTotalamount() * 100) / 100, curr, centCurr) + " Only");
            debitDocument.setTotaldueinwords(convertToAmount(debitDocument.getTotaldue(), curr, centCurr) + " Only");
        }
        debitDocument.setPreviousbalance(0.0);
        debitDocument.setLatepaymentfee(0.0);
        debitDocument.setCurrentpayment(0.0);
        debitDocument.setCurrentdebit(0.0);

        return debitDocument;
    }

    public static String convertToAmount(Double value, String curr, String centCurr) {

        long roundedValue = Math.round(value * 100); // Convert to paisa/cent fully  (3540.28=354028)
        long amount = roundedValue / 100;            // Rs part    ( 3540)
        long centsAsInt = roundedValue % 100;             // Paisa part  ( 28)

        String amountStr = CurrencyUtil.convert(amount);
        String centStr = CurrencyUtil.convert(centsAsInt);
        return amountStr + " " + curr + " AND " + centStr + " " + centCurr;
    }

    public static String getSubunitName(String currCode) {
        if ("NGX".equals(currCode)) {
            currCode = "NGN";
        }
        Currency c = Currency.getInstance(currCode);
        int fractionDigits = c.getDefaultFractionDigits();
        switch (currCode) {
            case "MMK":
                return "Pya";
            case "INR":
                return "Paise";
            case "USD":
                return "Cent";
            case "NGN":
                return "Kobo";
            default:
                return (fractionDigits == 2 ? "Cent" : "");
        }
    }

    public Boolean ispInvoiceGenerate() {
        boolean isAnyInvoiceGenerated = false;
        LocalDateTime fromDate = null;
        LocalDateTime toDate = null;
        Map<String, String> ispBillCount = new HashMap<>();
        List<Mvno> mvnoList = mvnoRepository.findAll();
        LocalDate today = LocalDate.now();
        int day = today.getDayOfMonth();
        for (Mvno isp : mvnoList) {
            if (isp.getBillType() != null && isp.getIspBillDay() != null) {
                switch (isp.getBillType()) {
                    case "Bi-Monthly":
                        if (day == 16) {
                            fromDate = today.withDayOfMonth(1).atStartOfDay();
                            toDate = today.withDayOfMonth(15).atStartOfDay();
                            generateIspBill(isp, fromDate, toDate, ispBillCount);
                            isAnyInvoiceGenerated = true;
                        } else if (day == 1) {
                            LocalDate lastMonth = today.minusMonths(1);
                            fromDate = lastMonth.withDayOfMonth(16).atStartOfDay();
                            toDate = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth()).atStartOfDay();
                            generateIspBill(isp, fromDate, toDate, ispBillCount);
                            isAnyInvoiceGenerated = true;
                        }
                        break;
                    case "Monthly":
                        if (day == isp.getIspBillDay()) {
                            fromDate = today.minusMonths(1).withDayOfMonth(1).atStartOfDay();
                            toDate = today.minusMonths(1).withDayOfMonth(today.minusMonths(1).lengthOfMonth()).atStartOfDay();
                            generateIspBill(isp, fromDate, toDate, ispBillCount);
                            isAnyInvoiceGenerated = true;
                        }
                        break;
                }
            }
        }
        for (Map.Entry<String, String> entry : ispBillCount.entrySet()) {
            SchedulerAudit schedulerAudit = new SchedulerAudit();
            schedulerAudit.setStartTime(LocalDateTime.now());
            schedulerAudit.setEndTime(LocalDateTime.now());
            schedulerAudit.setSchedulerName(Constants.SCHEDULER_AUDIT.ISP_AUTO_BILL_SCHEDULER + " Counts For - " + entry.getKey());
            schedulerAudit.setDescription(entry.getValue());
            schedulerAudit.setStatus(Constants.SCHEDULER_AUDIT.SCHEDULER_STATUS_SUCCESS);
            schedulerAudit.setTotalCount(null);
            schedulerAuditService.saveEntity(schedulerAudit);
        }

        return isAnyInvoiceGenerated;
    }

    public void generateIspBill(Mvno isp, LocalDateTime fromDate, LocalDateTime toDate, Map<String, String> ispBillCount) {
        log.info("Isp Bill Generation Started for ISP :  {} And dates from : {} to : {}", isp.getName(), fromDate, toDate);
        List<DebitDocDetailDTO> debitDocDetails = debitDocRepository.getDebitDocDTOByMvnoAndBillDate(Math.toIntExact(isp.getId()), fromDate, toDate.plusDays(1));
        if (debitDocDetails != null && !debitDocDetails.isEmpty()) {
            try {
                log.info(":::::::::: Total {} OAM Charges found for {} Bill Generation :::::::::: ", debitDocDetails.size(), isp.getName());
                CustChargeOverrideDTO custChargeOverrideDTO = new CustChargeOverrideDTO();
                custChargeOverrideDTO.setCustid(isp.getCustInvoiceRefId());
                custChargeOverrideDTO.setIspFromDate(fromDate);
                custChargeOverrideDTO.setIspToDate(toDate);
                List<CustChargeDetailsPojo> custChargeDetailsPojoList = new ArrayList<>();
                CustChargeDetailsPojo custChargeDetailsPojo = new CustChargeDetailsPojo();
                Charge charge = chargeRepository.findByNameAndChargetype("org_charge_for_mvno", "CUSTOMER_DIRECT");
                custChargeDetailsPojo.setChargeid(charge.getId());
                custChargeDetailsPojo.setBillingCycle(1);
                custChargeDetailsPojoList.add(custChargeDetailsPojo);
                custChargeOverrideDTO.setCustChargeDetailsPojoList(custChargeDetailsPojoList);
                custChargeOverrideDTO.setDebitDocDetailIds(debitDocDetails.stream().map(DebitDocDetailDTO::getDebitDocDetailId).collect(Collectors.toList()));
                createIspInvoice(custChargeOverrideDTO);
                ispBillCount.put(isp.getName(), "ISP bill generated from " + fromDate + " to " + toDate + " for " + isp.getName() + " And Total ISP Charges is : " + debitDocDetails.size());
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

    }

}
