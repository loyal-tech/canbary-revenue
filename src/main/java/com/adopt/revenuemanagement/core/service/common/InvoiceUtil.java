package com.adopt.revenuemanagement.core.service.common;

import com.adopt.revenuemanagement.core.constants.ClientServiceConstant;
import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.dto.invoice.CreditDebitDataPojo;
import com.adopt.revenuemanagement.core.dto.invoice.CreditDebitMappingPojo;
import com.adopt.revenuemanagement.core.dto.invoice.OnlineInvoicePaymentDTO;
import com.adopt.revenuemanagement.core.dto.invoice.RecordPaymentPojo;
import com.adopt.revenuemanagement.core.entity.customers.*;
import com.adopt.revenuemanagement.core.entity.debitdoc.*;
import com.adopt.revenuemanagement.core.entity.inventory.CustomerInventoryMapping;
import com.adopt.revenuemanagement.core.entity.invoice.Invoice;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDebitDocMapping;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDocument;
import com.adopt.revenuemanagement.core.entity.repository.CustChargeInstallmentRepository;
import com.adopt.revenuemanagement.core.nepaliCalendarUtils.model.EnglishDateDTO;
import com.adopt.revenuemanagement.core.nepaliCalendarUtils.model.NepaliDateDTO;

import com.adopt.revenuemanagement.core.repository.customer.CustomerChargeHistoryRepository;
import com.adopt.revenuemanagement.core.repository.customer.CustomerServiceMapRepository;
import com.adopt.revenuemanagement.core.repository.customer.CustomersRepository;
import com.adopt.revenuemanagement.core.repository.customer.VasPlanChargeRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocDetailRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocRepository;
import com.adopt.revenuemanagement.core.repository.debit.TrialDebitDocRepository;
import com.adopt.revenuemanagement.core.repository.debit.TrialDebitDocumentDetailRepository;
import com.adopt.revenuemanagement.core.repository.inventory.CustomerInventoryMappingRepo;
import com.adopt.revenuemanagement.core.repository.ledger.CreditDebtMappingRepository;
import com.adopt.revenuemanagement.core.repository.ledger.CreditDocRepository;
import com.adopt.revenuemanagement.core.repository.partner.PostpaidPlanChargeRepo;
import com.adopt.revenuemanagement.core.service.ClientServ.repository.ClientServiceRepository;
import com.adopt.revenuemanagement.core.service.ledger.CreditDocService;
import com.adopt.revenuemanagement.core.service.postpaid.PostPaidInvoiceUtil;
import com.adopt.revenuemanagement.core.service.postpaid.PostpaidInvoiceService;
import com.adopt.revenuemanagement.core.service.prepaid.PrepaidInvoiceService;
import com.adopt.revenuemanagement.core.util.ApplicationContextUtils;
import com.adopt.revenuemanagement.core.util.CurrencyUtil;
import com.adopt.revenuemanagement.core.vasplan.VasPlanCharge;
import com.adopt.revenuemanagement.kafka.KafkaMessageData;
import com.adopt.revenuemanagement.kafka.KafkaMessageSender;
import com.adopt.revenuemanagement.productmanagement.Charge.domain.Charge;
import com.adopt.revenuemanagement.productmanagement.Plan.domain.PostpaidPlan;
import com.adopt.revenuemanagement.productmanagement.Plan.repository.PostpaidPlanRepo;
import com.adopt.revenuemanagement.core.nepaliCalendarUtils.service.DateConverterService;
import com.adopt.revenuemanagement.productmanagement.PlanService.domain.Services;
import com.adopt.revenuemanagement.productmanagement.PlanService.repository.ServiceRepository;
import com.adopt.revenuemanagement.productmanagement.Tax.service.TaxService;
import com.adopt.revenuemanagement.rabbitmq.messages.CustChargeInstallmentsMessage;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import com.adopt.revenuemanagement.utils.CommonUtils;
import com.ibm.icu.text.RuleBasedNumberFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.xml.bind.DatatypeConverterInterface;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class InvoiceUtil {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceUtil.class);

    @Value("${project.currency: Rs.}")
    private String curr;

    @Value("${project.currency.cent: Rs.}")
    private String centCurr;

    @Autowired
    private DebitDocRepository debitDocRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private CustPlanMapppingRepository custPlanMapppingRepository;

    @Autowired
    private CustomerServiceMapRepository customerServiceMapRepository;
    @Autowired
    private PostpaidPlanChargeRepo postpaidPlanChargeRepo;

    @Autowired
    private ChargeInvoiceUtil chargeInvoiceUtil;

    @Autowired
    private CustomersRepository customersRepository;

    @Autowired
    private NumberSequenceUtil numberSequenceUtil;

    @Autowired
    private CustomerInventoryUtil customerInventoryUtil;

    @Autowired
    private CustomerInventoryMappingRepo customerInventoryMappingRepo;

    @Autowired
    private DateConverterService dateConverterService;

    @Autowired
    private PostpaidPlanRepo postpaidPlanRepo;

    @Autowired
    private CustomerChargeHistoryRepository customerChargeHistoryRepository;

    @Autowired
    private PostPaidInvoiceUtil postPaidInvoiceUtil;
    @Autowired
    TaxService taxService;

    @Autowired
    private CreditDocService creditDocService;

    @Autowired
    private CreditDocRepository creditDocRepository;

    @Autowired
    private CreditDebtMappingRepository creditDebtMappingRepository;

    @Autowired
    private DebitDocDetailRepository debitDocDetailRepository;

    @Autowired
    private TrialDebitDocRepository trialDebitDocRepository;

    @Autowired
    private CustChargeInstallmentRepository custChargeInstallmentRepository;

    @Autowired
    private KafkaMessageSender kafkaMessageSender;

    @Autowired
    private ClientServiceRepository clientServiceRepository;

    @Autowired
    private PostpaidInvoiceService postpaidInvoiceService;

    @Autowired
    private TrialDebitDocumentDetailRepository trialDebitDocumentDetailRepository;

    @Autowired
    private VasPlanChargeRepository vasPlanChargeRepository;

    public InvoiceDetails   prepareInvoiceDetail(Customers customers, List<CustPlanMappping> custPlanMapppings, List<CustomerChargeHistory> customerChargeHistories,
                                                  List<CustChargeDetails> custChargeDetails, List<CustomerServiceMapping> customerServiceMappings,List<Long> custInvIds,String postpaidAdvance ,boolean isCancelAndRegenerate) {
        try {
            logger.debug("Initiated prepareInvoiceDetail process for  customer :  "+ customers.getUsername());
            if(!CollectionUtils.isEmpty(custPlanMapppings)) {
                DebitDocument debitDocument = new DebitDocument();
                List<DebitDocDetails> debitDocDetailsList = new ArrayList<>();
                Customers parentCustomers = customers;
                for (CustPlanMappping planMappping: custPlanMapppings) {
                    logger.debug("Initiating prepareInvoiceDetail process for  Cust Plan Mapping ID :  "+ planMappping.getId()+ " for customer: " + customers.getUsername());
                    List<Integer> chargeIds = postpaidPlanChargeRepo.getChargeListByPlanId(planMappping.getPlanId());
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
                        Boolean flag =false;
                         for (CustomerServiceMapping customerServiceMapping1 :customerServiceMappings) {
                             flag = getDiscountFlag(customerServiceMapping1);
                             if (flag){
                                 logger.debug("Checking Discount flag  for  CustomerServiceMapping  ID :  "+ customerServiceMapping1.getId() + " for customer: " + customers.getUsername());
                                 if (CommonConstants.DISCOUNT_TYPE.RECURRING.equals(customerServiceMapping.get().getDiscountType()) && customerServiceMapping.get().getDiscount() != 0.0  && customerServiceMapping.get().getNewDiscountExpiryDate() != null && (customerServiceMapping.get().getNewDiscountExpiryDate().isAfter(LocalDate.now()) || customerServiceMapping.get().getNewDiscountExpiryDate().equals(LocalDate.now()))) {
                                     debitDocDetails.setDiscountPercentage(customerServiceMapping.get().getDiscount());
                                     logger.debug("Setting RECURRING Discount of "+customerServiceMapping.get().getDiscount()+" for  CustomerServiceMapping  ID :  "+ customerServiceMapping1.getId() + " for customer: " + customers.getUsername());
                                     chargeHistory.setDiscount(customerServiceMapping.get().getDiscount());;//used in further calulations in taxcalculation method
                                 }else if(CommonConstants.DISCOUNT_TYPE.ONE_TIME.equals(customerServiceMapping.get().getDiscountType()) && customerServiceMapping.get().getNewDiscountExpiryDate() == null) {
                                     debitDocDetails.setDiscountPercentage(customerServiceMapping.get().getDiscount());
                                     logger.debug("Setting ONE_TIME Discount of "+customerServiceMapping.get().getDiscount()+" for  CustomerServiceMapping  ID :  "+ customerServiceMapping1.getId() + " for customer: " + customers.getUsername());
                                     chargeHistory.setDiscount(customerServiceMapping.get().getDiscount());
                                 }else {
                                     debitDocDetails.setDiscountPercentage(0d);
                                     chargeHistory.setDiscount(0d);
                                 }
                             }
                         }
                        // For parent-child
                        if(customerServiceMapping.get().getInvoiceType() != null && customerServiceMapping.get().getInvoiceType().equalsIgnoreCase(Constants.CUSTOMER_INVOICE_TYPE.GROUP) && customers.getParentCustomers() != null) {
                            parentCustomers = customers.getParentCustomers();
                        } else {
                            parentCustomers = customers;
                        }
                        if(planMappping.getId().equals(chargeHistory.getCustPlanMapppingId())) {
                            logger.info("Initiating     setDebitDocDetails process for  customer :  "+ customers.getUsername());
                            debitDocDetails = setDebitDocDetails(planMappping, chargeHistory, parentCustomers, debitDocDetails, customerServiceMapping.get(),postpaidAdvance);
                            debitDocDetailsList.add(debitDocDetails);
                        }
                        debitDocument.setStartdate(debitDocDetails.getStartdate());
                        if (customers.getCusttype().equalsIgnoreCase(CommonConstants.CUST_TYPE_POSTPAID)) {
                            debitDocument.setEndate(debitDocDetails.getEnddate());
                        }else {
                            debitDocument.setEndate(planMappping.getEndDate());
                        }
                    }
                    debitDocument.setCustRefName(planMappping.getCustRefName());
                    if(planMappping.getBillableCustomerId()!=null){
                        debitDocument.setBillableToName(customersRepository.findNameById(planMappping.getBillableCustomerId()));
                    }else{
                        debitDocument.setBillableToName(planMappping.getCustomer().getUsername());
                    }
                }

                Integer cprId = 0;
                for (CustChargeDetails custChargeDetail : custChargeDetails){
                    CustPlanMappping custPlanMappping = custPlanMapppingRepository.findById(custChargeDetail.getCustPlanMapppingId()).get();
                    DebitDocDetails debitDocDetails = chargeInvoiceUtil.setDebitDocDetailsForCharge(custChargeDetail, custPlanMappping, false, customers , isCancelAndRegenerate);
                    debitDocDetailsList.add(debitDocDetails);
                }
                if (!CollectionUtils.isEmpty(debitDocDetailsList)) {
                    debitDocument.setEndate(debitDocDetailsList.stream()
                            .map(DebitDocDetails::getEnddate) // Extract end dates
                            .max(LocalDateTime::compareTo).get());
//                    List<DebitDocDetails> debitDocDetails= debitDocDetailsList.stream().filter(i->i.getChargetype().equalsIgnoreCase("ADVANCE")).collect(Collectors.toList());
//                    if (debitDocDetails.size()>0){
//                        debitDocument.setStartdate(debitDocDetails.get(0).getStartdate());
//                    }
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
                if(!CollectionUtils.isEmpty(debitDocDetailsList))
                    debitDocument = setDebitDocBasicDetails(debitDocument, debitDocDetailsList, parentCustomers, custPlanMapppings.get(custPlanMapppings.size() - 1).getId());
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

    public DebitDocDetails setDebitDocDetails(CustPlanMappping planMappping, CustomerChargeHistory chargeHistory, Customers customers, DebitDocDetails debitDocDetails,CustomerServiceMapping customerServiceMapping,String postpaidAdvance) {
        logger.info("Initiated setDebitDocDetails process for  customer :  "+ customers.getUsername());
        debitDocDetails.setChargecycle(String.valueOf(chargeHistory.getBillingCycle()));
        debitDocDetails.setChargename(chargeHistory.getChargeName());
        debitDocDetails.setChargeid(chargeHistory.getChargeId());
        debitDocDetails.setChargetype(chargeHistory.getChargeType());
        debitDocDetails.setCustServiceId(Long.valueOf(planMappping.getCustServiceMappingId()));
        debitDocDetails.setIcCode(String.valueOf(planMappping.getCustServiceMappingId()));
        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription(chargeHistory.getCharge_desc());
        debitDocDetails.setProrationtype("F");
        debitDocDetails.setStartdate(LocalDateTime.now());
        debitDocDetails.setEnddate(planMappping.getExpiryDate());
        debitDocDetails.setPlanId(String.valueOf(planMappping.getPlanId()));
        boolean discountAlreadyAppliend = false;
        if(customerServiceMapping.getDiscountType() != null && customerServiceMapping.getDiscountExpiryDate() != null) {
            logger.debug("Checking whether Discount is already applied and is discount expired for :  "+ customers.getUsername());

            if(customerServiceMapping.getDiscountType().equalsIgnoreCase(CommonConstants.DISCOUNT_TYPE.RECURRING) && (customerServiceMapping.getDiscountExpiryDate().isAfter(LocalDate.now()) || customerServiceMapping.getDiscountExpiryDate().equals(LocalDate.now()))) {
                discountAlreadyAppliend = true;
            } else if (chargeHistory.getDiscountExpDate()!=null && (chargeHistory.getDiscountExpDate().isAfter(LocalDate.now()) || chargeHistory.getDiscountExpDate().equals(LocalDate.now()))){
                discountAlreadyAppliend = true;
            }

            if(discountAlreadyAppliend && customerServiceMapping.getDiscount()!=null && customerServiceMapping.getDiscount()!=0)
                debitDocDetails.setDiscountPercentage(customerServiceMapping.getDiscount());
            if(customerServiceMapping.getDiscount()!=null && discountAlreadyAppliend )
                chargeHistory.setDiscount(customerServiceMapping.getDiscount());
            else
                chargeHistory.setDiscount(0d);

            if(discountAlreadyAppliend && customerServiceMapping.getNewDiscount()!=null && customerServiceMapping.getNewDiscount()!=0)
                debitDocDetails.setDiscountPercentage(customerServiceMapping.getNewDiscount());
            if(planMappping.getDiscount()!=null && discountAlreadyAppliend && customerServiceMapping.getNewDiscount()!=null && customerServiceMapping.getNewDiscount()!=0)
                chargeHistory.setDiscount(customerServiceMapping.getNewDiscount());
        }

        Optional<Services> services = serviceRepository.findById(customerServiceMapping.getServiceId());
        if (services.isPresent()){
            debitDocDetails.setServiceId(services.get().getId());
        }
        long planValidityDays = planMappping.getPlanValidityDays();

        long usedDaysValidity = Duration.between(planMappping.getStartDate(), planMappping.getEndDate().plusHours(24)).toDays();
        if(usedDaysValidity == 0L)
            usedDaysValidity = 1L;
        double chargeAmount = chargeHistory.getChargeAmount();


        if(customers.getCusttype().equalsIgnoreCase("Prepaid") && customers.getId()!=1 && ! customers.getUsername().equalsIgnoreCase("ORGANIZATIONPRE") ) {
            //amount calculations
            if (planValidityDays > usedDaysValidity && planValidityDays != usedDaysValidity) {
                Double chargePrice = chargeHistory.getChargeAmount();
                Double dbr = chargePrice / planValidityDays;
                Double proratCharge = dbr * usedDaysValidity;
                chargeHistory.setChargeAmount(proratCharge);
                logger.debug("Charge amount based on plan Validity days is  :  " +proratCharge + " for customer:  "+ customers.getUsername());
            }
            if(postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.RENEW)){
                debitDocDetails.setStartdate(planMappping.getStartDate());
            }
            if(postpaidAdvance!=null && (postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) || postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.RENEW))){
                List<CustPlanMappping> custPlanMapppings = custPlanMapppingRepository.findAllByGraceDaysAndCustomerId(customers.getId());
                logger.info("Charge amount calculation for change plan and renew   for customer:  "+ customers.getUsername());
                if (custPlanMapppings.size()>0){
                    Double chargePrice = chargeHistory.getChargeAmount();
                    Double dbr = chargePrice / planValidityDays;
                    Integer graceDays = 0;
                    for (CustPlanMappping custPlanMappping : custPlanMapppings){
                        Long daysBetween = 0l;
                        logger.info("Charge amount calculation for change plan and renew  plan if there was Promise_to_pay used  for customer:  "+ customers.getUsername());
                        if(custPlanMappping.getPromise_to_pay_enddate().isBefore(LocalDateTime.now()) && postpaidAdvance.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN)){
                            daysBetween = ChronoUnit.DAYS.between(custPlanMappping.getPromise_to_pay_startdate(), LocalDateTime.now());
                        }else {
                            daysBetween = ChronoUnit.DAYS.between(custPlanMappping.getPromise_to_pay_startdate(), custPlanMappping.getPromise_to_pay_enddate());
                        }
                        graceDays += daysBetween.intValue();
                    }
                    Double proratCharge = chargePrice+(dbr*graceDays);
                    chargeHistory.setChargeAmount(proratCharge);
                    logger.debug("Charge amount based on plan Validity days is  :  " +proratCharge + " for customer:  "+ customers.getUsername());
                    custPlanMapppings = custPlanMapppings.stream().peek(i->i.setGraceDays(0)).collect(Collectors.toList());
                    custPlanMapppingRepository.saveAll(custPlanMapppings);
                }

            }
        }

        debitDocDetails.setSubtotal(chargeHistory.getChargeAmount());
//        chargeHistory.setTaxAmount(0.0);      //Will not work as set 0 will set 0 in all tax
        logger.info("Initiating calculateTierTax process for  customer :  "+ customers.getUsername());
        taxService.calculateTierTax(chargeHistory,chargeHistory.getTaxId());
//        CustomerServiceMapping customerServiceMapping = customerServiceMapRepository.findById(serviceMappingId).orElse(null);
        if (customerServiceMapping != null) {
            if ( customerServiceMapping.getNewDiscountType()!= null && customerServiceMapping.getNewDiscountType().equalsIgnoreCase(CommonConstants.DISCOUNT_TYPE.ONE_TIME)) {
                logger.info("Setting new discount expiry date in customerServiceMapping for customer : "+ customers.getUsername() );
                customerServiceMapping.setNewDiscountExpiryDate(LocalDate.now().minusDays(1));
               customerServiceMapRepository.save(customerServiceMapping);
            }
        }

        debitDocDetails.setTax(chargeHistory.getTaxAmount());
        //double discountedAmount = debitDocDetails.getSubtotal() + debitDocDetails.getTax();
        if(debitDocDetails.getDiscountPercentage() != null) {
            //debitDocDetails.setDiscount(calculateDiscount(discountedAmount, debitDocDetails.getDiscountPercentage()));
            if(chargeHistory.getDiscount()!=null) //-ve discount should not be in invoice
                debitDocDetails.setDiscount(chargeHistory.getDiscount());
            else
                debitDocDetails.setDiscount(0d);
        }
        else
            debitDocDetails.setDiscount(0d);
        chargeHistory.setChargeAmount(chargeAmount);
        logger.debug("Setting final charge amount in Charge History without tax for  customer : "+ customers.getUsername() + " as :" + chargeAmount);
        customerChargeHistoryRepository.save(chargeHistory);
        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax());
        logger.debug("Setting Total amount in debitDocDetails with tax for   customer : "+ customers.getUsername() + " as :" + (debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax()));

        return debitDocDetails;
    }

    public DebitDocument setDebitDocBasicDetails(DebitDocument debitDocument, List<DebitDocDetails> debitDocDetailsList, Customers customers, Integer cprId) {
       // double totalCharge = debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getSubtotal).sum();
        double totalCharge = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getSubtotal).sum() * 10000) / 10000.0;
        double totalTax = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getTax).sum() * 10000) / 10000.0;
        double totalDiscount = (double) Math.round(debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getDiscount).sum() * 10000) / 10000.0;
        double totalInstallmentCharge = (double) Math.round(debitDocDetailsList.stream().mapToDouble(d -> d.getInstallmentCharge() != null ? d.getInstallmentCharge() : 0.0).sum() * 10000) / 10000.0;
        double total =(double) Math.round( debitDocDetailsList.stream().mapToDouble(DebitDocDetails::getTotalamount).sum() * 10000) / 10000.0;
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
        debitDocument.setCustpackrelid(cprId);
        debitDocument.setIsDelete(false);
        debitDocument.setBuId(customers.getBuId());
        Boolean isLco = false;
        if(customers.getLcoId() != null)
            isLco = true;
        //debitDocument.setDocnumber(numberSequenceUtil.getInvoiceNumber(isLco, customers.getPartner(), customers.getMvnoId()));
        debitDocument.setDocnumber("");
        debitDocument.setUsedByThread(false);
        debitDocument.setLcoId(customers.getLcoId());
        debitDocument.setPendingAmt(debitDocument.getTotalamount());
        debitDocument.setTotaldue(debitDocument.getTotalamount());
        debitDocument.setCreatedate(LocalDateTime.now());
        if (customers.getCreatedById()!=null) {
            debitDocument.setCreatedById(customers.getCreatedById());
            debitDocument.setNextStaff(customers.getCreatedById());
        }else {
            debitDocument.setCreatedById(1);
        }
        debitDocument.setUpdatedate(LocalDateTime.now());
        if (customers.getLastModifiedByName()!=null) {
            debitDocument.setLastModifiedByName(customers.getLastModifiedByName());
            debitDocument.setCreatedByName(customers.getCreatedByName());
            debitDocument.setLastModifiedById(customers.getLastModifiedById());
        }else{
            debitDocument.setLastModifiedByName("admin");
            debitDocument.setCreatedByName("admin");
            debitDocument.setLastModifiedById(1);

        }
        if(customers.getLastBillDate() != null)
            debitDocument.setFirstbill("N");
        else
            debitDocument.setFirstbill("Y");
        debitDocument.setPaymentStatus(Constants.INVOICE_PAYMENT_STATUS.UNPAID.status());
        if(!debitDocDetailsList.isEmpty() && debitDocDetailsList.get(0).getChargetype().equalsIgnoreCase("CUSTOMER_DIRECT")) {
            debitDocument.setIsDirectChargeInvoice(true);
        }else {
            debitDocument.setIsDirectChargeInvoice(false);
        }
        debitDocument.setStaffid(customers.getCreatedById());
        debitDocument.setPromiseToPayHoldDays("0");
        debitDocument.setIsPromiseToPayInOldCPR(false);
        debitDocument.setStatus("pending");
        debitDocument.setIsCNEnable(false);
       // debitDocument.setLocalbilldate(debitDocument.getBilldate().getDayOfMonth() + " " + debitDocument.getBilldate().getMonth().name() + " " + debitDocument.getBilldate().getYear());
        if(debitDocument.getStartdate() == null)
            debitDocument.setStartdate(LocalDateTime.now());
        debitDocument.setLocalstartdate(debitDocument.getStartdate().getDayOfMonth() + " " + debitDocument.getStartdate().getMonth().name() + " " + debitDocument.getStartdate().getYear());
        if(debitDocument.getEndate() == null)
            debitDocument.setEndate(LocalDateTime.now());
        if(customers.getMvnoId()!=1) {
            LocalDateTime dueDate = postPaidInvoiceUtil.getDueDate(debitDocument.getStartdate(), customers.getMvnoId());
            debitDocument.setDuedate(dueDate);
        }
        debitDocument.setLocalenddate(debitDocument.getEndate().getDayOfMonth() + " " + debitDocument.getEndate().getMonth().name() + " " + debitDocument.getEndate().getYear());
        if(customers.getCurrency() != null){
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

        return debitDocument;
    }

    public static String convertToAmount(Double value, String curr, String centCurr) {
//        double amount =  Math.floor(value);
//        double cents = value - amount;
//        double centsAsInt = Math.round(100 * cents);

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
        switch(currCode) {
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


    public String getInvoiceNo(){
        String currinvoiceNo = "";
        String newInvoiceNo = "";
        try {
            Resource resource = null;
            LocalDate current_date = LocalDate.now();
            int current_Year = current_date.getYear();
            try {
                synchronized (this) {
                    currinvoiceNo = debitDocRepository.getInvoiceNo();
                }
            }
            catch (Exception e){
                logger.error("Payment Function not found ");
            }

            StringBuilder sb = new StringBuilder();
            sb.append(current_Year);
            sb.append("-");
            if(currinvoiceNo != null) {
                while (sb.length() < 12 - currinvoiceNo.length()) {
                    sb.append('0');
                }
                sb.append(currinvoiceNo);
                newInvoiceNo = sb.toString();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return newInvoiceNo;
    }



    public String getInvoiceNoForTrial() {
        String currinvoiceNo=null;
        String newInvoiceNo=null;
        try {
            Resource resource = null;
            LocalDate current_date = LocalDate.now();
            int current_Year = current_date.getYear();

            try{
                synchronized (this) {
                    currinvoiceNo = debitDocRepository.getInvoiceNoForTrial();
                }
            } catch (Exception e) {
                logger.error("Payment Function not found ");
            }
            StringBuilder sb = new StringBuilder();
            sb.append(current_Year);
            sb.append("-");
            while (sb.length() < 12 - currinvoiceNo.length()) {
                sb.append('0');
            }
            sb.append(currinvoiceNo);
            newInvoiceNo=sb.toString();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        newInvoiceNo = "TRIAL-"+newInvoiceNo;
        return newInvoiceNo;
    }


    public double calculateDiscount(double amount, double disPer) {
        if(disPer == 0 || disPer < 0)
            return 0;

        double s=100-disPer;
        return  amount - (s*amount)/100;
    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (double) tmp / factor;
    }

    /**
     Create XML for invoice
     * @param invoice
     * @return
     */
    public String createXML(Invoice invoice) {
        JAXBContext jaxbContext;
        StringWriter sw = new StringWriter();
        try {
            //logger.debug("[InvoiceUtil]:Invoice Data is " + invoice);
            jaxbContext = JAXBContext.newInstance(Invoice.class);
            Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
            jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            jaxbMarshaller.marshal(invoice, sw);
        } catch (JAXBException e) {
            e.printStackTrace();
        }
        return sw.toString();
    }



    public TrialDebitDocument setDebitDocBasicDetails(TrialDebitDocument debitDocument, List<TrialDebitDocumentDetail> debitDocDetailsList, Customers customers, Integer cprId) {
        double totalCharge = debitDocDetailsList.stream().mapToDouble(TrialDebitDocumentDetail::getSubtotal).sum();
        double totalTax = debitDocDetailsList.stream().mapToDouble(TrialDebitDocumentDetail::getTax).sum();
        double totalDiscount = debitDocDetailsList.stream().filter(detail -> detail.getDiscount() != null).mapToDouble(TrialDebitDocumentDetail::getDiscount).sum();
        double totalInstallmentCharge = (double) Math.round(debitDocDetailsList.stream().mapToDouble(d -> d.getInstallmentCharge() != null ? d.getInstallmentCharge() : 0.0).sum() * 10000) / 10000.0;
        double total = debitDocDetailsList.stream().mapToDouble(TrialDebitDocumentDetail::getTotalamount).sum();
        double installmentAmount = totalCharge * totalInstallmentCharge;
        debitDocument.setTrialDebitDocumentDetails(debitDocDetailsList);
        debitDocument.setSubtotal(totalCharge);
        debitDocument.setTax(totalTax);
        debitDocument.setInstallmentInterest(installmentAmount);
        debitDocument.setTotalamount(total);
        debitDocument.setDiscount(totalDiscount);
        debitDocument.setBilldate(LocalDateTime.now());
        debitDocument.setCustomer(customers);
        debitDocument.setBillrunstatus(Constants.INVOICE_STATUS.GENERATED.status());
//            debitDocument.setBillrunid(); TODO: need to understand
        debitDocument.setBillableToName(customers.getFullName());//TODO: Need to check
        debitDocument.setCustpackrelid(cprId);
//            debitDocument.setDebitDocumentTAXRels(); TODO: need to add
        debitDocument.setIsDelete(false);
        Boolean isLco = false;
        if(customers.getLcoId() != null)
            isLco = true;
        debitDocument.setDocnumber(numberSequenceUtil.getInvoiceNumberForTrial(isLco, customers.getPartner(), customers.getMvnoId()));
        debitDocument.setTotaldue(debitDocument.getTotalamount());
        debitDocument.setCreatedate(LocalDateTime.now());
        debitDocument.setLastModifiedByName(customers.getLastModifiedByName());
        debitDocument.setCreatedByName(customers.getCreatedByName());
         if(debitDocument.getStartdate() == null)
            debitDocument.setStartdate(LocalDateTime.now());
        if(debitDocument.getEndate() == null)
            debitDocument.setEndate(LocalDateTime.now());
        if(customers.getCurrency() != null){
            String centCurrDynamic = getSubunitName(customers.getCurrency());
            debitDocument.setAmountinwords(convertToAmount(debitDocument.getTotalamount(), customers.getCurrency(), centCurrDynamic) + " Only");
            debitDocument.setDueinwords(convertToAmount(debitDocument.getTotaldue(), customers.getCurrency(), centCurrDynamic) + " Only");
        } else {
            debitDocument.setAmountinwords(convertToAmount(debitDocument.getTotalamount(), curr, centCurr) + " Only");
            debitDocument.setDueinwords(convertToAmount(debitDocument.getTotaldue(), curr, centCurr) + " Only");
        }
        debitDocument.setPreviousbalance(0.0);
        debitDocument.setLatepaymentfee(0.0);
        debitDocument.setCurrentpayment(0.0);
        debitDocument.setCurrentdebit(0.0);
        debitDocument.setPaymentStatus(Constants.INVOICE_PAYMENT_STATUS.UNPAID.status());
        if (customers.getCusttype().equalsIgnoreCase(CommonConstants.CUST_TYPE_POSTPAID) && !CollectionUtils.isEmpty(debitDocDetailsList)) {
            LocalDateTime endDate = debitDocDetailsList.stream()
                    .map(TrialDebitDocumentDetail::getEnddate) // Extract end dates
                    .max(LocalDateTime::compareTo).get();
            debitDocument.setEndate(endDate);
            List<TrialDebitDocumentDetail> debitDocDetails= debitDocDetailsList.stream().filter(i->i.getChargetype().equalsIgnoreCase("ADVANCE")).collect(Collectors.toList());
            if (debitDocDetails.size()>0){
                debitDocument.setStartdate(debitDocDetails.get(0).getStartdate());
            }
        }
        return debitDocument;
    }

    public TrialDebitDocumentDetail setDebitDocDetails(CustPlanMappping planMappping, CustomerChargeHistory chargeHistory, Customers customers, TrialDebitDocumentDetail debitDocDetails,String postpaidAdvance, boolean customerSynced,CustomerBillingMessage customerBillingMessage,String type) {
        logger.debug("Initiated setDebitDocDetails process for  PlanMappind Id: "+planMappping.getId() +" and chargeHistory Mapping ID :  "+ chargeHistory.getId() + " for customer: " + customers.getUsername());
        debitDocDetails.setChargecycle(String.valueOf(chargeHistory.getBillingCycle()));
        debitDocDetails.setChargename(chargeHistory.getChargeName());
        debitDocDetails.setChargeid(chargeHistory.getChargeId());
        debitDocDetails.setChargetype(chargeHistory.getChargeType());
        debitDocDetails.setCustpackrelid(planMappping.getId());
        final double chargeAmount = chargeHistory.getChargeAmount();
        CustChargeInstallment installments = custChargeInstallmentRepository.findByCustChargeHistory_Id(chargeHistory.getId());
        if(installments != null){
            Double installmentAmountPrice = installments.getAmountPerInstallment().doubleValue();
            logger.info("Installment is enabled for custId: " + installments.getCustomerId() +
                    ", amount per installment: " + installmentAmountPrice +
                    ", total installments: " + installments.getTotalInstallments());

            chargeHistory.setChargeAmount(installmentAmountPrice);

            Integer currentInstallmentNo = installments.getInstallmentNo();
            Integer totalInstallments = installments.getTotalInstallments();

            if (currentInstallmentNo != null && currentInstallmentNo < totalInstallments) {
                LocalDate currentNextInstallmentDate = null;
                LocalDate earlyBillDate = postpaidInvoiceService.getEarlyBillDate(customers, customers.getNextBillDate(), "Installment", false, false);
                if(!type.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) && !type.equalsIgnoreCase(Constants.INVOICE_TYPE.CANCEL_REGENERATE)) {
                    if (earlyBillDate != null && currentInstallmentNo == -1) {
                        currentNextInstallmentDate = earlyBillDate;
                        installments.setInstallmentStartDate(LocalDate.now());
                        installments.setLastInstallmentDate(LocalDate.now());
                    } else {
                        currentNextInstallmentDate = installments.getNextInstallmentDate();
                    }
                    String frequency = installments.getInstallmentFrequency();

                    LocalDate newNextDate = chargeInvoiceUtil.calculateNextInstallmentDate(currentNextInstallmentDate, frequency);

                    Integer nextInstallmentNo = currentInstallmentNo + 1;
                    installments.setInstallmentNo(nextInstallmentNo);
//                installments.setLastInstallmentDate(currentNextInstallmentDate);
                    installments.setNextInstallmentDate(newNextDate);
                    if (currentInstallmentNo == -1) {
                        installments.setInstallmentNo(0);
                        installments.setNextInstallmentDate(currentNextInstallmentDate);
                    }
                    if (nextInstallmentNo == installments.getTotalInstallments()) {
                        installments.setNextInstallmentDate(null);
                    }
                    currentInstallmentNo = installments.getInstallmentNo() == -1 ? 0 : installments.getInstallmentNo();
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
                }

            } else {
                logger.info("All installments completed for custId: " + chargeHistory.getCustomerId() + " with cstchargeid :  " + chargeHistory.getId());
                installments.setInstallmentEnabled(false);
            }
        }
        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription(chargeHistory.getCharge_desc());
        debitDocDetails.setPlanId(planMappping.getPlanId());
        if (chargeHistory.getBillingCycle()!=null && chargeHistory.getCustomerBillDay()!=null && type != null && !(type.equalsIgnoreCase(Constants.INVOICE_TYPE.IS_CAF_CUSTOMER) || type.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) || type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK))) {
            LocalDate nextBillDate = LocalDate.now().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(Integer.parseInt(chargeHistory.getCustomerBillDay().toString()));
            LocalDate endDate = nextBillDate.minusDays(1);
            debitDocDetails.setEnddate(endDate.atStartOfDay());
        }else if (type != null && (type.equalsIgnoreCase(Constants.INVOICE_TYPE.IS_CAF_CUSTOMER) || type.equalsIgnoreCase((Constants.INVOICE_TYPE.CHANGE_PLAN) ) || (type.equalsIgnoreCase((Constants.INVOICE_TYPE.ADD_SERVICE_PACK)) && installments == null))){
            debitDocDetails.setEnddate(planMappping.getExpiryDate());
        }else {
            debitDocDetails.setEnddate(customers.getNextBillDate().atStartOfDay().minusHours(24));
        }
        debitDocDetails.setProrationtype("F");
        debitDocDetails.setStartdate(LocalDateTime.now());
        double discount=0.0;
        if(planMappping.getDiscount() != null)
            discount=planMappping.getDiscount();
        debitDocDetails.setDiscount(discount);
        long planValidityDays = planMappping.getPlanValidityDays();

        if (customers.getCusttype().equalsIgnoreCase(Constants.CUSTOMER_TYPE.POSTPAID)){
            if(chargeHistory.getBillingCycle() != null) {
                LocalDate startDate = chargeHistory.getCreatedate().toLocalDate().withDayOfMonth(1);
                LocalDate endDate = chargeHistory.getCreatedate().toLocalDate().plusMonths(chargeHistory.getBillingCycle() - 1).withDayOfMonth(chargeHistory.getCreatedate().toLocalDate().plusMonths(chargeHistory.getBillingCycle() - 1).lengthOfMonth());
                planValidityDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            }
        }
        long usedDaysValidity = Duration.between(planMappping.getStartDate(), planMappping.getEndDate().plusHours(24)).toDays();
        if(usedDaysValidity == 0L)
            usedDaysValidity = 1L;
        //amount calculations
        if(customers.getCusttype().equalsIgnoreCase("Postpaid") && customers.getId()!=2 && ! customers.getUsername().equalsIgnoreCase("ORGANIZATIONPOS"))
        {
            logger.debug("Calculating UsedValidity days for customer: " + customers.getUsername());
            if(planMappping.getPurchaseType().equalsIgnoreCase("Volume Booster")  ||  planMappping.getPurchaseType().equalsIgnoreCase("Bandwidthbooster"))
                planMappping.setIsInvoiceCreated(true);

            if (customers.getCusttype().equalsIgnoreCase(Constants.CUSTOMER_TYPE.POSTPAID) && planMappping.getPlanId() != null) {


                if (postpaidAdvance != null && postpaidAdvance.equalsIgnoreCase("Change_Plan")) {
                    if (chargeHistory.getLastBillDate() == null) {
                        usedDaysValidity = Duration.between(chargeHistory.getCreatedate(), chargeHistory.getNextBillDate().atStartOfDay()).plusHours(24).toDays();
                    }
//                    else if (chargeHistory.getLastBillDate() != null && chargeHistory.getNextBillDate() != null){ //Issue resolved for change plan postpaid customer with recurring postapid charge
//                        usedDaysValidity = Duration.between(chargeHistory.getLastBillDate().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
//                    }
                    else {
                        usedDaysValidity = planValidityDays;
                    }
                } else {
                    if(!chargeHistory.getChargeType().equalsIgnoreCase("VAS_CHARGE")) {
                        if (chargeHistory.getChargeType().equalsIgnoreCase("ADVANCE")) { // For Advance recurring charge type
                            if ((postpaidAdvance.equalsIgnoreCase("Advance"))) {//this condition is for prorated calculation for change plan and first time advance charge cust creation
                                if (chargeHistory.getCreatedate().toLocalDate().equals(LocalDate.now()) && type != null && !type.equalsIgnoreCase(Constants.INVOICE_TYPE.IS_CAF_CUSTOMER) && installments != null) {
                                    usedDaysValidity = Duration.between(LocalDate.now().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                                } else if (customerSynced) {
                                    usedDaysValidity = Duration.between(chargeHistory.getCreatedate().toLocalDate().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                                }else if(type != null && ( type.equalsIgnoreCase(Constants.INVOICE_TYPE.IS_CAF_CUSTOMER) || type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) )){
                                    usedDaysValidity = planValidityDays;
                                }
                                else if (chargeHistory.getBillingCycle() == 1 && chargeHistory.getLastBillDate().getDayOfMonth() != chargeHistory.getCustomerBillDay()) {
                                    usedDaysValidity = Duration.between(chargeHistory.getNextBillDate().atStartOfDay(), customers.getNextBillDate().atStartOfDay()).toDays();
                                }

                                else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) && planMappping.getPlanId() != null){
                                    if (customerBillingMessage.getData().containsKey("oldDebitDocId") && !customerBillingMessage.getData().get("oldDebitDocId").toString().isEmpty()) {
                                        Integer debitdocId = Integer.valueOf(customerBillingMessage.getData().get("oldDebitDocId").toString());
                                        List<Object[]> result = trialDebitDocumentDetailRepository.findDetailsWithPlanId(debitdocId);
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
                            } else if ((postpaidAdvance.equalsIgnoreCase("Advance")) || chargeHistory.getLastBillDate().getDayOfMonth() != chargeHistory.getCustomerBillDay()) {//this condition is for prorated calculation for change plan and first time advance charge cust creation
                                usedDaysValidity = Duration.between(chargeHistory.getLastBillDate().atStartOfDay(), chargeHistory.getNextBillDate().atStartOfDay()).toDays();
                            } else {
                                usedDaysValidity = planValidityDays;
                            }
                        }
                    }


                }
            }
            logger.debug("UsedValiditys days for customer: " + customers.getUsername() + " is :" + usedDaysValidity + " days");
            if(usedDaysValidity == 0L)
                usedDaysValidity = 1L;
            Double chargePrice = chargeHistory.getChargeAmount();
            Double dbr = chargePrice / planValidityDays;
            Double proratCharge = dbr * usedDaysValidity;
            if (chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.CHARGE_TYPE_NONRECURRING) || chargeHistory.getChargeType().equalsIgnoreCase(CommonConstants.VAS_CHARGE)){
                chargeHistory.setIsFirstChargeApply(true);
                chargeHistory.setChargeAmount(chargePrice);
                logger.debug("Setting ChargeAmount in chargeHistory for customer :  "+ customers.getUsername() + " as: " + chargePrice);
            }else {
                chargeHistory.setChargeAmount(proratCharge);
                logger.debug("Setting ChargeAmount in chargeHistory for customer :  "+ customers.getUsername() + " as: " + proratCharge);
            }
            if (chargeHistory.getNextBillDate()!=null) {
                chargeHistory.setLastBillDate(LocalDate.now());
                chargeHistory.setNextBillDate(LocalDate.now().plusMonths(chargeHistory.getBillingCycle()).withDayOfMonth(customers.getBillday()));
            }

        }

        if(customers.getCusttype().equalsIgnoreCase("Prepaid") && customers.getId()!=1 && ! customers.getUsername().equalsIgnoreCase("ORGANIZATIONPRE") ) {
            //amount calculations
            if (planValidityDays > usedDaysValidity && planValidityDays != usedDaysValidity) {
                logger.info("[" + this.getClass().getName() + "] proration Required for greater than Actual Validity : ");
                Double chargePrice = chargeHistory.getChargeAmount();
                Double dbr = chargePrice / planValidityDays;
                Double proratCharge = dbr * usedDaysValidity;
                chargeHistory.setChargeAmount(proratCharge);
            }
        }

        if(customerSynced) {
            debitDocDetails.setStartdate(chargeHistory.getCreatedate());
        }
        logger.debug("Setting Subtotal in debitDocDetails for customer :  "+ customers.getUsername() + " as: " + chargeHistory.getChargeAmount());
        debitDocDetails.setSubtotal(chargeHistory.getChargeAmount());
        taxService.calculateTierTax(chargeHistory,chargeHistory.getTaxId());
        debitDocDetails.setDiscount(chargeHistory.getDiscount());
        debitDocDetails.setTax(chargeHistory.getTaxAmount());
        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax() + (debitDocDetails.getInstallmentInterest() != null ? debitDocDetails.getInstallmentInterest() : 0));
        logger.debug("Setting Totalamount in debitDocDetails for customer :  "+ customers.getUsername() + " as: " + (debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax()));
        chargeHistory.setDiscount(discount);
        chargeHistory.setChargeAmount(chargeAmount);
        setDebitDocDetailForProperInvoice(debitDocDetails, type, planMappping, chargeHistory,  customerBillingMessage);
        return debitDocDetails;
    }


    /**
     prepare for caf invoice details
     * @Author Vikas
     * @param prepareInvoiceDetailCaf
     * @param TrialInvoiceDetails
     *
     */
    public TrialInvoiceDetails   prepareInvoiceDetailCaf(Customers customers, List<CustPlanMappping> custPlanMapppings, List<CustomerChargeHistory> customerChargeHistories,
                                                 List<CustChargeDetails> custChargeDetails, List<CustomerServiceMapping> customerServiceMappings,String postpaidAdvance, boolean customerSynced,CustomerBillingMessage customerBillingMessage , String type) {
        try {
            logger.debug("Initiated prepareInvoiceDetailCaf  for Trial invoice of Customer : " + customers.getUsername());
            if(!CollectionUtils.isEmpty(custPlanMapppings)) {
//                DebitDocument debitDocument = new DebitDocument();
                TrialDebitDocument debitDocument = new TrialDebitDocument();
                List<TrialDebitDocumentDetail> debitDocDetailsList = new ArrayList<>();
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
                    logger.debug("Initiating prepareInvoiceDetailCaf process for  Cust Plan Mapping ID :  "+ planMappping.getId()+ " for customer: " + customers.getUsername());
//                    List<CustomerChargeHistory> chargeHistories = customerChargeHistories.stream().filter(custChargeHis -> chargeIds.contains(custChargeHis.getChargeId())).collect(Collectors.toList());
                    List<CustomerChargeHistory> chargeHistories = customerChargeHistories.stream().filter(c -> chargeIds.contains(c.getChargeId()) && Objects.equals(c.getCustPlanMapppingId(), planMappping.getId())).collect(Collectors.toList());
                    Optional<CustomerServiceMapping> customerServiceMapping = customerServiceMappings.stream().filter(custSerMap -> custSerMap.getId().equals(planMappping.getCustServiceMappingId())).findFirst();
                    //For Bill to Organization
                    if(!customerServiceMapping.isPresent()) {
                        Optional<CustPlanMappping> custPlanMappping = null;
                        if(planMappping.getCustRefId() != null){
                            custPlanMappping = custPlanMapppingRepository.findById(planMappping.getCustRefId());
                        }
                        if(custPlanMappping != null) {
                            customerServiceMapping = customerServiceMapRepository.findById(custPlanMappping.get().getCustServiceMappingId());
                            if(customerServiceMapping.isPresent()) {
                                planMappping.setCustServiceMappingId(customerServiceMapping.get().getId());
                            }
//                            TODO
                            Customers refCustomer = custPlanMappping.get().getCustomer();
                            customers.setCreatedById(refCustomer.getCreatedById());
                            customers.setCreatedByName(refCustomer.getCreatedByName());
                            customers.setLastModifiedById(refCustomer.getLastModifiedById());
                            customers.setLastModifiedByName(refCustomer.getLastModifiedByName());
                        }
                    }
                    for (CustomerChargeHistory chargeHistory: chargeHistories) {
                        logger.debug("Initiating prepareInvoiceDetail process for  chargeHistory Mapping ID :  "+ chargeHistory.getId() + " for customer: " + customers.getUsername());
                        TrialDebitDocumentDetail debitDocDetails = new TrialDebitDocumentDetail();
                        if(customerServiceMapping.isPresent() && customerServiceMapping.get().getDiscount() != null) {
                            debitDocDetails.setDiscount(customerServiceMapping.get().getDiscount());
                            chargeHistory.setDiscount(customerServiceMapping.get().getDiscount());
                            logger.debug("Setting Discount of "+customerServiceMapping.get().getDiscount()+" in debitDocDetails and chargeHistory  ID :  "+ chargeHistory.getId() + " for customer: " + customers.getUsername());
                        }
                        else {
                            debitDocDetails.setDiscount(0d);
                            chargeHistory.setDiscount(0d);//used in further calulations in taxcalculation method
                            logger.debug("Setting Discount of " + (customerServiceMapping.map(CustomerServiceMapping::getDiscount).orElse(0d)) +" in debitDocDetails and chargeHistory  ID :  "+ chargeHistory.getId() + " for customer: " + customers.getUsername());
                        }
                        // For parent-child
                        if(customerServiceMapping.isPresent() && customerServiceMapping.get().getInvoiceType() != null && customerServiceMapping.get().getInvoiceType().equalsIgnoreCase(Constants.CUSTOMER_INVOICE_TYPE.GROUP) && customers.getParentCustomers() != null) {
                            parentCustomers = customers.getParentCustomers();
                        } else {
                            parentCustomers = customers;
                        }
                        logger.info("Initiating setDebitDocDetails process for  PlanMappind Id: "+planMappping.getId() +" and chargeHistory Mapping ID :  "+ chargeHistory.getId() + " for customer: " + customers.getUsername());
                        debitDocDetails = setDebitDocDetails(planMappping, chargeHistory, parentCustomers, debitDocDetails,postpaidAdvance, customerSynced,customerBillingMessage ,type);
                        if(debitDocDetails != null){
                            debitDocDetailsList.add(debitDocDetails);
                            debitDocument.setStartdate(debitDocDetails.getStartdate());
                            if (customers.getCusttype().equalsIgnoreCase(CommonConstants.CUST_TYPE_POSTPAID)) {
                                debitDocument.setEndate(debitDocDetails.getEnddate());
                            }else {
                                debitDocument.setEndate(planMappping.getEndDate());
                            }
                        }
                    }
                }
                debitDocument = setDebitDocBasicDetails(debitDocument, debitDocDetailsList, parentCustomers, custPlanMapppings.get(0).getId());
                TrialInvoiceDetails invoiceDetails = new TrialInvoiceDetails(debitDocument, debitDocDetailsList);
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

    public LocalDateTime calculateExpiryDate(Customers parentCustomer, PostpaidPlan plan, Long validity) {
        LocalDateTime expDate = null;

            if (plan.getUnitsOfValidity() != null && !"".equals(plan.getUnitsOfValidity())) {
                if (parentCustomer.getCalendarType() != null && parentCustomer.getCalendarType().equalsIgnoreCase(CommonConstants.CAL_TYPE_NEPALI)) {
                    LocalDateTime date = LocalDateTime.now();
                    String currentDateAndTime = date.getDayOfMonth() + "-" + date.getMonthValue() + "-" + date.getYear() + " " + date.getHour() + ":" + date.getMinute() + ":" + date.getSecond();
                    NepaliDateDTO nepaliCurrentDateDTO = dateConverterService.getNepaliDateFromEnglishDate(currentDateAndTime);
                    NepaliDateDTO nepaliEndDateDTO = null;
                    long plusDays = plan.getValidity().longValue();
                    if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_DAYS)) {
                        LocalDateTime endDateForday = date.plusDays(plusDays);
                        nepaliEndDateDTO = dateConverterService.getNepaliDateFromEnglishDate(endDateForday.getDayOfMonth() + "-" + endDateForday.getMonthValue() + "-" + endDateForday.getYear() + " " + endDateForday.getHour() + ":" + endDateForday.getMinute() + ":" + endDateForday.getSecond());
//                        nepaliEndDateDTO = dateConverterService.calculateEndDateNepaliByDay(nepaliCurrentDateDTO, (int) plusDays);
                    } else if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_MONTHS)) {
                        nepaliEndDateDTO = dateConverterService.calculateEndDateNepaliByMonth(nepaliCurrentDateDTO, (int) plusDays);
                    } else if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_YEARS)) {
                        nepaliEndDateDTO = dateConverterService.calculateEndDateNepaliByYear(nepaliCurrentDateDTO, (int) plusDays);
                    } else if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_HOURS)) {
                        LocalDateTime endDateForday = date.plusHours(plusDays);
                        nepaliEndDateDTO = dateConverterService.getNepaliDateFromEnglishDate(endDateForday.getDayOfMonth() + "-" + endDateForday.getMonthValue() + "-" + endDateForday.getYear() + " " + endDateForday.getHour() + ":" + endDateForday.getMinute() + ":" + endDateForday.getSecond());
                    }

                    EnglishDateDTO englishEndDateDTO = dateConverterService.getEnglishDateDTOFromNepaliDate(nepaliEndDateDTO.toString());

                    expDate = LocalDateTime.of(englishEndDateDTO.getYear(), englishEndDateDTO.getMonth(), englishEndDateDTO.getDate(), englishEndDateDTO.getHour(), englishEndDateDTO.getMin(), englishEndDateDTO.getSec());
                }
                if (parentCustomer.getCalendarType().equalsIgnoreCase(CommonConstants.CAL_TYPE_ENGLISH)) {
                    if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_DAYS)) {
                        expDate = LocalDateTime.now().plusDays(validity);
                    } else if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_MONTHS)) {
                        expDate = LocalDateTime.now().plusDays(CommonUtils.getDaysForExpiryDateByMonth(validity.doubleValue(), LocalDate.now()));
                    } else if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_YEARS)) {
                        expDate = LocalDateTime.now().plusDays(CommonUtils.getDaysForExpiryDateByYear(validity.doubleValue(), LocalDate.now()));
                    } else if (plan.getUnitsOfValidity().equalsIgnoreCase(CommonConstants.VALIDIDY_UNIT_HOURS)) {
                        Long hours =validity;
                        expDate = LocalDateTime.now().plusHours(hours);
                    }
                }
            }
        return expDate;
    }
    public Boolean getDiscountFlag(CustomerServiceMapping customerServiceMapping){
        if(customerServiceMapping.getDiscount()!=null &&customerServiceMapping.getDiscountType()!=null &&customerServiceMapping.getDiscount() == 0.0 && customerServiceMapping.getDiscountType().equalsIgnoreCase("Recurring")){
            return false;
        }
        return true;
    }

    public void adjustInvoicePaymentFromOnlinePayment(OnlineInvoicePaymentDTO onlineInvoicePaymentDTO) throws Exception{
       logger.info("kafka recieve for invoice payment "+onlineInvoicePaymentDTO.getPaymentGatewayName()+" by this gateway and invoice Id "+onlineInvoicePaymentDTO.getInvoiceId()+" with amount "+onlineInvoicePaymentDTO.getAmount());
       Customers customers = customersRepository.findById(onlineInvoicePaymentDTO.getCustId()).orElse(null);
       if(customers != null){
           logger.info("customer is found by given custId");
           if(customers.getStatus().equalsIgnoreCase("NewActivation")){
               logger.info("Caf customer is found");
               TrialDebitDocument trialDebitDocument = trialDebitDocRepository.findById(onlineInvoicePaymentDTO.getInvoiceId()).orElse(null);
               if(trialDebitDocument != null) {
                   RecordPaymentPojo recordPaymentPojo = creditDocService.createPaymentForOnlineCaf(trialDebitDocument, onlineInvoicePaymentDTO.getPaymentGatewayName(), onlineInvoicePaymentDTO.getTransactionNumber().toString(),onlineInvoicePaymentDTO.getAmount());
                   creditDocService.saveTrialCreditDocument(recordPaymentPojo, false, false, false, onlineInvoicePaymentDTO.getMvnoId(), onlineInvoicePaymentDTO.getPartnerId(), onlineInvoicePaymentDTO.getBuId(), onlineInvoicePaymentDTO.getIsLco(), onlineInvoicePaymentDTO.getCreatedById(), onlineInvoicePaymentDTO.getCreatedByName());
                   List<CreditDocument> getAllCreditDoc = creditDocRepository.findAllByCustomer(trialDebitDocument.getCustomer());
                   if (!getAllCreditDoc.isEmpty()) {
                       logger.info("caf customer is found going for caf adjustment");
                       creditDocService.addPaymentInCustomerLedger(trialDebitDocument.getCustomer(), getAllCreditDoc.get(getAllCreditDoc.size() - 1)); /**for ledger correction**/
                       CreditDebitMappingPojo creditDebitDocMappingPojo = new CreditDebitMappingPojo();
                       creditDebitDocMappingPojo.setInvoiceId(trialDebitDocument.getId());
                       CreditDebitDataPojo creditDebitDataPojo = new CreditDebitDataPojo();
                       creditDebitDataPojo.setAmount(onlineInvoicePaymentDTO.getAmount());
                       creditDebitDataPojo.setId(getAllCreditDoc.get(getAllCreditDoc.size() - 1).getId());
                       List<CreditDebitDataPojo> creditDebitDataPojoList = new ArrayList<>();
                       creditDebitDataPojoList.add(creditDebitDataPojo);
                       creditDebitDocMappingPojo.setCreditDocumentList(creditDebitDataPojoList);
                       creditDocService.adjustManualPaymentToCafInvoice(creditDebitDocMappingPojo);
                       trialDebitDocument = trialDebitDocRepository.findById(trialDebitDocument.getId()).get();
                       List<CreditDebitDocMapping> creditDebitDocMappingList = creditDebtMappingRepository.findByCreditDocId(getAllCreditDoc.get(getAllCreditDoc.size() - 1).getId());
                       creditDocService.deleteDuplicateEntry(creditDebitDocMappingList);
                   }
           }
               else{
                 logger.error("Trial invoice not found by given ");
               }
           }
           if(customers.getStatus().equalsIgnoreCase("Active")){
               DebitDocument debitDocument = debitDocRepository.findById(onlineInvoicePaymentDTO.getInvoiceId()).orElse(null);
               if(debitDocument != null) {
                   RecordPaymentPojo recordPaymentPojo = creditDocService.createPaymentForOnline(debitDocument, onlineInvoicePaymentDTO.getPaymentGatewayName(), onlineInvoicePaymentDTO.getTransactionNumber().toString());
                   creditDocService.save(recordPaymentPojo, false, false, false, onlineInvoicePaymentDTO.getMvnoId(), onlineInvoicePaymentDTO.getPartnerId(), onlineInvoicePaymentDTO.getBuId(), onlineInvoicePaymentDTO.getIsLco(), onlineInvoicePaymentDTO.getCreatedById(), onlineInvoicePaymentDTO.getCreatedByName());
                   List<CreditDocument> getAllCreditDoc = creditDocRepository.findAllByCustomer(debitDocument.getCustomer());
                   if (!getAllCreditDoc.isEmpty()) {
                       logger.info("Normal customer is found going for normal adjustment");
                       creditDocService.addPaymentInCustomerLedger(debitDocument.getCustomer(), getAllCreditDoc.get(getAllCreditDoc.size() - 1)); /**for ledger correction**/
                       CreditDebitMappingPojo creditDebitDocMappingPojo = new CreditDebitMappingPojo();
                       creditDebitDocMappingPojo.setInvoiceId(debitDocument.getId());
                       CreditDebitDataPojo creditDebitDataPojo = new CreditDebitDataPojo();
                       creditDebitDataPojo.setAmount(debitDocument.getTotalamount());
                       creditDebitDataPojo.setId(getAllCreditDoc.get(getAllCreditDoc.size() - 1).getId());
                       List<CreditDebitDataPojo> creditDebitDataPojoList = new ArrayList<>();
                       creditDebitDataPojoList.add(creditDebitDataPojo);
                       creditDebitDocMappingPojo.setCreditDocumentList(creditDebitDataPojoList);
                       creditDocService.adjustManualPaymentToInvoice(creditDebitDocMappingPojo);
                       debitDocument = debitDocRepository.findById(debitDocument.getId()).get();
                       List<CreditDebitDocMapping> creditDebitDocMappingList = creditDebtMappingRepository.findByCreditDocId(getAllCreditDoc.get(getAllCreditDoc.size() - 1).getId());
                       creditDocService.deleteDuplicateEntry(creditDebitDocMappingList);
                   }
               }
               else{
                   logger.error("Invoice not found by given invoiceId");
               }
           }

       }
       else{
           logger.error("Customer is not found by given custId");
       }
    }

    /**New function for the trial added for set enddate for vas **/
    public TrialDebitDocumentDetail setDebitDocDetailForProperInvoice(TrialDebitDocumentDetail debitDocDetails, String type, CustPlanMappping newPlanMapping, CustomerChargeHistory chargeHistory, CustomerBillingMessage customerBillingMessage){
        Double price = chargeHistory.getChargeAmount();
        if((type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) || type.equalsIgnoreCase(Constants.INVOICE_TYPE.IS_CAF_CUSTOMER)) && debitDocDetails.getPlanId() == null && newPlanMapping.getVasId() != null){
            debitDocDetails.setStartdate(LocalDateTime.now());
            if (debitDocDetails.getCurrentInstallmentNo() == null){
                debitDocDetails.setEnddate(newPlanMapping.getExpiryDate().minusDays(1));
            }
        }
        if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADD_SERVICE_PACK) && debitDocDetails.getPlanId() != null && debitDocDetails.getEnddate().getMonth().equals(LocalDateTime.now().getMonth())){
            if (customerBillingMessage.getData().containsKey("oldDebitDocId") && !customerBillingMessage.getData().get("oldDebitDocId").toString().isEmpty()) {
                Integer debitdocId = Integer.valueOf(customerBillingMessage.getData().get("oldDebitDocId").toString());
                List<Object[]> result = trialDebitDocRepository.findDetailsWithPlanId(debitdocId);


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
        else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.ADDON)){
            debitDocDetails.setEnddate(newPlanMapping.getExpiryDate());
        }
        else if(type.equalsIgnoreCase(Constants.INVOICE_TYPE.CHANGE_PLAN) && newPlanMapping.getVasId() != null){
            debitDocDetails.setEnddate(newPlanMapping.getExpiryDate().minusDays(1));
        }
        return debitDocDetails;
    }
    public void updateRenewalIdForChangePlanCaf(Customers customers, CustomerBillingMessage billingMessage) {
        if (customers == null || billingMessage == null) {
            return;
        }
        List<CustPlanMappping> custPlanMappings = customers.getPlanMappingList();
        if (custPlanMappings == null || custPlanMappings.isEmpty()) {
            return;
        }
        List<CustPlanMappping> activePlans = custPlanMappings.stream()
                .filter(Objects::nonNull)
                .filter(p -> Boolean.FALSE.equals(p.getIsinvoicestop()))
                .filter(p -> p.getCustPlanStatus() == null ||
                        !p.getCustPlanStatus().equalsIgnoreCase("STOP"))
                .collect(Collectors.toList());
        if (activePlans.isEmpty()) {
            return;
        }
        Integer debitDocId = billingMessage.getOldDebitDocumentId() != null ? billingMessage.getOldDebitDocumentId() : Integer.valueOf(String.valueOf(billingMessage.getData().get(CustomerBillingMessage.oldDebitDocId)));
        Integer renewalId = billingMessage.getRenewalId() != null ? billingMessage.getRenewalId() : Integer.valueOf(String.valueOf(billingMessage.getData().get(CustomerBillingMessage.RENEWAL_ID)));
        String type = billingMessage.getType();

        if (debitDocId == null || renewalId == null || type == null) {
            return;
        }
        TrialDebitDocument trialDebitDocument = trialDebitDocRepository.findById(debitDocId).orElse(null);
        List<TrialDebitDocumentDetail> trialDebitDocumentDetailList = trialDebitDocumentDetailRepository.findAllByDebitdocumentid(debitDocId);
        if (trialDebitDocument == null || trialDebitDocumentDetailList == null || trialDebitDocumentDetailList.isEmpty()) {
            return;
        }
        Set<Integer> TrialdebitCprIds = trialDebitDocumentDetailList.stream().map(TrialDebitDocumentDetail::getCustpackrelid).filter(Objects::nonNull).collect(Collectors.toSet());
        activePlans.forEach(plan -> {
            Integer planCprId = plan.getId();
            if (planCprId != null && TrialdebitCprIds.contains(planCprId)) {
                plan.setRenewalId(renewalId);
            }
        });
        custPlanMapppingRepository.saveAll(activePlans);
    }
}
