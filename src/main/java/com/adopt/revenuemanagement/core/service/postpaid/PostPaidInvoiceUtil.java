package com.adopt.revenuemanagement.core.service.postpaid;

import com.adopt.revenuemanagement.core.constants.ClientServiceConstant;
import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.controller.invoice.postpaid.FlagDTO;
import com.adopt.revenuemanagement.core.entity.customers.*;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.core.entity.debitdoc.InvoiceDetails;
import com.adopt.revenuemanagement.core.entity.inventory.CustomerInventoryMapping;
import com.adopt.revenuemanagement.core.entity.repository.CustChargeInstallmentRepository;
import com.adopt.revenuemanagement.core.repository.customer.*;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocDetailRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocRepository;
import com.adopt.revenuemanagement.core.repository.inventory.CustomerInventoryMappingRepo;
import com.adopt.revenuemanagement.core.repository.partner.PostpaidPlanChargeRepo;
import com.adopt.revenuemanagement.core.service.ClientServ.repository.ClientServiceRepository;
import com.adopt.revenuemanagement.core.service.common.ChargeInvoiceUtil;
import com.adopt.revenuemanagement.core.service.common.CustomerInventoryUtil;
import com.adopt.revenuemanagement.core.service.common.InvoiceUtil;
import com.adopt.revenuemanagement.core.vasplan.VasPlanCharge;
import com.adopt.revenuemanagement.kafka.KafkaMessageData;
import com.adopt.revenuemanagement.kafka.KafkaMessageSender;
import com.adopt.revenuemanagement.productmanagement.PlanService.domain.Services;
import com.adopt.revenuemanagement.productmanagement.PlanService.repository.ServiceRepository;
import com.adopt.revenuemanagement.productmanagement.Tax.service.TaxService;
import com.adopt.revenuemanagement.rabbitmq.MessageReceiver;
import com.adopt.revenuemanagement.rabbitmq.messages.CustChargeInstallmentsMessage;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import net.bytebuddy.asm.Advice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class PostPaidInvoiceUtil {
    private static final Logger logger = LoggerFactory.getLogger(PostPaidInvoiceUtil.class);
    @Autowired
    PostpaidPlanChargeRepo postpaidPlanChargeRepo;

    @Autowired
    CustPlanMapppingRepository custPlanMapppingRepository;

    @Autowired
    CustomerServiceMapRepository customerServiceMapRepository;

    @Autowired
    CustChargeInstallmentRepository custChargeInstallmentRepository;

    @Autowired
    KafkaMessageSender kafkaMessageSender;

    @Autowired
    private ServiceRepository serviceRepository;
    @Autowired
    private CustomersRepository customersRepository;

    @Autowired
    private CustomerInventoryUtil customerInventoryUtil;

    @Autowired
    private InvoiceUtil invoiceUtil;

    @Autowired
    private ChargeInvoiceUtil chargeInvoiceUtil;

    @Autowired
    private TaxService taxService;
    @Autowired
    private CustomerChargeHistoryRepository customerChargeHistoryRepository;

    @Autowired
    private ClientServiceRepository clientServiceRepository;

    @Autowired
    private PostpaidInvoiceService postpaidInvoiceService;
    @Autowired
    private VasPlanChargeRepository vasPlanChargeRepository;

    @Autowired
    private DebitDocDetailRepository debitDocDetailRepository;

    @Autowired
    private CustomerInventoryMappingRepo customerInventoryMappingRepo;

    @Autowired
    private CustomerDBRRepository customerDBRRepository;

    @Autowired
    private DebitDocRepository debitDocRepository;

    public InvoiceDetails prepareInvoiceDetail(Customers customers, List<CustPlanMappping> custPlanMapppings, List<CustomerChargeHistory> customerChargeHistories,
                                               List<CustChargeDetails> custChargeDetails, List<CustomerServiceMapping> customerServiceMappings, List<Long> custInvIds, String postpaidAdvance, boolean isEarlyBillDate, boolean trailPlanFromToday, boolean trailPlanFromTrailday, boolean cafCustomerApprove, String type, boolean customerSynced , FlagDTO flagDTO, CustomerBillingMessage customerBillingMessage , boolean isCancelAndRegenerate) {
        try {
            logger.debug("Initiated prepareInvoiceDetail process for  customer :  "+ customers.getUsername());
            if(!CollectionUtils.isEmpty(custPlanMapppings)) {
                logger.warn(String.format("In prepareInvoiceDetail isEarlyBillDate: %s, CPR: %s, CCH: %s, CCD: %s, CSM: %s, CIS: %s",isEarlyBillDate
                        ,custPlanMapppings.size(),customerChargeHistories.size(),custChargeDetails.size(),customerServiceMappings.size(),custInvIds.size()));
                DebitDocument debitDocument = new DebitDocument();
                List<DebitDocDetails> debitDocDetailsList = new ArrayList<>();
                Customers parentCustomers = customers;
                for (CustPlanMappping planMappping: custPlanMapppings) {
                    logger.debug("Initiating prepareInvoiceDetail process for  Cust Plan Mapping ID :  "+ planMappping.getId()+ " for customer: " + customers.getUsername());
                    List<Integer>  chargeIdsTemp = postpaidPlanChargeRepo.getChargeListByPlanId(planMappping.getPlanId());
                    if(chargeIdsTemp.size() == 0  && planMappping.getVasId() != null){
                        List<VasPlanCharge> mappings = vasPlanChargeRepository.findByVasPlanId(planMappping.getVasId());
                        logger.debug("********** vas plan charge mapping for customerId is : {} "+ mappings);
                        chargeIdsTemp = mappings.stream()
                                .map(v -> v.getCharge().getId()) // assuming getCharge() returns Charge entity, and getId() gives charge ID
                                .collect(Collectors.toList());

                    }
                    final List<Integer> chargeIds = chargeIdsTemp;

//                    List<CustomerChargeHistory> chargeHistories = customerChargeHistories.stream().filter(custChargeHis -> custChargeHis.getCustPlanMapppingId().equals(planMappping.getId())).collect(Collectors.toList());
                    List<CustomerChargeHistory> chargeHistories = customerChargeHistories.stream().filter(custChargeHis -> chargeIds.contains(custChargeHis.getChargeId())).collect(Collectors.toList());
                    Optional<CustomerServiceMapping> customerServiceMapping = customerServiceMappings.stream().filter(custSerMap -> custSerMap.getId().equals(planMappping.getCustServiceMappingId())).findFirst();
                    //For Bill to Organization
                    if(!customerServiceMapping.isPresent() && planMappping.getCustRefId() != null) {
                        Optional<CustPlanMappping> custPlanMappping = custPlanMapppingRepository.findById(planMappping.getCustRefId());
                        if(custPlanMappping.isPresent()) {
                            customerServiceMapping = customerServiceMapRepository.findById(custPlanMappping.get().getCustServiceMappingId());
                            if(customerServiceMapping.isPresent()) {
                                planMappping.setCustServiceMappingId(customerServiceMapping.get().getId());
                            }
                            Customers refCustomer = custPlanMappping.get().getCustomer();
                            customers.setCreatedById(refCustomer.getCreatedById());
                            customers.setCreatedByName(refCustomer.getCreatedByName());
                            customers.setLastModifiedById(refCustomer.getLastModifiedById());
                            customers.setLastModifiedByName(refCustomer.getLastModifiedByName());
                        }
                    }
                    for (CustomerChargeHistory chargeHistory: chargeHistories) {
                        logger.debug("Initiating prepareInvoiceDetail process for  chargeHistory Mapping ID :  "+ chargeHistory.getId() + " for customer: " + customers.getUsername());
                        DebitDocDetails debitDocDetails = new DebitDocDetails();
                        if(customerServiceMapping.isPresent() && customerServiceMapping.get().getDiscount() != null && chargeHistory.getDiscountExpDate()!=null &&  (chargeHistory.getDiscountExpDate().isAfter(LocalDate.now()) || chargeHistory.getDiscountExpDate().equals(LocalDate.now()))) {
                            debitDocDetails.setDiscountPercentage(customerServiceMapping.get().getDiscount());
                            chargeHistory.setDiscount(customerServiceMapping.get().getDiscount());//used in further calulations in taxcalculation method
                        } else if(cafCustomerApprove && customerServiceMapping.isPresent() && customerServiceMapping.get().getDiscount() != null) {
                            debitDocDetails.setDiscountPercentage(customerServiceMapping.get().getDiscount());
                            chargeHistory.setDiscount(customerServiceMapping.get().getDiscount());//used in further calulations in taxcalculation method
                        } else {
                            debitDocDetails.setDiscountPercentage(0d);
                            chargeHistory.setDiscount(0d);
                        }
                        // For parent-child
                        if(customerServiceMapping.isPresent() && customerServiceMapping.get().getInvoiceType() != null && customerServiceMapping.get().getInvoiceType().equalsIgnoreCase(Constants.CUSTOMER_INVOICE_TYPE.GROUP) && customers.getParentCustomers() != null) {
                            parentCustomers = customers.getParentCustomers();
                        } else {
                            parentCustomers = customers;
                        }
                        // For Addon Discount
                        if (postpaidAdvance != null && (postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.ADDON)  || postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN))){
                            if (flagDTO != null && flagDTO.getDiscount() == false){
                                chargeHistory.setDiscount(0d);
                            }
                        }
                        
                        if(planMappping.getId().equals(chargeHistory.getCustPlanMapppingId())) {
                            logger.info("Initiating     setDebitDocDetails process for  customer :  "+ customers.getUsername());
                            debitDocDetails = setDebitDocDetails(planMappping, chargeHistory, parentCustomers, debitDocDetails, customerServiceMapping.isPresent() ? customerServiceMapping.get() : null ,postpaidAdvance,isEarlyBillDate,trailPlanFromToday,trailPlanFromTrailday,cafCustomerApprove,type, customerSynced, flagDTO,customerBillingMessage);
                            if(debitDocDetails != null){
                                debitDocDetailsList.add(debitDocDetails);
                                debitDocument.setStartdate(debitDocDetails.getStartdate());
                                if (customers.getCusttype().equalsIgnoreCase(CommonConstants.CUST_TYPE_POSTPAID)) {
                                    debitDocument.setEndate(debitDocDetails.getEnddate());
                                    LocalDateTime dueDate = getDueDate(debitDocDetails.getStartdate(),customers.getMvnoId());
                                    debitDocument.setDuedate(dueDate);
                                }else {
                                    debitDocument.setEndate(planMappping.getEndDate());
                                }
                            }
                        }

                    }
                    debitDocument.setCustRefName(planMappping.getCustRefName());
                    if(planMappping.getBillableCustomerId()!=null){
                        debitDocument.setBillableToName(customersRepository.findNameById(planMappping.getBillableCustomerId()));
                    }
                }

                Integer cprId = 0;
                for (CustChargeDetails custChargeDetail : custChargeDetails){
                    CustPlanMappping custPlanMappping = custPlanMapppingRepository.findById(custChargeDetail.getCustPlanMapppingId()).get();
                    DebitDocDetails debitDocDetails = chargeInvoiceUtil.setDebitDocDetailsForCharge(custChargeDetail, custPlanMappping, cafCustomerApprove, customers , isCancelAndRegenerate);
                    if(debitDocDetails != null){
                        debitDocDetailsList.add(debitDocDetails);
                    }
                }
                if (customers.getCusttype().equalsIgnoreCase(CommonConstants.CUST_TYPE_POSTPAID) && !CollectionUtils.isEmpty(debitDocDetailsList)) {
                    LocalDateTime endDate = debitDocDetailsList.stream()
                            .map(DebitDocDetails::getEnddate) // Extract end dates
                            .max(LocalDateTime::compareTo).get();
                    debitDocument.setEndate(endDate);
                    List<DebitDocDetails> debitDocDetails= debitDocDetailsList.stream().filter(i->i.getChargetype().equalsIgnoreCase("ADVANCE")).collect(Collectors.toList());
                    if (debitDocDetails.size()>0){
                        debitDocument.setStartdate(debitDocDetails.get(0).getStartdate());
                    }
                }


                if (!custInvIds.isEmpty()) {
                    List<CustomerInventoryMapping> inventoryMappings = customerInventoryMappingRepo.findAllByIdInAndCustomerId(custInvIds, customers.getId().longValue());
                    inventoryMappings=inventoryMappings.stream().filter(x->x.getIsDeleted()!=null && x.getIsDeleted().equals(false)).collect(Collectors.toList());
                    for(CustomerInventoryMapping inventoryMapping: inventoryMappings) {
                        DebitDocDetails debitDocDetails =customerInventoryUtil.setDebitDocDetailsForInventory(inventoryMapping);
                        if(debitDocDetails != null) {
                            debitDocDetailsList.add(debitDocDetails);
                        }
                    }
                }
                if(!CollectionUtils.isEmpty(debitDocDetailsList)){
                    debitDocument = invoiceUtil.setDebitDocBasicDetails(debitDocument, debitDocDetailsList, parentCustomers, custPlanMapppings.get(0).getId());
                    logger.warn("Invoice Details startDate: "+debitDocument.getStartdate()+" endDate: "+debitDocument.getEndate());
                }
                InvoiceDetails invoiceDetails = new InvoiceDetails(debitDocument, debitDocDetailsList, null);
                return invoiceDetails;
            } else {
                logger.error("No plan available with customer!");
            }
        }catch (Exception ex) {
            ex.printStackTrace();
            logger.error("Error while generate invoice: "+ex.getMessage());
        }
        return null;
    }

    public LocalDateTime getDueDate(LocalDateTime startDate,Integer mvnoId) {
        LocalDateTime duedate = LocalDateTime.now();
        try{
            String fromDate =clientServiceRepository.findValueByNameAndMvnoId(CommonConstants.DUE_DATE_CONSTANTS.DUEDATETYPE,mvnoId);
            if (fromDate==null){
                return duedate;
            } else if (fromDate.equalsIgnoreCase(CommonConstants.DUE_DATE_CONSTANTS.STARTDATE)) {
                String days =clientServiceRepository.findValueByNameAndMvnoId(CommonConstants.DUE_DATE_CONSTANTS.DUEDAYS,mvnoId);
                duedate = startDate.plusDays(Long.parseLong(days));
            } else if (fromDate.equalsIgnoreCase(CommonConstants.DUE_DATE_CONSTANTS.CREATEDDATE)) {
                String days =clientServiceRepository.findValueByNameAndMvnoId(CommonConstants.DUE_DATE_CONSTANTS.DUEDAYS,mvnoId);
                duedate = duedate.plusDays(Long.parseLong(days));
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return duedate;
    }
    public DebitDocDetails setDebitDocDetailsForCustomInvoice(CustPlanMappping planMappping, CustomerChargeHistory chargeHistory, Customers customers, DebitDocDetails debitDocDetails,CustomerServiceMapping customerServiceMapping,String postpaidAdvance,boolean isEarlyBillDate, boolean trailPlanFromToday, boolean trailPlanFromTrailday, boolean cafCustomerApprove, String type, boolean customerSynced , LocalDate customStartDate ,LocalDate customEndDate ) {
        logger.info("Initiated setDebitDocDetails process for  customer :  " + customers.getUsername());
        debitDocDetails.setChargecycle(String.valueOf(chargeHistory.getBillingCycle()));
        debitDocDetails.setChargename(chargeHistory.getChargeName());
        debitDocDetails.setChargeid(chargeHistory.getChargeId());
        debitDocDetails.setChargetype(chargeHistory.getChargeType());
        debitDocDetails.setVasId(planMappping.getVasId());
        debitDocDetails.setCustpackrelid(planMappping.getId());
        if (planMappping.getPlanId() == null) {
            chargeHistory.setDiscount(0.00);
            chargeHistory.setDiscountExpDate(null);
        }
        final double chargeAmount = chargeHistory.getChargeAmount();
        if (trailPlanFromTrailday) {
            customers.setNextBillDate(
                    LocalDate.from(LocalDate.now()
                            .with(TemporalAdjusters.lastDayOfMonth()).plusDays(1)   // move to last day of current month
                            .atTime(23, 59, 59))                         // optional: set end of day time
            );
            chargeHistory.setNextBillDate(LocalDate.from(LocalDate.now()
                    .with(TemporalAdjusters.lastDayOfMonth()).plusDays(1)   // move to last day of current month
                    .atTime(23, 59, 59)));
        }
        CustChargeInstallment installments = custChargeInstallmentRepository.findByCustChargeHistory_Id(chargeHistory.getId());
        if (installments != null) {
            Double installmentAmountPrice = installments.getAmountPerInstallment().doubleValue();
            logger.info("Installment is enabled for custId: " + installments.getCustomerId() +
                    ", amount per installment: " + installmentAmountPrice +
                    ", total installments: " + installments.getTotalInstallments());

            chargeHistory.setChargeAmount(installmentAmountPrice);

            Integer currentInstallmentNo = installments.getInstallmentNo() == -1 ? 0 : installments.getInstallmentNo();
            Integer totalInstallments = installments.getTotalInstallments();

            if (currentInstallmentNo != null && currentInstallmentNo < totalInstallments) {

                LocalDate currentNextInstallmentDate = null;
                LocalDate earlyBillDate = postpaidInvoiceService.getEarlyBillDate(customers, customers.getNextBillDate(), "Installment", false, false);
                if (earlyBillDate != null && currentInstallmentNo == 0) {
                    currentNextInstallmentDate = earlyBillDate;
                    installments.setInstallmentStartDate(LocalDate.now());
                    installments.setNextInstallmentDate(earlyBillDate);
                    installments.setLastInstallmentDate(LocalDate.now());
                } else {
                    currentNextInstallmentDate = installments.getNextInstallmentDate();
                    LocalDate newNextDate = chargeInvoiceUtil.calculateNextInstallmentDate(currentNextInstallmentDate, installments.getInstallmentFrequency());
                    installments.setNextInstallmentDate(newNextDate);
                    installments.setLastInstallmentDate(currentNextInstallmentDate);
                }

                Integer nextInstallmentNo = currentInstallmentNo + 1;
                installments.setInstallmentNo(nextInstallmentNo);

//                if(currentInstallmentNo == 0){
//                    installments.setInstallmentNo(0);
//                    installments.setNextInstallmentDate(currentNextInstallmentDate);
//                }
                if (nextInstallmentNo == installments.getTotalInstallments()) {
                    installments.setNextInstallmentDate(null);
                }
                custChargeInstallmentRepository.updateChargeHistoryInstallmentDatesAndNo(
                        installments.getInstallmentStartDate(),
                        installments.getNextInstallmentDate(),
                        installments.getLastInstallmentDate(),
                        installments.getInstallmentNo(),
                        chargeHistory.getId()
                );

                CustChargeInstallmentsMessage custChargeDetailsMessage = new CustChargeInstallmentsMessage(installments.getInstallmentStartDate(), installments.getNextInstallmentDate(), installments.getLastInstallmentDate(), installments.getInstallmentNo(), chargeHistory.getId());
                kafkaMessageSender.send(new KafkaMessageData(custChargeDetailsMessage, CustChargeInstallmentsMessage.class.getSimpleName()));
                logger.info("******************** kafka call send to CMS : " + custChargeDetailsMessage + " custid : " + chargeHistory.getCustomerId());

                if (currentInstallmentNo == -1 && earlyBillDate != null && !earlyBillDate.equals(LocalDate.now())) {
                    return null;
                } else {
                    logger.info("******************** null earlyBillDate for custId : " + chargeHistory.getCustomerId());
                }

                Integer mvnoId = customersRepository.findMvnoIdById(chargeHistory.getCustomerId());
                String installmentInterest = clientServiceRepository.findValueByNameAndMvnoId(ClientServiceConstant.INSTALLMENT_INTEREST, mvnoId);

                if (installmentInterest != null) {
                    try {
                        BigDecimal interestRate = new BigDecimal(installmentInterest.replace("%", ""))
                                .divide(BigDecimal.valueOf(100));
                        double installmentAmount = installmentAmountPrice * interestRate.doubleValue();
                        debitDocDetails.setInstallmentCharge(interestRate.doubleValue());
                        debitDocDetails.setInstallmentInterest(installmentAmount);
                        logger.info("installmentCharge : " + installmentInterest + " custid : " + chargeHistory.getCustomerId());
                    } catch (NumberFormatException e) {
                        logger.info("Invalid interest format: " + installmentInterest);
                    }
                } else {
                    logger.info("Installment interest is null");
                }
                debitDocDetails.setCurrentInstallmentNo(installments.getInstallmentNo());

            } else {
                logger.info("All installments completed for custId: " + chargeHistory.getCustomerId() + " with cstchargeid :  " + chargeHistory.getId());
                installments.setInstallmentEnabled(false);
            }
        }
        if (planMappping.getCustServiceMappingId() != null) {
            debitDocDetails.setCustServiceId(Long.valueOf(planMappping.getCustServiceMappingId()));
            debitDocDetails.setIcCode(String.valueOf(planMappping.getCustServiceMappingId()));
        } else {
            debitDocDetails.setCustServiceId(null);
            debitDocDetails.setIcCode(null);
        }

        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription(chargeHistory.getCharge_desc());
        debitDocDetails.setProrationtype("F");
//        debitDocDetails.setStartdate(LocalDateTime.now());
//        debitDocDetails.setEnddate(customers.getNextBillDate().atStartOfDay().minusHours(24));
        debitDocDetails.setStartdate(customStartDate.atStartOfDay());
        debitDocDetails.setEnddate(customEndDate.atTime(23, 59, 59));

        if (planMappping.getPlanId() != null) {
            debitDocDetails.setPlanId(String.valueOf(planMappping.getPlanId()));
        }
        boolean discountAlreadyAppliend = false;
        if (customerServiceMapping != null && customerServiceMapping.getDiscountType() != null && customerServiceMapping.getDiscountExpiryDate() != null && planMappping.getPlanId() != null) {
            logger.debug("Checking whether Discount is already applied and is discount expired for :  " + customers.getUsername());
            if (customerServiceMapping.getDiscountType().equalsIgnoreCase(CommonConstants.DISCOUNT_TYPE.RECURRING) && (customerServiceMapping.getDiscountExpiryDate().isAfter(LocalDate.now()) || customerServiceMapping.getDiscountExpiryDate().equals(LocalDate.now()))) {
                discountAlreadyAppliend = true;
            } else if (chargeHistory.getDiscountExpDate() != null && (chargeHistory.getDiscountExpDate().isAfter(LocalDate.now()) || chargeHistory.getDiscountExpDate().equals(LocalDate.now()))) {
                discountAlreadyAppliend = true;
            }

            if (discountAlreadyAppliend && customerServiceMapping.getDiscount() != null && customerServiceMapping.getDiscount() != 0 && planMappping.getPlanId() != null)
                debitDocDetails.setDiscountPercentage(customerServiceMapping.getDiscount());
            if (customerServiceMapping.getDiscount() != null && discountAlreadyAppliend)
                chargeHistory.setDiscount(customerServiceMapping.getDiscount());
            else
                chargeHistory.setDiscount(0d);

            if (discountAlreadyAppliend && customerServiceMapping.getNewDiscount() != null && customerServiceMapping.getNewDiscount() != 0 && planMappping.getPlanId() != null)
                debitDocDetails.setDiscountPercentage(customerServiceMapping.getNewDiscount());
            if (planMappping.getDiscount() != null && discountAlreadyAppliend && customerServiceMapping.getNewDiscount() != null && customerServiceMapping.getNewDiscount() != 0 && planMappping.getPlanId() != null)
                chargeHistory.setDiscount(customerServiceMapping.getNewDiscount());
        }

        // caf approval after plan expire
        if (cafCustomerApprove) {
            LocalDate nextBillDateLocalDate = null;
            if (null != chargeHistory) {
                List<CustomerChargeHistory> minCycle = new ArrayList<>();
                if (chargeHistory.getBillingCycle() != null && chargeHistory.getBillingCycle() >= 1) {
                    nextBillDateLocalDate = LocalDate.now().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday());
                    chargeHistory.setNextBillDate(nextBillDateLocalDate);
                    customers.setNextBillDate(nextBillDateLocalDate);
                } else {
                    nextBillDateLocalDate = customers.getNextBillDate();
                    chargeHistory.setNextBillDate(customers.getNextBillDate());
                }
            }
            LocalDate earlyBillDate = postpaidInvoiceService.getEarlyBillDate(customers, nextBillDateLocalDate, type, trailPlanFromToday, trailPlanFromTrailday);
            customers.setEarlyBilldate(earlyBillDate);
        }
        Optional<Services> services = null;
        if (customerServiceMapping != null) {
            services = serviceRepository.findById(customerServiceMapping.getServiceId());
        }


        if (services != null) {
            debitDocDetails.setServiceId(services.get().getId());
        }
        long planValidityDays = planMappping.getPlanValidityDays();

        long usedDaysValidity = Duration.between(planMappping.getStartDate(), planMappping.getEndDate().plusHours(24)).toDays();
        if (usedDaysValidity == 0L)
            usedDaysValidity = 1L;


        double oldAmount = 0;
        if (customers.getCusttype().equalsIgnoreCase("Postpaid") && customStartDate != null && customEndDate != null) {

            // Total days billed = inclusive of both dates
            long customDays = Duration.between(
                    customStartDate.atStartOfDay(),
                    customEndDate.plusDays(1).atStartOfDay()
            ).toDays();

            long monthDays = customStartDate.lengthOfMonth();

            double baseMonthlyAmount = chargeHistory.getChargeAmount();

            double perDayAmount = baseMonthlyAmount / monthDays;

            double proratedAmount = perDayAmount * customDays;
            oldAmount = chargeHistory.getChargeAmount();
            if(chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.CHARGE_TYPE_ADVANCE)) {
                chargeHistory.setChargeAmount(proratedAmount);
                debitDocDetails.setSubtotal(proratedAmount);
            }
            else{
                debitDocDetails.setSubtotal(chargeHistory.getChargeAmount());
            }
           /**Here this will be saved for multiple month prorated charge this why save old amount**/

            logger.info("CUSTOM PRORATION APPLIED: base=" + baseMonthlyAmount + ", monthDays=" + monthDays + ", customDays=" + customDays + ", perDay=" + perDayAmount + ", total=" + proratedAmount);
        }

        if (chargeHistory.getNextBillDate()!=null && postpaidAdvance != null && !postpaidAdvance.equalsIgnoreCase("Advance")) {
            if(!chargeHistory.getChargeType().equalsIgnoreCase(Constants.CHARGE_TYPE_ADVANCE)) {
                debitDocDetails.setStartdate(chargeHistory.getLastBillDate() != null ? ((customers.getEarlyBillDay()>0 && isEarlyBillDate) ? customers.getNextBillDate().atStartOfDay() : chargeHistory.getLastBillDate().atStartOfDay()) : customers.getCreatedate());
                debitDocDetails.setEnddate((customers.getEarlyBillDay()>0 || postpaidAdvance.equalsIgnoreCase("addon"))? customers.getNextBillDate().atStartOfDay():LocalDateTime.now());
            }
            chargeHistory.setLastBillDate(LocalDate.now());
            if (planMappping.getCustPlanStatus().equalsIgnoreCase("Active") && planMappping.getPlanId() != null) {
                if(chargeHistory.getBillingCycle() != null && chargeHistory.getBillingCycle() == 1 && postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) ) {
                    chargeHistory.setNextBillDate(customers.getNextBillDate());
                }else if (postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.RENEW)) {
                    chargeHistory.setLastBillDate(chargeHistory.getNextBillDate());
                    chargeHistory.setNextBillDate(chargeHistory.getNextBillDate().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday()));
                } else {
                    LocalDate nextBillDate = getNextBilldate(chargeHistory,customers,isEarlyBillDate);
                    chargeHistory.setNextBillDate(nextBillDate);
                }
            }

        }
        if (customerSynced) {
            debitDocDetails.setStartdate(chargeHistory.getCreatedate());
        }

        //debitDocDetails.setSubtotal(chargeHistory.getChargeAmount());
//        chargeHistory.setTaxAmount(0.0);      //Will not work as set 0 will set 0 in all tax
        taxService.calculateTierTax(chargeHistory, chargeHistory.getTaxId());
        debitDocDetails.setTax(chargeHistory.getTaxAmount());
        //double discountedAmount = debitDocDetails.getSubtotal() + debitDocDetails.getTax();
        if (debitDocDetails.getDiscountPercentage() != null && planMappping.getPlanId() != null) {
            //debitDocDetails.setDiscount(calculateDiscount(discountedAmount, debitDocDetails.getDiscountPercentage()));
            if (chargeHistory.getDiscount() != null) //-ve discount should not be in invoice
                debitDocDetails.setDiscount(chargeHistory.getDiscount());
            else
                debitDocDetails.setDiscount(0d);
        } else
            debitDocDetails.setDiscount(0d);

        chargeHistory.setChargeAmount(oldAmount);
        customerChargeHistoryRepository.save(chargeHistory);
        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax() + (debitDocDetails.getInstallmentInterest() != null ? debitDocDetails.getInstallmentInterest() : 0));
        if(type != null && type.equalsIgnoreCase(Constants.INVOICE_TYPE.CREATE_CUSTOMER) && debitDocDetails.getVasId() != null && debitDocDetails.getCurrentInstallmentNo() == null){
            debitDocDetails.setStartdate(LocalDateTime.now());
            debitDocDetails.setEnddate(planMappping.getExpiryDate().minusDays(1));
        }
        logger.debug("Setting Total amount in debitDocDetails with tax for   customer : " + customers.getUsername() + " as :" + (debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax()));
        return debitDocDetails;
    }

    public DebitDocDetails setDebitDocDetails(CustPlanMappping planMappping, CustomerChargeHistory chargeHistory, Customers customers, DebitDocDetails debitDocDetails,CustomerServiceMapping customerServiceMapping,String postpaidAdvance,boolean isEarlyBillDate, boolean trailPlanFromToday, boolean trailPlanFromTrailday, boolean cafCustomerApprove, String type, boolean customerSynced, FlagDTO flagDTO,CustomerBillingMessage customerBillingMessage) {
        logger.info("Initiated setDebitDocDetails process for  customer :  "+ customers.getUsername());
        debitDocDetails.setChargecycle(String.valueOf(chargeHistory.getBillingCycle()));
        debitDocDetails.setChargename(chargeHistory.getChargeName());
        debitDocDetails.setChargeid(chargeHistory.getChargeId());
        debitDocDetails.setChargetype(chargeHistory.getChargeType());
        debitDocDetails.setVasId(planMappping.getVasId());
        debitDocDetails.setCustpackrelid(planMappping.getId());
        if(planMappping.getPlanId() == null){
            chargeHistory.setDiscount(0.00);
            chargeHistory.setDiscountExpDate(null);
        }
        final double chargeAmount = chargeHistory.getChargeAmount();
        if(trailPlanFromTrailday){
            customers.setNextBillDate(
                    LocalDate.from(LocalDate.now()
                            .with(TemporalAdjusters.lastDayOfMonth()).plusDays(1)   // move to last day of current month
                            .atTime(23, 59, 59))                         // optional: set end of day time
            );
            chargeHistory.setNextBillDate(LocalDate.from(LocalDate.now()
                    .with(TemporalAdjusters.lastDayOfMonth()).plusDays(1)   // move to last day of current month
                    .atTime(23, 59, 59)));
        }
        CustChargeInstallment installments = custChargeInstallmentRepository.findByCustChargeHistory_Id(chargeHistory.getId());
        if(installments != null && !customerBillingMessage.isCancelAndRegenerate()){
            Double installmentAmountPrice = installments.getAmountPerInstallment().doubleValue();
            logger.info("Installment is enabled for custId: " + installments.getCustomerId() +
                    ", amount per installment: " + installmentAmountPrice +
                    ", total installments: " + installments.getTotalInstallments());

            chargeHistory.setChargeAmount(installmentAmountPrice);

            Integer currentInstallmentNo = installments.getInstallmentNo() == -1 ? 0 : installments.getInstallmentNo();
            Integer totalInstallments = installments.getTotalInstallments();

            if (currentInstallmentNo != null && currentInstallmentNo < totalInstallments  ) {

                LocalDate currentNextInstallmentDate = null;
                LocalDate earlyBillDate = postpaidInvoiceService.getEarlyBillDate(customers, customers.getNextBillDate(), "Installment" ,false, false);
                if(!type.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) && !type.equalsIgnoreCase(Constants.INVOICE_TYPE.CANCEL_REGENERATE)) {
                    if (earlyBillDate != null && currentInstallmentNo == 0) {
                        currentNextInstallmentDate = earlyBillDate;
                        installments.setInstallmentStartDate(LocalDate.now());
                        installments.setNextInstallmentDate(earlyBillDate);
                        installments.setLastInstallmentDate(LocalDate.now());
                    } else {
                        currentNextInstallmentDate = installments.getNextInstallmentDate();
                        LocalDate newNextDate = chargeInvoiceUtil.calculateNextInstallmentDate(currentNextInstallmentDate, installments.getInstallmentFrequency());
                        installments.setNextInstallmentDate(newNextDate);
                        installments.setLastInstallmentDate(currentNextInstallmentDate);
                    }

                    Integer nextInstallmentNo = currentInstallmentNo + 1;
                    installments.setInstallmentNo(nextInstallmentNo);

//                if(currentInstallmentNo == 0){
//                    installments.setInstallmentNo(0);
//                    installments.setNextInstallmentDate(currentNextInstallmentDate);
//                }
                    if (nextInstallmentNo == installments.getTotalInstallments()) {
                        installments.setNextInstallmentDate(null);
                    }
                    custChargeInstallmentRepository.updateChargeHistoryInstallmentDatesAndNo(
                            installments.getInstallmentStartDate(),
                            installments.getNextInstallmentDate(),
                            installments.getLastInstallmentDate(),
                            installments.getInstallmentNo(),
                            chargeHistory.getId()
                    );

                    CustChargeInstallmentsMessage custChargeDetailsMessage = new CustChargeInstallmentsMessage(installments.getInstallmentStartDate(), installments.getNextInstallmentDate(), installments.getLastInstallmentDate(), installments.getInstallmentNo(), chargeHistory.getId());
                    kafkaMessageSender.send(new KafkaMessageData(custChargeDetailsMessage, CustChargeInstallmentsMessage.class.getSimpleName()));
                    logger.info("******************** kafka call send to CMS : " + custChargeDetailsMessage + " custid : " + chargeHistory.getCustomerId());

                    if (currentInstallmentNo == -1 && earlyBillDate != null && !earlyBillDate.equals(LocalDate.now())) {
                        return null;
                    } else {
                        logger.info("******************** null earlyBillDate for custId : " + chargeHistory.getCustomerId());
                    }

                    Integer mvnoId = customersRepository.findMvnoIdById(chargeHistory.getCustomerId());
                    String installmentInterest = clientServiceRepository.findValueByNameAndMvnoId(ClientServiceConstant.INSTALLMENT_INTEREST, mvnoId);

                    if (installmentInterest != null) {
                        try {
                            BigDecimal interestRate = new BigDecimal(installmentInterest.replace("%", ""))
                                    .divide(BigDecimal.valueOf(100));
                            double installmentAmount = installmentAmountPrice * interestRate.doubleValue();
                            debitDocDetails.setInstallmentCharge(interestRate.doubleValue());
                            debitDocDetails.setInstallmentInterest(installmentAmount);
                            logger.info("installmentCharge : " + installmentInterest + " custid : " + chargeHistory.getCustomerId());
                        } catch (NumberFormatException e) {
                            logger.info("Invalid interest format: " + installmentInterest);
                        }
                    } else {
                        logger.info("Installment interest is null");
                    }
                    debitDocDetails.setCurrentInstallmentNo(installments.getInstallmentNo());
                }else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN)){
                    debitDocDetails.setCurrentInstallmentNo(currentInstallmentNo);
                }

            } else {
                logger.info("All installments completed for custId: " + chargeHistory.getCustomerId() + " with cstchargeid :  " + chargeHistory.getId());
                installments.setInstallmentEnabled(false);
            }
        }else if(installments != null && customerBillingMessage.isCancelAndRegenerate()){
            chargeHistory.setChargeAmount(installments.getAmountPerInstallment().doubleValue());
            debitDocDetails.setEnddate(installments.getNextInstallmentDate().minusDays(1).atStartOfDay());
            debitDocDetails.setStartdate(LocalDateTime.now());
            debitDocDetails.setCurrentInstallmentNo(installments.getInstallmentNo());
        }
        if (planMappping.getCustServiceMappingId() != null) {
            debitDocDetails.setCustServiceId(Long.valueOf(planMappping.getCustServiceMappingId()));
            debitDocDetails.setIcCode(String.valueOf(planMappping.getCustServiceMappingId()));
        } else {
            debitDocDetails.setCustServiceId(null);
            debitDocDetails.setIcCode(null);
        }

        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription(chargeHistory.getCharge_desc());
        debitDocDetails.setProrationtype("F");
        debitDocDetails.setStartdate(LocalDateTime.now());
        debitDocDetails.setEnddate(customers.getNextBillDate().atStartOfDay().minusHours(24));
        if(customerBillingMessage.getType() != null && customerBillingMessage.getType().equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) && installments == null){
            debitDocDetails.setEnddate(planMappping.getExpiryDate().minusDays(1));
        }
        if(planMappping.getPlanId() != null) {
            debitDocDetails.setPlanId(String.valueOf(planMappping.getPlanId()));
        }
        boolean discountAlreadyAppliend = false;
        if(customerServiceMapping != null && customerServiceMapping.getDiscountType() != null && customerServiceMapping.getDiscountExpiryDate() != null && planMappping.getPlanId() != null) {
            logger.debug("Checking whether Discount is already applied and is discount expired for :  "+ customers.getUsername());
            if(customerServiceMapping.getDiscountType().equalsIgnoreCase(CommonConstants.DISCOUNT_TYPE.RECURRING) && (customerServiceMapping.getDiscountExpiryDate().isAfter(LocalDate.now()) || customerServiceMapping.getDiscountExpiryDate().equals(LocalDate.now())) ) {
                discountAlreadyAppliend = true;
            } else if (chargeHistory.getDiscountExpDate()!=null && (chargeHistory.getDiscountExpDate().isAfter(LocalDate.now()) || chargeHistory.getDiscountExpDate().equals(LocalDate.now()))){
                discountAlreadyAppliend = true;
            }

            if(discountAlreadyAppliend && customerServiceMapping.getDiscount()!=null && customerServiceMapping.getDiscount()!=0 && planMappping.getPlanId() != null)
                debitDocDetails.setDiscountPercentage(customerServiceMapping.getDiscount());
            if(customerServiceMapping.getDiscount()!=null && discountAlreadyAppliend )
                chargeHistory.setDiscount(customerServiceMapping.getDiscount());
            else
                chargeHistory.setDiscount(0d);

            if(discountAlreadyAppliend && customerServiceMapping.getNewDiscount()!=null && customerServiceMapping.getNewDiscount()!=0 && planMappping.getPlanId() != null)
                debitDocDetails.setDiscountPercentage(customerServiceMapping.getNewDiscount());
            if(planMappping.getDiscount()!=null && discountAlreadyAppliend && customerServiceMapping.getNewDiscount()!=null && customerServiceMapping.getNewDiscount()!=0 && planMappping.getPlanId() != null)
                chargeHistory.setDiscount(customerServiceMapping.getNewDiscount());

            if (postpaidAdvance != null && (postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.ADDON) || postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN))){
                if (flagDTO != null && flagDTO.getDiscount() == false){
                    chargeHistory.setDiscount(0d);
                    debitDocDetails.setDiscountPercentage(0d);
                }
            }

        }

        // caf approval after plan expire
        if(cafCustomerApprove){
            LocalDate nextBillDateLocalDate = null;
            if (null != chargeHistory) {
                List<CustomerChargeHistory> minCycle = new ArrayList<>();
                if(chargeHistory.getBillingCycle() !=null && chargeHistory.getBillingCycle() >= 1) {
                    nextBillDateLocalDate = LocalDate.now().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday());
                    chargeHistory.setNextBillDate(nextBillDateLocalDate);
                    customers.setNextBillDate(nextBillDateLocalDate);
                } else {
                    nextBillDateLocalDate = customers.getNextBillDate();
                    chargeHistory.setNextBillDate(customers.getNextBillDate());
                }
            }
            LocalDate earlyBillDate = postpaidInvoiceService.getEarlyBillDate(customers, nextBillDateLocalDate, type,trailPlanFromToday, trailPlanFromTrailday);
            customers.setEarlyBilldate(earlyBillDate);
        }
        Optional<Services> services = null;
        if(customerServiceMapping != null) {
            services = serviceRepository.findById(customerServiceMapping.getServiceId());
        }


        if (services != null){
            debitDocDetails.setServiceId(services.get().getId());
        }
        long planValidityDays = planMappping.getPlanValidityDays();

        long usedDaysValidity = Duration.between(planMappping.getStartDate(), planMappping.getEndDate().plusHours(24)).toDays();
        if(usedDaysValidity == 0L)
            usedDaysValidity = 1L;
        if(customers.getCusttype().equalsIgnoreCase("Postpaid") && customers.getId()!=2 && ! customers.getUsername().equalsIgnoreCase("ORGANIZATIONPOS"))
        {
            if(!planMappping.getPurchaseType().equalsIgnoreCase("Volume Booster")  &&  !planMappping.getPurchaseType().equalsIgnoreCase("Bandwidthbooster") && planMappping.getVasId() == null) {

//                LocalDateTime endDate = chargeHistory.getCreatedate().plusMonths(chargeHistory.getBillingCycle());
//                planValidityDays =  Duration.between(chargeHistory.getCreatedate(), endDate).toDays() + 1;
                LocalDate startDate = chargeHistory.getCreatedate().toLocalDate().withDayOfMonth(1);
                LocalDate endDate = chargeHistory.getCreatedate().toLocalDate().plusMonths(chargeHistory.getBillingCycle() - 1).withDayOfMonth(chargeHistory.getCreatedate().toLocalDate().plusMonths(chargeHistory.getBillingCycle() - 1).lengthOfMonth());
                planValidityDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

                if (cafCustomerApprove) {
                    if (chargeHistory.getBillingCycle() != null && chargeHistory.getBillingCycle() > 1) {
                        planValidityDays = ChronoUnit.DAYS.between(LocalDate.now().withDayOfMonth(1), LocalDate.now().plusMonths(chargeHistory.getBillingCycle() - 1).withDayOfMonth(LocalDate.now().plusMonths(chargeHistory.getBillingCycle() - 1).lengthOfMonth())) + 1;
                    } else {
                        planValidityDays = ChronoUnit.DAYS.between(LocalDate.now().withDayOfMonth(1), LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth())) + 1;
                    }
                }


                if (customers.getCusttype().equalsIgnoreCase(Constants.CUSTOMER_TYPE.POSTPAID)) {


                    if (postpaidAdvance != null && postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN)) {
                        if (chargeHistory.getLastBillDate() == null) {
                            usedDaysValidity = Duration.between(chargeHistory.getCreatedate(), chargeHistory.getNextBillDate().atStartOfDay()).plusHours(24).toDays();
                        } else if (chargeHistory.getLastBillDate() != null){ //Issue resolved for change plan postpaid customer with recurring postapid charge
                            usedDaysValidity = Duration.between(chargeHistory.getLastBillDate().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                        }else {
                            usedDaysValidity = planValidityDays;
                        }
                    } else if (postpaidAdvance != null && postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.RENEW)) {
                        usedDaysValidity = planValidityDays;
                    } else {
                        if(chargeHistory.getChargeType().equalsIgnoreCase("ADVANCE")) { // For Advance recurring charge type
                            if ((postpaidAdvance != null && postpaidAdvance.equalsIgnoreCase("Advance"))){//this condition is for prorated calculation for change plan and first time advance charge cust creation
                                LocalDateTime date = LocalDateTime.now();
                                if (chargeHistory.getCreatedate().toLocalDate().equals(LocalDate.now())){
                                    usedDaysValidity = Duration.between(LocalDate.now().atStartOfDay(),chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                                } else if(cafCustomerApprove){
                                    usedDaysValidity = Duration.between(LocalDate.now().atStartOfDay(), customers.getNextBillDate().atStartOfDay()).toDays();
                                } else if (customers.getFirstActivationDate()!=null && customers.getFirstActivationDate().toLocalDate().equals(LocalDate.now())) {
                                    usedDaysValidity = Duration.between(chargeHistory.getLastBillDate().atStartOfDay(), customers.getNextBillDate().atStartOfDay()).toDays();
                                } else if(trailPlanFromToday){
                                    usedDaysValidity = Duration.between(LocalDate.now().atStartOfDay(), customers.getNextBillDate().atStartOfDay()).toDays();
                                } else if(trailPlanFromTrailday){
                                    usedDaysValidity = Duration.between(planMappping.getStartDate().truncatedTo(ChronoUnit.DAYS), customers.getNextBillDate().atStartOfDay()).toDays();
                                } else if (customerSynced) {
                                    usedDaysValidity = Duration.between(chargeHistory.getCreatedate().toLocalDate().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                                }
//                                } else if (chargeHistory.getBillingCycle()==1 && chargeHistory.getLastBillDate().getDayOfMonth() != chargeHistory.getCustomerBillDay()) {
//                                    usedDaysValidity = Duration.between(chargeHistory.getNextBillDate().atStartOfDay(), customers.getNextBillDate().atStartOfDay()).toDays();
//                                }
                                else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) && planMappping.getPlanId() != null){
                                    if (customerBillingMessage.getData().containsKey("oldDebitDocId") && !customerBillingMessage.getData().get("oldDebitDocId").toString().isEmpty()) {
                                        Integer debitdocId = Integer.valueOf(customerBillingMessage.getData().get("oldDebitDocId").toString());
                                        List<Object[]> result = debitDocDetailRepository.findDetailsWithPlanId(debitdocId);
                                    LocalDateTime debitStartDate = null;
                                    LocalDateTime debitEndDate = null;

                                    if (result != null) {
                                        // Database returns Timestamp → cast to LocalDateTime
                                        Object[] row = result.get(0);
                                        if (row[0] != null) {
                                            debitStartDate = ((Timestamp) row[0]).toLocalDateTime();
                                        }
                                        if (row[1] != null) {
                                            debitEndDate = ((Timestamp) row[1]).toLocalDateTime();
                                        }
                                    }
                                        if (debitStartDate != null && debitEndDate != null && debitStartDate.getMonth().equals(LocalDate.now().getMonth())) {
                                            usedDaysValidity = Duration.between(debitStartDate, debitEndDate).toDays()+1;
                                        }
                                        else{
                                            return null;
                                        }

                                    }
                                }

                            } else {
                                usedDaysValidity = planValidityDays;
                            }
                        } else { // For Postpaid recurring charge type
                            if (chargeHistory.getLastBillDate() == null) {  // First Time
                                usedDaysValidity = Duration.between(chargeHistory.getCreatedate(), chargeHistory.getNextBillDate().atStartOfDay()).plusHours(24).toDays();
                            } else if (( postpaidAdvance.equalsIgnoreCase("Advance")) || chargeHistory.getLastBillDate().getDayOfMonth() != chargeHistory.getCustomerBillDay()){//this condition is for prorated calculation for change plan and first time advance charge cust creation
                                usedDaysValidity = Duration.between(chargeHistory.getLastBillDate().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                            } else {
                                usedDaysValidity = planValidityDays;
                            }
                        }


                    }
                }
            }
            logger.debug("UsedDaysValidity for customer :  "+ customers.getUsername() + " is: " + usedDaysValidity);
            if(planMappping.getPurchaseType().equalsIgnoreCase("Volume Booster")  &&  planMappping.getPurchaseType().equalsIgnoreCase("Bandwidthbooster")) {
                planMappping.setIsInvoiceCreated(true);
                logger.debug("Setting  setIsInvoiceCreated flag for customer :  "+ customers.getUsername() + " as: True ");
            }

            LocalDate nextchargeenddate = null;
            if (customers.isBillDayUpdated()) {
                int billDay = customers.getBillday();
                LocalDate today = LocalDate.now();
                if (today.getDayOfMonth() >= billDay) {
                    nextchargeenddate = LocalDate.of(today.getYear(), today.getMonth(), 1)
                            .plusMonths(1)
                            .withDayOfMonth(billDay);
                } else {
                    nextchargeenddate = LocalDate.of(today.getYear(), today.getMonth(), 1)
                            .withDayOfMonth(billDay);
                }
                usedDaysValidity = Duration.between(chargeHistory.getNextBillDate().atStartOfDay(), nextchargeenddate.atStartOfDay()).toDays();
            }

//            if(usedDaysValidity == 0L)
//                    usedDaysValidity = 1L;
            Double chargePrice = chargeHistory.getChargeAmount();
            Double dbr = chargePrice / planValidityDays;
            Double proratCharge = dbr * usedDaysValidity;
            if(trailPlanFromTrailday && !chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.CHARGE_TYPE_NONRECURRING) && !chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.VAS_CHARGE)){
              if(planMappping.getStartDate().getMonthValue() != LocalDateTime.now().getMonthValue()){
                  LocalDate enddate = LocalDate.from(LocalDate.now()
                          .with(TemporalAdjusters.lastDayOfMonth()).plusDays(chargeHistory.getBillingCycle()-1)   // move to last day of current month
                          .atTime(23, 59, 59));

                  proratCharge = calculateProratedCharge(planMappping.getStartDate().toLocalDate(),enddate,chargePrice);
              }

            }
            if (chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.CHARGE_TYPE_NONRECURRING) || chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.VAS_CHARGE) ){
                chargeHistory.setIsFirstChargeApply(true);
                chargeHistory.setChargeAmount(chargePrice);
                logger.debug("Setting ChargeAmount in chargeHistory for customer :  "+ customers.getUsername() + " as: " + chargePrice);
            }else {
                chargeHistory.setChargeAmount(proratCharge);
                logger.debug("Setting ChargeAmount in chargeHistory for customer :  "+ customers.getUsername() + " as: " + proratCharge);
            }
            if (chargeHistory.getNextBillDate()!=null && postpaidAdvance != null && !postpaidAdvance.equalsIgnoreCase("Advance")) {
                if(!chargeHistory.getChargeType().equalsIgnoreCase(Constants.CHARGE_TYPE_ADVANCE)) {
                    debitDocDetails.setStartdate(chargeHistory.getLastBillDate() != null ? ((customers.getEarlyBillDay()>0 && isEarlyBillDate) ? customers.getNextBillDate().atStartOfDay() : chargeHistory.getLastBillDate().atStartOfDay()) : customers.getCreatedate());
                    debitDocDetails.setEnddate((customers.getEarlyBillDay()>0 || postpaidAdvance.equalsIgnoreCase("addon"))? customers.getNextBillDate().atStartOfDay():LocalDateTime.now());
                }
                chargeHistory.setLastBillDate(LocalDate.now());
                if (planMappping.getCustPlanStatus().equalsIgnoreCase("Active") && planMappping.getPlanId() != null) {
                    if(chargeHistory.getBillingCycle() != null && chargeHistory.getBillingCycle() == 1 && postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) ) {
                        chargeHistory.setNextBillDate(customers.getNextBillDate());
                    }else if (postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.RENEW)) {
                        chargeHistory.setLastBillDate(chargeHistory.getNextBillDate());
                        chargeHistory.setNextBillDate(chargeHistory.getNextBillDate().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday()));
                    } else {
                        LocalDate nextBillDate = getNextBilldate(chargeHistory,customers,isEarlyBillDate);
                        chargeHistory.setNextBillDate(nextBillDate);
                    }
                }

            }

            if(chargeHistory.getDiscount()!=null && chargeHistory.getDiscount()!=0 && planMappping.getPlanId() != null){
                chargeHistory.setDiscountExpDate(customerServiceMapping.getDiscountExpiryDate());
            }
            if(customerServiceMapping != null) {
                if (chargeHistory.getDiscount() != null && chargeHistory.getBillingCycle() != null && customerServiceMapping.getDiscountType() != null && customerServiceMapping.getDiscountType().equalsIgnoreCase("Recurring") && customerServiceMapping.getDiscountExpiryDate() != null && planMappping.getPlanId() != null) {
                    LocalDate nextDiscountdate = LocalDate.now().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday());
                    if (customerServiceMapping.getDiscountExpiryDate().isAfter(nextDiscountdate) || customerServiceMapping.getDiscountExpiryDate().isEqual(nextDiscountdate)) {
                        chargeHistory.setDiscountExpDate(customerServiceMapping.getDiscountExpiryDate());
                    }
                }
            }

            if(customers.getCusttype().equals(Constants.CUSTOMER_TYPE.POSTPAID)) {
                if(chargeHistory.getChargeType().equalsIgnoreCase(Constants.CHARGE_TYPE_ADVANCE)) {
                    if (chargeHistory.getBillingCycle()!=null && chargeHistory.getCustomerBillDay()!=null) {
                        LocalDate endDate = chargeHistory.getNextBillDate();
                        if (customers.isBillDayUpdated()) {
                            int billDay = customers.getBillday();
                            LocalDate today = LocalDate.now();
                            if (today.getDayOfMonth() >= billDay) {
                                endDate = LocalDate.of(today.getYear(), today.getMonth(), 1)
                                        .plusMonths(1)
                                        .withDayOfMonth(billDay);
                            } else {
                                endDate = LocalDate.of(today.getYear(), today.getMonth(), 1)
                                        .withDayOfMonth(billDay);
                            }
                            logger.info("****************** bill_day_updated true for custid : {} " + customers.getId() + " and bill_day_updated : {} " + endDate);
                            customersRepository.resetBillDayUpdatedFlagByCustId(customers.getId());
                        }
                        debitDocDetails.setEnddate(endDate.atStartOfDay().minusDays(1));
                        if(trailPlanFromToday || cafCustomerApprove){
                            debitDocDetails.setStartdate(LocalDateTime.now());
                        }else if(trailPlanFromTrailday){
                            debitDocDetails.setStartdate(planMappping.getStartDate());
                        } else {
                            debitDocDetails.setStartdate(chargeHistory.getLastBillDate()!=null ? ((customers.getEarlyBillDay()>0 && isEarlyBillDate) ? customers.getNextBillDate().atStartOfDay() : chargeHistory.getLastBillDate().atStartOfDay()) : LocalDateTime.now());
                        }
                    }
                } else if (chargeHistory.getChargeType() != null && chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.VAS_CHARGE) && installments != null) {
                    if(installments.getNextInstallmentDate() != null){
                        debitDocDetails.setEnddate(installments.getNextInstallmentDate().minusDays(1).atStartOfDay());
                    }else if(customers.getNextBillDate() != null){
                        debitDocDetails.setEnddate(customers.getNextBillDate().minusDays(1).atStartOfDay());
                    }
                }
            }

        }

        if(customerSynced) {
            debitDocDetails.setStartdate(chargeHistory.getCreatedate());
        }

        if(customers.getCusttype().equalsIgnoreCase("Prepaid") && customers.getId()!=1 && ! customers.getUsername().equalsIgnoreCase("ORGANIZATIONPRE") ) {
            //amount calculations
            if (planValidityDays > usedDaysValidity && planValidityDays != usedDaysValidity) {
                Double chargePrice = chargeHistory.getChargeAmount();
                Double dbr = chargePrice / planValidityDays;
                Double proratCharge = dbr * usedDaysValidity;
                chargeHistory.setChargeAmount(proratCharge);
                logger.debug("Setting ChargeAmount in chargeHistory for customer :  "+ customers.getUsername() + " as: " + proratCharge);
            }
        }

        debitDocDetails.setSubtotal(chargeHistory.getChargeAmount());
//        chargeHistory.setTaxAmount(0.0);      //Will not work as set 0 will set 0 in all tax
        taxService.calculateTierTax(chargeHistory,chargeHistory.getTaxId());
        debitDocDetails.setTax(chargeHistory.getTaxAmount());
        //double discountedAmount = debitDocDetails.getSubtotal() + debitDocDetails.getTax();
        if(debitDocDetails.getDiscountPercentage() != null && planMappping.getPlanId() != null) {
            //debitDocDetails.setDiscount(calculateDiscount(discountedAmount, debitDocDetails.getDiscountPercentage()));
            if(chargeHistory.getDiscount()!=null) //-ve discount should not be in invoice
                debitDocDetails.setDiscount(chargeHistory.getDiscount());
            else
                debitDocDetails.setDiscount(0d);
        }
        else
            debitDocDetails.setDiscount(0d);


        chargeHistory.setChargeAmount(chargeAmount);
        customerChargeHistoryRepository.save(chargeHistory);
        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax() + (debitDocDetails.getInstallmentInterest() != null ? debitDocDetails.getInstallmentInterest() : 0));
        logger.debug("Setting Total amount in debitDocDetails with tax for   customer : "+ customers.getUsername() + " as :" + (debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax()));
        debitDocDetails = setDebitDocDetailForProperInvoice(debitDocDetails , type  ,planMappping, chargeHistory,customerBillingMessage);
        return debitDocDetails;
    }

//
//    private LocalDate getNextBilldate(CustomerChargeHistory chargeHistory, Customers customers, boolean isEarlyBillDate) {
//        try{
//            LocalDate nextBilldate = LocalDate.now();
//            if (isEarlyBillDate){
//                nextBilldate = customers.getNextBillDate().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday());
//            }else {
//                nextBilldate = nextBilldate.plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday());
//            }
//            return  nextBilldate;
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }

    public LocalDate calculateNextBillDate(LocalDate lastBillDate,
                                            int billingCycle,
                                            int billDay) {

        YearMonth baseMonth = YearMonth.from(lastBillDate);

        // detect rollover (1st caused by 30/31 not existing)
        boolean isRollover = lastBillDate.getDayOfMonth() == 1 && billDay > 1;

        // Only move month if not a rollover
        if (!isRollover) {
            baseMonth = baseMonth.plusMonths(billingCycle);
        }

        int lastDay = baseMonth.lengthOfMonth();

        // Normal bill day exists
        if (billDay <= lastDay) {
            return baseMonth.atDay(billDay);
        }

        // Bill day missing → move to 1st of next month
        return baseMonth.plusMonths(1).atDay(1);
    }

    private LocalDate getNextBilldate(CustomerChargeHistory chargeHistory,
                                      Customers customers,
                                      boolean isEarlyBillDate) {

        LocalDate baseDate;

        if (isEarlyBillDate && customers.getNextBillDate() != null) {
            baseDate = customers.getNextBillDate();   // real previous bill
        } else if (customers.getNextBillDate() != null) {
            baseDate = customers.getNextBillDate();   // always use stored date
        } else {
            baseDate = LocalDate.now();
        }

        return calculateNextBillDate(
                baseDate,
                chargeHistory.getBillingCycle(),
                customers.getBillday()
        );
    }

    public double calculateProratedCharge(LocalDate start, LocalDate end, double totalAmount) {
        double totalCharge = 0.0;

        // Track current start for iteration
        LocalDate currentStart = start;

        while (!currentStart.isAfter(end)) {
            YearMonth currentMonth = YearMonth.from(currentStart);
            LocalDate monthEnd = currentMonth.atEndOfMonth();

            // limit to end date if this is the final partial month
            LocalDate currentEnd = monthEnd.isAfter(end) ? end : monthEnd;

            // total days in this month
            int daysInMonth = currentMonth.lengthOfMonth();

            // days being billed this month (inclusive)
            long activeDays = ChronoUnit.DAYS.between(currentStart, currentEnd) + 1;

            // per-day charge for this month
            double perDayCharge = totalAmount / daysInMonth;

            // add this segment’s prorated amount
            double segmentCharge = perDayCharge * activeDays;
            totalCharge += segmentCharge;

            System.out.printf("Month: %s | Days billed: %d/%d | Per-day: %.2f | Segment: %.2f%n",
                    currentMonth, activeDays, daysInMonth, perDayCharge, segmentCharge);

            // move start to next day after current segment
            currentStart = currentEnd.plusDays(1);
        }

        return totalCharge;
    }
    /**New function for the debitdoc added for set enddate for vas **/
    public DebitDocDetails setDebitDocDetailForProperInvoice(DebitDocDetails debitDocDetails,String type,CustPlanMappping newPlanMapping,CustomerChargeHistory chargeHistory,CustomerBillingMessage customerBillingMessage){
        Double price = chargeHistory.getChargeAmount();
        if((type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) || type.equalsIgnoreCase(Constants.INVOICE_TYPE.CREATE_CUSTOMER)) && debitDocDetails.getVasId() != null && debitDocDetails.getCurrentInstallmentNo() == null){
            debitDocDetails.setStartdate(LocalDateTime.now());
            debitDocDetails.setEnddate(newPlanMapping.getExpiryDate().minusDays(1));
        }
        else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) && debitDocDetails.getPlanId() != null && debitDocDetails.getEnddate().getMonth().equals(LocalDateTime.now().getMonth())){
            if (customerBillingMessage.getData().containsKey("oldDebitDocId") && !customerBillingMessage.getData().get("oldDebitDocId").toString().isEmpty()) {
                Integer debitdocId = Integer.valueOf(customerBillingMessage.getData().get("oldDebitDocId").toString());
                List<Object[]> result = debitDocDetailRepository.findDetailsWithPlanId(debitdocId);


                if (result != null) {
                    LocalDateTime debitStartDate = null;
                    LocalDateTime debitEndDate = null;

                    // Database returns Timestamp → cast to LocalDateTime
                    for (int i =0;i<result.size()-1;i++) {
                        Object[] row = result.get(i);
                        Integer chargeId = row[2] != null ? ((Number) row[2]).intValue() : null;
                        Double subtotal  = row[3] != null ? ((Number) row[3]).doubleValue() : 0.0;
                        Double tax       = row[4] != null ? ((Number) row[4]).doubleValue() : 0.0;
                        Double discount  = row[5] != null ? ((Number) row[5]).doubleValue() : 0.0;
                        if(chargeId == null || !chargeId.equals(debitDocDetails.getChargeid())){
                            continue;
                        }
                        if (row[0] != null) {
                            debitStartDate = ((Timestamp) row[0]).toLocalDateTime();
                        }
                        if (row[1] != null) {
                            debitEndDate = ((Timestamp) row[1]).toLocalDateTime();
                        }
                        if (debitStartDate != null && debitEndDate != null) {
                            debitDocDetails.setStartdate(debitStartDate);
                            debitDocDetails.setEnddate(debitEndDate);
                        }
                        if(!subtotal.equals(0.00)){
                            debitDocDetails.setSubtotal(subtotal);
                        }
                        if(!tax.equals(0.00)){
                            debitDocDetails.setTax(tax);
                        }
                        debitDocDetails.setDiscount(discount);
                    }

                }

            }


        }
        else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADDON) ||type.equalsIgnoreCase(Constants.INVOICE_TYPE.CANCEL_REGENERATE ) && debitDocDetails.getCurrentInstallmentNo() == null){
            if(!chargeHistory.getChargeType().equalsIgnoreCase("NON_RECURRING") ){
                debitDocDetails.setEnddate(newPlanMapping.getExpiryDate().minusDays(1));
            }else {
                debitDocDetails.setEnddate(newPlanMapping.getExpiryDate());
            }
        }
        else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) && debitDocDetails.getVasId() != null){

            if (debitDocDetails.getCustpackrelid() != null){
                if (custChargeInstallmentRepository.existsActiveInstallment(debitDocDetails.getCustpackrelid()) == 0) {
                    debitDocDetails.setEnddate(newPlanMapping.getExpiryDate().minusDays(1));
                }
            }
        }
        return debitDocDetails;
    }

    @Transactional
    public void cancelDbrAfterChangePlan(Integer custId) {
        LocalDate changePlanDate = LocalDate.now();
        List<Integer> cancelledInvoiceIds = debitDocRepository.findCancelledInvoiceIds(custId);

        if (cancelledInvoiceIds == null || cancelledInvoiceIds.isEmpty()) {
            return;
        }
        List<Long> longList = cancelledInvoiceIds.stream().map(Integer::longValue).collect(Collectors.toList());
        List<CustomerDBR> dbrsToCancel = customerDBRRepository.findDBRsForCancellation(custId.longValue(), changePlanDate, longList);

        if (dbrsToCancel == null || dbrsToCancel.isEmpty()) {
            return;
        }

        for (CustomerDBR dbr : dbrsToCancel) {
            dbr.setStatus("Cancelled");
        }
        customerDBRRepository.saveAll(dbrsToCancel);
    }
//    public void updateRenewalIdForChangePlan(Customers customers, CustomerBillingMessage billingMessage) {
//        if (customers == null || billingMessage == null) {
//            return;
//        }
//        List<CustPlanMappping> custPlanMappings = customers.getPlanMappingList();
//        if (custPlanMappings == null || custPlanMappings.isEmpty()) {
//            return;
//        }
//        List<CustPlanMappping> activePlans = custPlanMappings.stream()
//                .filter(Objects::nonNull)
//                .filter(p -> Boolean.FALSE.equals(p.getIsinvoicestop()))
//                .filter(p -> p.getCustPlanStatus() == null ||
//                        !p.getCustPlanStatus().equalsIgnoreCase("STOP"))
//                .collect(Collectors.toList());
//        if (activePlans.isEmpty()) {
//            return;
//        }
//        Integer debitDocId = billingMessage.getOldDebitDocumentId() != null ? billingMessage.getOldDebitDocumentId() : Integer.valueOf(String.valueOf(billingMessage.getData().get(CustomerBillingMessage.oldDebitDocId)));
//        Integer renewalId = billingMessage.getRenewalId() != null ? billingMessage.getRenewalId() : Integer.valueOf(String.valueOf(billingMessage.getData().get(CustomerBillingMessage.RENEWAL_ID)));
//        String type = billingMessage.getType();
//
//        if (debitDocId == null || renewalId == null || type == null) {
//            return;
//        }
//        DebitDocument debitDocument = debitDocRepository.findById(debitDocId).orElse(null);
//        List<DebitDocDetails> debitDocDetailsList = debitDocDetailRepository.findAllByDebitdocumentid(debitDocId);
//        if (debitDocument == null || debitDocDetailsList == null || debitDocDetailsList.isEmpty()) {
//            return;
//        }
//        Set<Integer> debitCprIds = debitDocDetailsList.stream().map(DebitDocDetails::getCustpackrelid).filter(Objects::nonNull).collect(Collectors.toSet());
//            activePlans.forEach(plan -> {
//                Integer planCprId = plan.getId();
//                if (planCprId != null && debitCprIds.contains(planCprId)) {
//                    plan.setRenewalId(renewalId);
//                }
//            });
//        custPlanMapppingRepository.saveAll(activePlans);
//    }


    public void updateRenewalIdForChangePlan(Customers customers, CustomerBillingMessage billingMessage) {

        if (customers == null || billingMessage == null) return;

        List<CustPlanMappping> custPlanMappings = customers.getPlanMappingList();
        if (custPlanMappings == null || custPlanMappings.isEmpty()) return;
        List<CustPlanMappping> activePlans = custPlanMappings.stream().filter(Objects::nonNull).filter(p -> Boolean.FALSE.equals(p.getIsinvoicestop())).filter(p -> p.getCustPlanStatus() == null || !p.getCustPlanStatus().equalsIgnoreCase("STOP")).collect(Collectors.toList());

        if (activePlans.isEmpty()) return;
        Integer renewalId = billingMessage.getRenewalId() != null ? billingMessage.getRenewalId() : (billingMessage.getData() != null && billingMessage.getData().get(CustomerBillingMessage.RENEWAL_ID) != null ? Integer.valueOf(String.valueOf(billingMessage.getData().get(CustomerBillingMessage.RENEWAL_ID))) : null);

        if (renewalId == null) return;
        List<Integer> oldCprIds = billingMessage.getFlagDTO() != null ? billingMessage.getFlagDTO().getOldCustPlanMappingIds() : null;

        if (oldCprIds == null || oldCprIds.isEmpty()) return;
        List<Integer> debitDocIds = custPlanMappings.stream().filter(p -> oldCprIds.contains(p.getId())).map(CustPlanMappping::getDebitdocid).filter(Objects::nonNull).map(Long::intValue).distinct().collect(Collectors.toList());

        if (debitDocIds.isEmpty()) return;
        List<DebitDocDetails> debitDocDetailsList = debitDocDetailRepository.findByDebitdocumentidIn(debitDocIds);

        if (debitDocDetailsList == null || debitDocDetailsList.isEmpty()) return;
        Set<Integer> finalCprIds = debitDocDetailsList.stream().map(DebitDocDetails::getCustpackrelid).filter(Objects::nonNull).collect(Collectors.toSet());

        if (finalCprIds.isEmpty()) return;
        activePlans.forEach(plan -> {
            if (plan.getId() != null && finalCprIds.contains(plan.getId())) {
                plan.setRenewalId(renewalId);
            }
        });
        custPlanMapppingRepository.saveAll(activePlans);
    }
}
