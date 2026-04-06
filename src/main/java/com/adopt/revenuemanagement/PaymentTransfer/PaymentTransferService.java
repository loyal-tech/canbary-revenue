package com.adopt.revenuemanagement.PaymentTransfer;

import com.adopt.revenuemanagement.core.constants.CommonConstants;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.dto.common.GenericDataDTO;
import com.adopt.revenuemanagement.core.dto.common.PaginationRequestDTO;
import com.adopt.revenuemanagement.core.dto.invoice.RecordPaymentPojo;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDocument;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDocumentDTOForAdjustment;
import com.adopt.revenuemanagement.core.entity.ladger.CustomerLedgerDtls;
import com.adopt.revenuemanagement.core.exceptions.CustomValidationException;
import com.adopt.revenuemanagement.core.repository.customer.CustomersRepository;
import com.adopt.revenuemanagement.core.repository.ledger.CreditDocRepository;
import com.adopt.revenuemanagement.core.repository.ledger.CustomerLedgerDtlsRepository;
import com.adopt.revenuemanagement.core.service.common.TransactionUtil;
import com.adopt.revenuemanagement.core.service.ledger.CreditDocService;
import com.adopt.revenuemanagement.productmanagement.childcustomer.repo.ChildCustomerRepo;
import com.adopt.revenuemanagement.productmanagement.parentchildmapping.ParentChildMappingRel;
import com.adopt.revenuemanagement.productmanagement.parentchildmapping.ParentChildMappingRepo;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class PaymentTransferService {


    @Autowired
    private CreditDocService creditDocService;

    @Autowired
    private CreditDocRepository creditDocRepository;

    @Autowired
    private CustomersRepository customersRepository;

    @Autowired
    private PaymentTransferAuditRepository paymentTransferAuditRepository;

    @Autowired
    private CustomerLedgerDtlsRepository customerLedgerDtlsRepository;

    @Autowired
    private ParentChildMappingRepo parentChildMappingRepo;

    @Autowired
    private ChildCustomerRepo childCustomerRepo;

    @Autowired
    private TransactionUtil transactionUtil;


    public void transferAmount(PaymentTransferDTO paymentTransferDTO) throws Exception {
        CreditDocument creditDocument = createTransferPayment(paymentTransferDTO);
    }

    public void verifyTransfer(PaymentTransferDTO paymentTransferDTO){
        if(paymentTransferDTO.getAmount() == null || paymentTransferDTO.getAmount() <= 0.1){
            throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Amount should be more than 0 to proceed.",null);
        }
        if(paymentTransferDTO.getMainCustomerId() == null){
            throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED,"User Id must be needed for transfer",null);
        }
        if(paymentTransferDTO.getFromParentCustomerId() != null && paymentTransferDTO.getToParentCustomerId() != null){
            throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED,"Transfers between two parent customers are not allowed.",null);
        }
        if((paymentTransferDTO.fromChildCustomerId != null || paymentTransferDTO.getFromParentCustomerId() != null)
                && paymentTransferDTO.getToParentCustomerId() == null
                && paymentTransferDTO.getToChildCustomerId() == null){
            throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Please enter receiver customer.",null);
        }

        if((paymentTransferDTO.getToParentCustomerId() != null || paymentTransferDTO.getToChildCustomerId() != null)
                && paymentTransferDTO.getFromChildCustomerId() == null
                && paymentTransferDTO.getFromParentCustomerId() == null){
            throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Please enter sender customer.",null);
        }

        boolean sameParent = paymentTransferDTO.getFromParentCustomerId() != null &&
                paymentTransferDTO.getFromParentCustomerId().equals(paymentTransferDTO.getToParentCustomerId());

        boolean sameChild = paymentTransferDTO.getFromChildCustomerId() != null &&
                paymentTransferDTO.getFromChildCustomerId().equals(paymentTransferDTO.getToChildCustomerId());


        if(sameParent || sameChild){
            throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Sender and receiver can't both be same.",null);
        }
        if(paymentTransferDTO.getFromParentCustomerId() != null) {
            Double parentwallet = customerLedgerDtlsRepository.findWalletAmt(paymentTransferDTO.getFromParentCustomerId());
            if(parentwallet <= 0){
                throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Wallet amount must be greater than 0",null);

            }
            Double diffrence = paymentTransferDTO.getAmount() - parentwallet;
            if(diffrence > 0.1){
                throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Transfer must be less than wallet amount.",null);
            }
        }
        if(paymentTransferDTO.getFromChildCustomerId() != null) {
            Double childwallet = customerLedgerDtlsRepository.findwalletAmountById(paymentTransferDTO.getFromChildCustomerId());
            if(childwallet == null || childwallet <= 0){
                throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Wallet amount must be greater than 0.",null);

            }
            if(childwallet != null && childwallet < paymentTransferDTO.getAmount()){
                throw new CustomValidationException(HttpStatus.SC_EXPECTATION_FAILED , "Transfer must be less than wallet amount.",null);
            }
        }
    }

    public CreditDocument createTransferPayment(PaymentTransferDTO paymentTransferDTO) throws Exception {
        String referenceNo = generateTransferRef(paymentTransferDTO);
        RecordPaymentPojo recordPaymentPojo = creditDocService.createPaymentForTransfer(paymentTransferDTO.getMainCustomerId() , referenceNo , paymentTransferDTO.getAmount());
        Customers customers = customersRepository.findCustomerDataByIdForPayment(paymentTransferDTO.getMainCustomerId());
        CreditDocument creditDocument  = creditDocService.saveAuto(recordPaymentPojo, false, false, false, customers.getMvnoId(), customers.getPartner(), null , false , customers.getId(), customers.getUsername(),true);
        creditDocument.setStatus("approved");
        if(paymentTransferDTO.getFromParentCustomerId() != null) {
            creditDocument.setFromId(paymentTransferDTO.getFromParentCustomerId());
        }
        else{
            creditDocument.setFromId(paymentTransferDTO.getFromChildCustomerId());
        }
        if(paymentTransferDTO.getToParentCustomerId() != null) {
            creditDocument.setToId(paymentTransferDTO.getToParentCustomerId());
        }
        else{
            creditDocument.setToId(paymentTransferDTO.getToChildCustomerId());
        }
        removeAmountFromOldCreditDocument(paymentTransferDTO);
        if(paymentTransferDTO.getFromChildCustomerId() != null && paymentTransferDTO.getToParentCustomerId() != null){
            creditDocument.setType(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_UP);
            creditDocument.setRemarks(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_UP);
            creditDocument.setPaytype(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_UP);
            creditDocument.setPaymode(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_UP);
        }
        else if(paymentTransferDTO.getFromParentCustomerId() != null && paymentTransferDTO.getToChildCustomerId() != null){
            creditDocument.setType(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_DOWN);
            creditDocument.setRemarks(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_DOWN);
            creditDocument.setPaytype(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_DOWN);
            creditDocument.setPaymode(CommonConstants.CREDIT_DOC_STATUS.TRANSFER_DOWN);
        }
        creditDocRepository.save(creditDocument); /**Save status here for approval**/
        addLedgerForTransfer(paymentTransferDTO , creditDocument);
        savePaymentTransferAudit(paymentTransferDTO);
        return creditDocument;
    }

    public  String generateTransferRef(PaymentTransferDTO paymentTransferDTO) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        return "TRF_"+paymentTransferDTO.getMainCustomerId()+"_"+ timestamp;
    }

    public PaymentTransferAudit generatePaymentTransferAuditDTO(PaymentTransferDTO paymentTransferDTO){
        PaymentTransferAudit paymentTransferAudit = new PaymentTransferAudit();
        paymentTransferAudit.setAmount(paymentTransferDTO.getAmount());
        paymentTransferAudit.setMainCustomerId(paymentTransferDTO.getMainCustomerId());
        if(paymentTransferDTO.getFromChildCustomerId() != null){
            paymentTransferAudit.setFromChildCustId(paymentTransferDTO.getFromChildCustomerId());
        }
        if(paymentTransferDTO.getToChildCustomerId() != null){
            paymentTransferAudit.setToChildCustId(paymentTransferDTO.getToChildCustomerId());
        }
        if(paymentTransferDTO.getFromParentCustomerId() != null){
            paymentTransferAudit.setFromParentCustId(paymentTransferDTO.getFromParentCustomerId());
        }
        if(paymentTransferDTO.getToParentCustomerId() != null){
            paymentTransferAudit.setToParentCustId(paymentTransferDTO.getToParentCustomerId());
        }
        return  paymentTransferAudit;
    }

    public void savePaymentTransferAudit(PaymentTransferDTO paymentTransferDTO){
        PaymentTransferAudit paymentTransferAudit = generatePaymentTransferAuditDTO(paymentTransferDTO);
        paymentTransferAuditRepository.save(paymentTransferAudit);
    }

    public void addLedgerForTransfer(PaymentTransferDTO paymentTransferDTO,CreditDocument creditDocument){
        /**For from wallet ledger**/
        CustomerLedgerDtls fromCustomerLedgerDtls = new CustomerLedgerDtls();
        fromCustomerLedgerDtls.setAmount(paymentTransferDTO.getAmount());
     //   fromCustomerLedgerDtls.setCustomer(creditDocument.getCustomer());
        fromCustomerLedgerDtls.setAmount(creditDocument.getAmount());
        if(paymentTransferDTO.getFromChildCustomerId() != null){
            fromCustomerLedgerDtls.setFromId(paymentTransferDTO.getFromChildCustomerId());
        }
        if(paymentTransferDTO.getFromParentCustomerId() != null){
            fromCustomerLedgerDtls.setCustomer(creditDocument.getCustomer());
        }
        fromCustomerLedgerDtls.setCreditdocid(creditDocument.getId());
        fromCustomerLedgerDtls.setTranscategory(Constants.CUSTOMER_LEDGER.TRANS_CATEGORY_TRANSFER);
        fromCustomerLedgerDtls.setTranstype("DR");
        fromCustomerLedgerDtls.setDescription("Outgoing transfer");
        customerLedgerDtlsRepository.save(fromCustomerLedgerDtls);
        /**For To wallet ledger**/
        CustomerLedgerDtls toCustomerLedgerDtls = new CustomerLedgerDtls();
        toCustomerLedgerDtls.setAmount(paymentTransferDTO.getAmount());
     //   toCustomerLedgerDtls.setCustomer(creditDocument.getCustomer());
        toCustomerLedgerDtls.setAmount(creditDocument.getAmount());
        if(paymentTransferDTO.getToChildCustomerId() != null){
            toCustomerLedgerDtls.setToId(paymentTransferDTO.getToChildCustomerId());
        }
        if(paymentTransferDTO.getToParentCustomerId() != null){
            toCustomerLedgerDtls.setCustomer(creditDocument.getCustomer());
        }
        toCustomerLedgerDtls.setCreditdocid(creditDocument.getId());
        toCustomerLedgerDtls.setTranscategory(Constants.CUSTOMER_LEDGER.TRANS_CATEGORY_TRANSFER);
        toCustomerLedgerDtls.setTranstype("CR");
        toCustomerLedgerDtls.setDescription("Incoming transfer");
        customerLedgerDtlsRepository.save(toCustomerLedgerDtls);
        /**Add main ledger entry for transaction**/
        if(paymentTransferDTO.getFromChildCustomerId() != null && paymentTransferDTO.getToChildCustomerId() != null) {
            CustomerLedgerDtls mainCustomerLedgerDtls = new CustomerLedgerDtls();
            mainCustomerLedgerDtls.setCustomer(creditDocument.getCustomer());
            mainCustomerLedgerDtls.setAmount(creditDocument.getAmount());
            mainCustomerLedgerDtls.setCreditdocid(creditDocument.getId());
            mainCustomerLedgerDtls.setTranscategory(Constants.CUSTOMER_LEDGER.TRANS_CATEGORY_TRANSFER);
            mainCustomerLedgerDtls.setTranstype("TR");
            mainCustomerLedgerDtls.setDescription("Transfer between child");
            customerLedgerDtlsRepository.save(mainCustomerLedgerDtls);
        }

    }
    public GenericDataDTO getPaginatedAuditLog(PaginationRequestDTO paginationRequestDTO,Integer custId) {
        if(paginationRequestDTO.getPage() >= 1){
            paginationRequestDTO.setPage(paginationRequestDTO.getPage() - 1);
        }
        Pageable pageable = PageRequest.of(paginationRequestDTO.getPage(), paginationRequestDTO.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
        Page<PaymentTransferAudit> audits = paymentTransferAuditRepository.getPaymentAuditByCustomerAudit(custId,pageable);
        GenericDataDTO genericDataDTO = new GenericDataDTO();
        List<PaymentAuditDTO> mappedList = audits.stream()
                .map(audit -> PaymentAuditDTO.builder()
                        .fromName(resolveName(audit.getFromParentCustId(), audit.getFromChildCustId(),custId))
                        .toName(resolveName(audit.getToParentCustId(), audit.getToChildCustId(),custId))
                        .amount(audit.getAmount())
                        .createdDate(audit.getCreatedDate())
                        .build())
                .collect(Collectors.toList());
        genericDataDTO = convertPagableResponseToGenericDataDTO(audits , mappedList);
        return genericDataDTO;

    }



    private String resolveName(Integer parentId, Integer childId,Integer mainCustId) {
        if (parentId != null) {
            return customersRepository.findCustomerDataByIdForPayment(parentId)
                    .getCustname();
        } else if (childId != null) {
            return parentChildMappingRepo.findByChildAndParentCustomer(Long.valueOf(childId), mainCustId.longValue())
                    .map(ParentChildMappingRel::getChildFirstName)
                    .orElse("Child#" + childId);
        }
        return "N/A";
    }

    public  GenericDataDTO convertPagableResponseToGenericDataDTO(Page<PaymentTransferAudit> paginationList,List<PaymentAuditDTO> paymentAuditDTOList){
        GenericDataDTO genericDataDTO = new GenericDataDTO();
        genericDataDTO.setDataList(paymentAuditDTOList);
        genericDataDTO.setResponseCode(org.springframework.http.HttpStatus.OK.value());
        genericDataDTO.setResponseMessage(org.springframework.http.HttpStatus.OK.getReasonPhrase());
        genericDataDTO.setTotalRecords(paginationList.getTotalElements());
        genericDataDTO.setPageRecords(paginationList.getNumberOfElements());
        genericDataDTO.setCurrentPageNumber(paginationList.getNumber() + 1);
        genericDataDTO.setTotalPages(paginationList.getTotalPages());
        return genericDataDTO;
    }


    public void removeAmountFromOldCreditDocument(PaymentTransferDTO paymentTransferDTO) throws ExecutionException, InterruptedException {
        ArrayList<Integer> fromIds = new ArrayList<>();
        ArrayList<Integer> parentIds = new ArrayList<>();
        if(paymentTransferDTO.getFromChildCustomerId() != null){
            fromIds.add(paymentTransferDTO.getFromChildCustomerId());
        }
        else{
            parentIds.add(paymentTransferDTO.getToParentCustomerId());
        }

        List<String> statusList = Arrays.asList(Constants.PAYMENT_STATUS_APPROVED, Constants.CREDIT_DOC_STATUS.PARTIAL_ADJUSTED);
        List<String> paymentTypeList = Arrays.asList(Constants.PAYMENT_TYPE , Constants.TRANS_CREDIT_NOTE,CommonConstants.CREDIT_DOC_STATUS.TRANSFERRED,CommonConstants.CREDIT_DOC_STATUS.TRANSFER_UP , CommonConstants.CREDIT_DOC_STATUS.CHILD_PAY , CommonConstants.CREDIT_DOC_STATUS.TRANSFER_DOWN);
        List<String> payTypeList = Arrays.asList(Constants.CREDIT_DOC_STATUS.ADVANCE_PAYMENT , Constants.CREDIT_DOC_TYPE_CREDITNOTE, Constants.CREDIT_DOC_STATUS.INVOICE,CommonConstants.CREDIT_DOC_STATUS.TRANSFERRED,CommonConstants.CREDIT_DOC_STATUS.TRANSFER_UP , CommonConstants.CREDIT_DOC_STATUS.CHILD_PAY , CommonConstants.CREDIT_DOC_STATUS.TRANSFER_DOWN);

        // Fetch credit & debit documents in parallel
        CompletableFuture<List<CreditDocumentDTOForAdjustment>> creditFuture = CompletableFuture.supplyAsync(() ->
                creditDocRepository.findAllByInAndPaytypeIgnoreCaseAndStatusInAndTypeIgnoreCase(fromIds,parentIds
                        , payTypeList, statusList, paymentTypeList
                )
        );
        int creditIndex = 0;
        List<Integer> fullyAdjustedCreditIds = new ArrayList<>();
        List<Integer> partiallyAdjustedCreditIds = new ArrayList<>();
        List<CreditDocumentDTOForAdjustment> creditDocs = creditFuture.get();

        double transferAmount = paymentTransferDTO.getAmount();
        double amountToAdjust = transferAmount;


        while (creditIndex < creditDocs.size() && amountToAdjust > 0) {
            CreditDocumentDTOForAdjustment creditDoc = creditDocs.get(creditIndex);

            if (creditDoc.getAdjustedAmount() == null) {
                creditDoc.setAdjustedAmount(0.0);
            }

            double remainingCredit = creditDoc.getAmount() - creditDoc.getAdjustedAmount();

            if (remainingCredit <= 0) {
                creditIndex++; // Already adjusted fully
                continue;
            }

            if (amountToAdjust >= remainingCredit) {
                // Can fully adjust this credit doc
                creditDoc.setAdjustedAmount(creditDoc.getAmount());
                creditDoc.setStatus(CommonConstants.CREDIT_DOC_STATUS.FULLY_ADJUSTED);
                fullyAdjustedCreditIds.add(creditDoc.getId());
                amountToAdjust -= remainingCredit;
            } else {
                // Partial adjustment
                creditDoc.setAdjustedAmount(creditDoc.getAdjustedAmount() + amountToAdjust);
                creditDoc.setStatus(CommonConstants.CREDIT_DOC_STATUS.PARTIAL_ADJUSTED);
                partiallyAdjustedCreditIds.add(creditDoc.getId());
                amountToAdjust = 0; // All used
            }

            creditIndex++;
        }

        transactionUtil.updateCreditDocuments(creditDocs);
        transactionUtil.markCreditsAsFullyAdjusted(fullyAdjustedCreditIds);
        transactionUtil.markCreditsAsPartiallyAdjusted(partiallyAdjustedCreditIds);

    }
}

