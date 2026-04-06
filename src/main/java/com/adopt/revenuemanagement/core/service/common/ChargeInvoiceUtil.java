package com.adopt.revenuemanagement.core.service.common;

import com.adopt.revenuemanagement.core.constants.ClientServiceConstant;
import com.adopt.revenuemanagement.core.entity.customers.*;
import com.adopt.revenuemanagement.core.entity.debitdoc.*;
import com.adopt.revenuemanagement.core.entity.repository.CustChargeInstallmentRepository;
import com.adopt.revenuemanagement.core.repository.customer.CustChargeDetailsRepository;
import com.adopt.revenuemanagement.core.repository.customer.CustomerServiceMapRepository;
import com.adopt.revenuemanagement.core.repository.customer.CustomersRepository;
import com.adopt.revenuemanagement.core.service.ClientServ.repository.ClientServiceRepository;
import com.adopt.revenuemanagement.core.service.postpaid.PostpaidInvoiceService;
import com.adopt.revenuemanagement.kafka.KafkaMessageData;
import com.adopt.revenuemanagement.kafka.KafkaMessageSender;
import com.adopt.revenuemanagement.productmanagement.Charge.domain.Charge;
import com.adopt.revenuemanagement.productmanagement.Charge.repocitory.ChargeRepository;
import com.adopt.revenuemanagement.productmanagement.Plan.domain.PostpaidPlan;
import com.adopt.revenuemanagement.productmanagement.Plan.repository.PostpaidPlanRepo;
import com.adopt.revenuemanagement.productmanagement.PlanService.domain.Services;
import com.adopt.revenuemanagement.productmanagement.PlanService.repository.ServiceRepository;
import com.adopt.revenuemanagement.productmanagement.Tax.service.TaxService;
import com.adopt.revenuemanagement.rabbitmq.messages.CustChargeInstallmentsMessage;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import org.apache.tomcat.jni.Local;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class ChargeInvoiceUtil {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceUtil.class);

    @Value("${project.currency: Rs.}")
    private String curr;

    @Value("${project.currency.cent: Rs.}")
    private String centCurr;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private InvoiceUtil invoiceUtil;

    @Autowired
    private CustPlanMapppingRepository custPlanMapppingRepository;

    @Autowired
    TaxService taxService;

    @Autowired
    private PostpaidPlanRepo postpaidPlanRepo;

    @Autowired
    private CustomerServiceMapRepository customerServiceMappingRepository;

    @Autowired
    private CustChargeDetailsRepository custChargeDetailsRepository;

    @Autowired
    private CustChargeInstallmentRepository custChargeInstallmentRepository;

    @Autowired
    private ClientServiceRepository clientServiceRepository;

    @Autowired
    private KafkaMessageSender kafkaMessageSender;

    @Autowired
    private PostpaidInvoiceService postpaidInvoiceService;

    /**
    Create DebitDoc related data
     * @Author yogesh
     * @param customers
     * @param custChargeDetailsList
     * @return InvoiceDetails
     */
    public InvoiceDetails prepareInvoiceChargeDetail(Customers customers, List<CustChargeDetails> custChargeDetailsList, CustomerBillingMessage message) {
        try {
            DebitDocument debitDocument = new DebitDocument();
            List<DebitDocDetails> debitDocDetailsList = new ArrayList<>();
            Integer cprId = 0;
            for(CustChargeDetails custChargeDetails: custChargeDetailsList) {
                CustPlanMappping custPlanMappping = null;
                if(custChargeDetails.getCustPlanMapppingId() != null) {
                    custPlanMappping = custPlanMapppingRepository.findById(custChargeDetails.getCustPlanMapppingId()).get();
                    cprId = custPlanMappping.getId();
                }
                CustChargeDetails newCustChargeDetails = custChargeDetails;
                DebitDocDetails debitDocDetails = setDebitDocDetailsForCharge(newCustChargeDetails, custPlanMappping, message.isCafCustomerApprove(), customers , message.isCancelAndRegenerate());
                if(debitDocDetails != null){
                    debitDocDetailsList.add(debitDocDetails);
                }
            }
            debitDocument = invoiceUtil.setDebitDocBasicDetails(debitDocument, debitDocDetailsList, customers, cprId);
            return new InvoiceDetails(debitDocument, debitDocDetailsList, null);
        } catch (Exception ex) {
            ex.printStackTrace();
            logger.error("Exception during create customer charge invoice: "+ex.getMessage());
        }
        return null;
    }

    /**
     Set Basic details for DebitDocDetails
     * @Author Yogesh
     * @param custChargeDetails
     * @param planMappping
     * @return DebitDocDetails
     */
    public DebitDocDetails setDebitDocDetailsForCharge(CustChargeDetails custChargeDetails, CustPlanMappping planMappping, boolean cafCustomerApprove, Customers customers , boolean isCancelAndRegenerate) {

        //Charge charge = chargeRepository.findById(custChargeDetails.getChargeid()).get();
        List<Integer> chargeIds = Collections.singletonList(custChargeDetails.getChargeid());
        Charge charge = chargeRepository.findByChargeIds(chargeIds).get(0);
        DebitDocDetails debitDocDetails = new DebitDocDetails();
        debitDocDetails.setChargecycle(String.valueOf(custChargeDetails.getBillingCycle()));
        debitDocDetails.setChargename(charge.getName());
        debitDocDetails.setChargeid(charge.getId());
        debitDocDetails.setChargetype(custChargeDetails.getChargetype());
        if(planMappping != null && planMappping.getCustServiceMappingId() != null) {
            debitDocDetails.setCustServiceId(Long.valueOf(planMappping.getCustServiceMappingId()));
            debitDocDetails.setIcCode(String.valueOf(planMappping.getCustServiceMappingId()));
        }
        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription(charge.getDesc());
        debitDocDetails.setEnddate(LocalDateTime.now());
        debitDocDetails.setProrationtype("F");
        debitDocDetails.setStartdate(custChargeDetails.getStartdate());
        if(planMappping != null && planMappping.getPlanId() != null) {
            Optional<PostpaidPlan> postpaidPlan = postpaidPlanRepo.findById(planMappping.getPlanId());
            if(postpaidPlan.isPresent()) {
                Optional<Services> services = serviceRepository.findById(Long.valueOf(postpaidPlan.get().getServiceId()));//findServicesByServiceName(planMappping.getService());
                services.ifPresent(value -> debitDocDetails.setServiceId(value.getId()));
            }
            debitDocDetails.setPlanId(String.valueOf(planMappping.getPlanId()));
        }
        if(custChargeDetails !=null && custChargeDetails.getDiscount() != null){
            debitDocDetails.setDiscountPercentage(custChargeDetails.getDiscount());
            custChargeDetails.setDiscount(custChargeDetails.getDiscount());
        }else {
            debitDocDetails.setDiscountPercentage(0d);
            custChargeDetails.setDiscount(0d);
        }
//        ANG-13971
//        Optional<CustomerServiceMapping> customerServiceMapping = null;
//        if(planMappping!=null) {
//             customerServiceMapping = customerServiceMappingRepository.findById(planMappping.getCustServiceMappingId());
//        }
//        if(customerServiceMapping !=null && customerServiceMapping.get().getDiscount()!=null)
//            custChargeDetails.setDiscount(customerServiceMapping.get().getDiscount());
//        else
//            custChargeDetails.setDiscount(0d);


        //amount calculation for installment based customer direct charge
        CustChargeInstallment installments = custChargeInstallmentRepository.findByCustChargeDetails_Id(custChargeDetails.getId());
        if(installments != null && !isCancelAndRegenerate){
            Double installmentAmountPrice = installments.getAmountPerInstallment().doubleValue();
            logger.info("Installment is enabled for custId: " + installments.getCustomerId() +
                    ", amount per installment: " + installmentAmountPrice +
                    ", total installments: " + installments.getTotalInstallments());

            custChargeDetails.setPrice(installmentAmountPrice);

            if(cafCustomerApprove){
                installments.setInstallmentNo(-1);
                installments.setInstallmentStartDate(LocalDate.now());
            }
            Integer currentInstallmentNo = installments.getInstallmentNo() == -1 ? 0 : installments.getInstallmentNo();
            Integer totalInstallments = installments.getTotalInstallments();

            if (currentInstallmentNo != null && currentInstallmentNo < totalInstallments) {


                    LocalDate currentNextInstallmentDate = null;
                 LocalDate earlyBillDate = postpaidInvoiceService.getNextBillDate(customers.getId(), LocalDate.now(), customers.getBillday(), customers.getEarlyBillDay(), true);
                    if(earlyBillDate != null && currentInstallmentNo == 0){
                        currentNextInstallmentDate = earlyBillDate;
                        installments.setInstallmentStartDate(LocalDate.now());
                        installments.setNextInstallmentDate(earlyBillDate);
                        installments.setLastInstallmentDate(LocalDate.now());
                    } else {
                        currentNextInstallmentDate = installments.getNextInstallmentDate();
                        LocalDate newNextDate = calculateNextInstallmentDate(currentNextInstallmentDate, installments.getInstallmentFrequency());
                        installments.setNextInstallmentDate(newNextDate);
                        installments.setLastInstallmentDate(currentNextInstallmentDate);
                    }

                    Integer nextInstallmentNo = currentInstallmentNo + 1;
                    installments.setInstallmentNo(nextInstallmentNo);

//                if(currentInstallmentNo == 0){
//                    installments.setInstallmentNo(0);
//                    installments.setNextInstallmentDate(currentNextInstallmentDate);
//                }
                    if(nextInstallmentNo == installments.getTotalInstallments()){
                        installments.setNextInstallmentDate(null);
                    }
                    if(installments.getNextInstallmentDate() != null) {
                        debitDocDetails.setEnddate(installments.getNextInstallmentDate().minusDays(1).atStartOfDay());
                        debitDocDetails.setStartdate(LocalDateTime.now());
                    }
                custChargeInstallmentRepository.updateChargeDetailsInstallmentDatesAndNo(
                        installments.getInstallmentStartDate(),
                        installments.getNextInstallmentDate(),
                        installments.getLastInstallmentDate(),
                        installments.getInstallmentNo(),
                        custChargeDetails.getId()
                );

                CustChargeInstallmentsMessage custChargeDetailsMessage = new CustChargeInstallmentsMessage(custChargeDetails.getId(), installments.getInstallmentStartDate(), installments.getNextInstallmentDate(), installments.getLastInstallmentDate(), installments.getInstallmentNo());
                kafkaMessageSender.send(new KafkaMessageData(custChargeDetailsMessage, CustChargeInstallmentsMessage.class.getSimpleName()));
                logger.info("******************** kafka call send to CMS : " + custChargeDetailsMessage + " custid : " +custChargeDetails.getCustomer().getId());

                if(currentInstallmentNo == -1 && earlyBillDate != null && !earlyBillDate.equals(LocalDate.now())){
                    return null;
                } else {
                    logger.info("******************** null earlyBillDate for custId : " +custChargeDetails.getCustomer().getId());
                }
                String installmentInterest = clientServiceRepository.findValueByNameAndMvnoId(ClientServiceConstant.INSTALLMENT_INTEREST , custChargeDetails.getCustomer().getMvnoId());

                if (installmentInterest != null) {
                    try {
                        BigDecimal interestRate = new BigDecimal(installmentInterest.replace("%", ""))
                                .divide(BigDecimal.valueOf(100));
                        double installmentAmount = installmentAmountPrice * interestRate.doubleValue();
                        debitDocDetails.setInstallmentCharge(interestRate.doubleValue());
                        debitDocDetails.setInstallmentInterest(installmentAmount);
                        logger.info("installmentCharge : " + installmentInterest + " custid : " +custChargeDetails.getCustomer().getId());
                    } catch (NumberFormatException e) {
                        logger.info("Invalid interest format: " + installmentInterest);
                    }
                } else {
                    logger.info("Installment interest is null");
                }
                debitDocDetails.setCurrentInstallmentNo(installments.getInstallmentNo());

            } else {
                logger.info("All installments completed for custId: " + custChargeDetails.getCustomer().getId() + " with cstchargeid :  " + custChargeDetails.getId());
                custChargeDetails.setInstallmentEnabled(false);
            }
        }else if(installments != null && isCancelAndRegenerate){
            debitDocDetails.setEnddate(installments.getNextInstallmentDate().minusDays(1).atStartOfDay());
            debitDocDetails.setStartdate(LocalDateTime.now());
            debitDocDetails.setCurrentInstallmentNo(installments.getInstallmentNo());
        }

        //amount calculations
        debitDocDetails.setSubtotal(custChargeDetails.getPrice());
//        custChargeDetails.setTaxamount(0.0);
        if(!custChargeDetails.getChargetype().equalsIgnoreCase("Recurring")) {
            taxService.calculateTierTax(custChargeDetails, custChargeDetails.getTaxId());
        }
        debitDocDetails.setTax(custChargeDetails.getTaxamount());
        if(custChargeDetails.getType() != null && custChargeDetails.getType().equalsIgnoreCase("Recurring")) {
            Double discountAmount = custChargeDetails.getPrice() * (custChargeDetails.getDiscount() / 100);
            debitDocDetails.setDiscount(discountAmount);
        } else {
            debitDocDetails.setDiscount(custChargeDetails.getDiscount());
        }
        //double discountedAmount = debitDocDetails.getSubtotal() + debitDocDetails.getTax();
        //debitDocDetails.setDiscount(invoiceUtil.calculateDiscount(discountedAmount, debitDocDetails.getDiscountPercentage()));
        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax() + (debitDocDetails.getInstallmentInterest() != null ? debitDocDetails.getInstallmentInterest() : 0));
        return debitDocDetails;
    }

    /**
     invoice details for direct charge in caf
     * @Author Vikas
     *
     */
    public TrialInvoiceDetails prepareInvoiceChargeDetailCaf(Customers customers, List<CustChargeDetails> custChargeDetailsList) {
        try {
            TrialDebitDocument debitDocument = new TrialDebitDocument();
            List<TrialDebitDocumentDetail> debitDocDetailsList = new ArrayList<>();
            Integer cprId = 0;
            for(CustChargeDetails custChargeDetails: custChargeDetailsList) {
                CustPlanMappping custPlanMappping = custPlanMapppingRepository.findById(custChargeDetails.getCustPlanMapppingId()).get();
                cprId = custPlanMappping.getId();
                TrialDebitDocumentDetail debitDocDetails = setDebitDocDetailsForChargeCaf(custChargeDetails, customers);
                if(debitDocDetails != null){
                    debitDocDetailsList.add(debitDocDetails);
                }
            }
            debitDocument = invoiceUtil.setDebitDocBasicDetails(debitDocument, debitDocDetailsList, customers, cprId);
            return new TrialInvoiceDetails(debitDocument, debitDocDetailsList);
        } catch (Exception ex) {
            ex.printStackTrace();
            logger.error("Exception during create customer charge invoice: "+ex.getMessage());
        }
        return null;
    }


    /**
     set DebitDocDetailsForChargeCaf got direct charge
     * @Author Vikas
     *
     */
    private TrialDebitDocumentDetail setDebitDocDetailsForChargeCaf(CustChargeDetails custChargeDetails, Customers customers) {
        TrialDebitDocumentDetail debitDocDetails = new TrialDebitDocumentDetail();
        Charge charge = chargeRepository.findById(custChargeDetails.getChargeid()).get();
        debitDocDetails.setChargecycle(String.valueOf(custChargeDetails.getBillingCycle()));
        debitDocDetails.setChargename(charge.getName());
        debitDocDetails.setChargeid(charge.getId());
        debitDocDetails.setChargetype(custChargeDetails.getChargetype());
        debitDocDetails.setNoofcycle(-1);//TODO: Need to confirm
        debitDocDetails.setDescription(custChargeDetails.getRemarks());
        debitDocDetails.setEnddate(LocalDateTime.now());
        debitDocDetails.setProrationtype("F");
        debitDocDetails.setStartdate(custChargeDetails.getStartdate());

        if(custChargeDetails.getDiscount() != null)
            debitDocDetails.setDiscount(custChargeDetails.getDiscount());
        else
            debitDocDetails.setDiscount(0d);

        //amount calculation for installment based customer direct charge
        CustChargeInstallment installments = custChargeInstallmentRepository.findByCustChargeDetails_Id(custChargeDetails.getId());
        if(installments != null){
            Double installmentAmountPrice = installments.getAmountPerInstallment().doubleValue();
            logger.info("Installment is enabled for custId: " + installments.getCustomerId() +
                    ", amount per installment: " + installmentAmountPrice +
                    ", total installments: " + installments.getTotalInstallments());

            custChargeDetails.setPrice(installmentAmountPrice);

            Integer currentInstallmentNo = installments.getInstallmentNo() == -1 ? 0 : installments.getInstallmentNo();
            Integer totalInstallments = installments.getTotalInstallments();

            if (currentInstallmentNo != null && currentInstallmentNo < totalInstallments) {


                LocalDate currentNextInstallmentDate = null;
                LocalDate earlyBillDate = postpaidInvoiceService.getEarlyBillDate(customers, customers.getNextBillDate(), "Installment" ,false, false);
                if(earlyBillDate != null && currentInstallmentNo == 0){
                    currentNextInstallmentDate = earlyBillDate;
                    installments.setInstallmentStartDate(LocalDate.now());
                    installments.setNextInstallmentDate(earlyBillDate);
                    installments.setLastInstallmentDate(LocalDate.now());
                } else {
                    currentNextInstallmentDate = installments.getNextInstallmentDate();
                    LocalDate newNextDate = calculateNextInstallmentDate(currentNextInstallmentDate, installments.getInstallmentFrequency());
                    installments.setNextInstallmentDate(newNextDate);
                    installments.setLastInstallmentDate(currentNextInstallmentDate);
                }

                Integer nextInstallmentNo = currentInstallmentNo + 1;
                installments.setInstallmentNo(nextInstallmentNo);

//                if(currentInstallmentNo == 0){
//                    installments.setInstallmentNo(0);
//                    installments.setNextInstallmentDate(currentNextInstallmentDate);
//                }
                if(nextInstallmentNo == installments.getTotalInstallments()){
                    installments.setNextInstallmentDate(null);
                }
                debitDocDetails.setEnddate(installments.getNextInstallmentDate().minusDays(1).atStartOfDay());
                custChargeInstallmentRepository.updateChargeDetailsInstallmentDatesAndNo(
                        installments.getInstallmentStartDate(),
                        installments.getNextInstallmentDate(),
                        installments.getLastInstallmentDate(),
                        installments.getInstallmentNo(),
                        custChargeDetails.getId()
                );

                CustChargeInstallmentsMessage custChargeDetailsMessage = new CustChargeInstallmentsMessage(custChargeDetails.getId(), installments.getInstallmentStartDate(), installments.getNextInstallmentDate(), installments.getLastInstallmentDate(), installments.getInstallmentNo());
                kafkaMessageSender.send(new KafkaMessageData(custChargeDetailsMessage, CustChargeInstallmentsMessage.class.getSimpleName()));
                logger.info("******************** kafka call send to CMS : " + custChargeDetailsMessage + " custid : " +custChargeDetails.getCustomer().getId());

                if(currentInstallmentNo == -1 && earlyBillDate != null && !earlyBillDate.equals(LocalDate.now())){
                    return null;
                } else {
                    logger.info("******************** null earlyBillDate for custId : " +custChargeDetails.getCustomer().getId());
                }

                String installmentInterest = clientServiceRepository.findValueByNameAndMvnoId(ClientServiceConstant.INSTALLMENT_INTEREST , custChargeDetails.getCustomer().getMvnoId());

                if (installmentInterest != null) {
                    try {
                        BigDecimal interestRate = new BigDecimal(installmentInterest.replace("%", ""))
                                .divide(BigDecimal.valueOf(100));
                        double installmentAmount = installmentAmountPrice * interestRate.doubleValue();
                        debitDocDetails.setInstallmentCharge(interestRate.doubleValue());
                        debitDocDetails.setInstallmentInterest(installmentAmount);
                        logger.info("installmentCharge : " + installmentInterest + " custid : " +custChargeDetails.getCustomer().getId());
                    } catch (NumberFormatException e) {
                        logger.info("Invalid interest format: " + installmentInterest);
                    }
                } else {
                    logger.info("Installment interest is null");
                }
                debitDocDetails.setCurrentInstallmentNo(installments.getInstallmentNo());

            } else {
                logger.info("All installments completed for custId: " + custChargeDetails.getCustomer().getId() + " with cstchargeid :  " + custChargeDetails.getId());
                custChargeDetails.setInstallmentEnabled(false);
            }
        }

        //amount calculations
        debitDocDetails.setSubtotal(custChargeDetails.getPrice());
        if(!custChargeDetails.getChargetype().equalsIgnoreCase("Recurring")) {
            taxService.calculateTierTax(custChargeDetails, custChargeDetails.getTaxId());
        }
        debitDocDetails.setTax(custChargeDetails.getTaxamount());
        if(custChargeDetails.getChargetype() != null && custChargeDetails.getType().equalsIgnoreCase("Recurring")) {
            Double discountAmount = custChargeDetails.getPrice() * (custChargeDetails.getDiscount() / 100);
            debitDocDetails.setDiscount(discountAmount);
        } else {
            debitDocDetails.setDiscount(custChargeDetails.getDiscount());
        }
        debitDocDetails.setTotalamount(debitDocDetails.getSubtotal() - debitDocDetails.getDiscount() + debitDocDetails.getTax() + (debitDocDetails.getInstallmentInterest() != null ? debitDocDetails.getInstallmentInterest() : 0));

        return debitDocDetails;
    }

    public LocalDate calculateNextInstallmentDate(LocalDate current, String frequency) {
        if (current == null || frequency == null) return null;

        switch (frequency.toUpperCase()) {
            case "MONTHLY":
                return current.plusMonths(1);
            case "QUARTERLY":
                return current.plusMonths(3);
            case "ANNUALLY":
                return current.plusYears(1);
            default:
                throw new IllegalArgumentException("Unknown installment frequency: " + frequency);
        }
    }

}
