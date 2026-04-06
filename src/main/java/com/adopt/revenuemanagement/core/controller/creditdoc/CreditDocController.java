package com.adopt.revenuemanagement.core.controller.creditdoc;

import com.adopt.revenuemanagement.core.constants.*;
import com.adopt.revenuemanagement.core.dto.common.GenericDataDTO;
import com.adopt.revenuemanagement.core.dto.common.PaginationRequestDTO;
import com.adopt.revenuemanagement.core.dto.customer.CustPayDTOMessage;
import com.adopt.revenuemanagement.core.dto.customer.CustomerVoucherDTO;
import com.adopt.revenuemanagement.core.dto.invoice.RecordPaymentPojo;
import com.adopt.revenuemanagement.core.dto.invoice.WriteOffRequestDTO;
import com.adopt.revenuemanagement.core.exceptions.CustomValidationException;
import com.adopt.revenuemanagement.core.repository.ledger.CreditDocRepository;
import com.adopt.revenuemanagement.core.security.spring.SpringContext;
import com.adopt.revenuemanagement.core.service.ledger.CreditDocService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping(UrlConstants.BASE_API_URL)

public class CreditDocController {

    private static String MODULE = " [CreditDocController] ";

    @Autowired
    private CreditDocRepository creditDocRepository;


    @Autowired
    CreditDocService creditDocService;

    private static final Logger logger = LoggerFactory.getLogger(CreditDocController.class);

    @PostMapping(value = "/getWithdrawPayments/{customerId}")
    public GenericDataDTO voidInvoice(@PathVariable(name = "customerId") Integer customerId, @RequestBody PaginationRequestDTO paginationRequestDTO) {
        Integer RESP_CODE = APIConstants.FAIL;
        MDC.put("type", "Fetch");
        GenericDataDTO genericDataDTO = new GenericDataDTO();
        try {
            logger.info("Fetching All payments for customer id " + customerId + "  : Response : {{}}", genericDataDTO.getResponseCode());
            genericDataDTO.setDataList(creditDocService.getWithdrawPayments(customerId,paginationRequestDTO));
            genericDataDTO.setResponseCode(HttpStatus.OK.value());
            genericDataDTO.setResponseMessage("Successfully");
        } catch (CustomValidationException ce) {
            genericDataDTO.setResponseCode(ce.getErrCode());
            genericDataDTO.setResponseMessage(ce.getMessage());
            logger.error("Unable fetching all payments for customer id " + customerId +"  :   Response : {{};error{};exception:{}}", genericDataDTO.getResponseCode(), genericDataDTO.getResponseCode(), ce.getMessage());
        } catch (Exception e) {
            genericDataDTO.setResponseCode(APIConstants.INTERNAL_SERVER_ERROR);
            genericDataDTO.setResponseMessage(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
            logger.error("Unable fetching all payments for customer id " + customerId +"  :   Response : {{};error{};exception:{}}", genericDataDTO.getResponseCode(), genericDataDTO.getResponseCode(), e.getMessage());
        }
        MDC.remove("type");
        return genericDataDTO;
    }

    @PostMapping("/withdraw/payment")
    public ResponseEntity<?> createRecordPayment(@RequestBody RecordPaymentPojo pojo) throws Exception {
        MDC.put("type", "Crete");
        Integer RESP_CODE = APIConstants.FAIL;
        HashMap<String, Object> response = new HashMap<>();
        try {
            CreditDocService creditDocService = SpringContext.getBean(CreditDocService.class);
            creditDocService.validateRequest(pojo, CommonConstants.OPERATION_ADD);
            pojo = creditDocService.withDrawal(pojo, true, false, false);
            response.put("recordpayment", pojo);
            RESP_CODE = APIConstants.SUCCESS;
      } catch (CustomValidationException ce) {
            ce.printStackTrace();
            RESP_CODE = ce.getErrCode();
            response.put(APIConstants.ERROR_TAG, ce.getMessage());
            logger.error("Unable to createRecordPayment  for " + pojo.getCustomerid() + " :  request: { From : {}}; Response : {{}};Error :{} ;Exception:{}", MODULE, RESP_CODE, response, ce.getStackTrace());
        }catch (DataIntegrityViolationException dive) {
            RESP_CODE = HttpStatus.CONFLICT.value();
            String errorMessage = extractConstraintMessage(dive);
            response.put(APIConstants.ERROR_TAG, errorMessage);
            logger.error(
                    LogConstants.REQUEST_FOR + pojo.getType() +
                    LogConstants.LOG_STATUS + LogConstants.LOG_FAILED +
                    LogConstants.LOG_ERROR + errorMessage +
                    LogConstants.LOG_STATUS_CODE + RESP_CODE);
        }  catch (Exception ex) {
            ex.printStackTrace();
            RESP_CODE = HttpStatus.EXPECTATION_FAILED.value();
            response.put(APIConstants.ERROR_TAG, HttpStatus.EXPECTATION_FAILED.getReasonPhrase());
            logger.error("Unable to createRecordPayment  for " + pojo.getCustomerid() + " :  request: { From : {}}; Response : {{}};Error :{} ;Exception:{}", MODULE, RESP_CODE, response, ex.getStackTrace());
        }
        MDC.remove("type");
        return apiResponse(RESP_CODE, response, null);
    }
    private String extractConstraintMessage(DataIntegrityViolationException dive) {
        Throwable cause = dive.getCause();
        while (cause != null) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException) {
                return "Reference No Already exists.";
            }
            cause = cause.getCause();
        }
        return "Data integrity violation occurred.";
    }
    public ResponseEntity<?> apiResponse(Integer responseCode, HashMap<String, Object> response, Page page) {
        String SUBMODULE = MODULE + " [apiResponse()] ";
        try {
            response.put("timestamp", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSSS").format(LocalDateTime.now()));
            response.put("status", responseCode);

            if (null != page) {
                response.put("pageDetails", setPaginationDetails(page));
            }

            if (responseCode.equals(APIConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else if (responseCode.equals(APIConstants.FAIL)) {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else if (responseCode.equals(APIConstants.INTERNAL_SERVER_ERROR)) {
                return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
            } else if (responseCode.equals(APIConstants.NOT_FOUND)) {
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            } else if (responseCode.equals(HttpStatus.UNAUTHORIZED.value())) {
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            } else {
                return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (response == null) {
                response = new HashMap<>();
            }
            response.put("status", APIConstants.INTERNAL_SERVER_ERROR);
            response.put(APIConstants.ERROR_TAG, e.getStackTrace());

            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public PaginationDetails setPaginationDetails(Page page) {
        PaginationDetails pageDetails = new PaginationDetails();
        pageDetails.setTotalPages(page.getTotalPages());
        pageDetails.setTotalRecords(page.getTotalElements());
        pageDetails.setTotalRecordsPerPage(page.getNumberOfElements());
        pageDetails.setCurrentPageNumber(page.getNumber() + 1);
        return pageDetails;
    }

    @PostMapping("/addamouttowallet")
    public ResponseEntity<?> addamoutToWallet(@RequestBody CustomerVoucherDTO pojo) throws Exception {
        MDC.put("type", "Crete");
        Integer RESP_CODE = APIConstants.FAIL;
        HashMap<String, Object> response = new HashMap<>();
        try {
             creditDocService.addToWallet(pojo);
            response.put("recordpayment", pojo);
            RESP_CODE = APIConstants.SUCCESS;
        } catch (CustomValidationException ce) {
            ce.printStackTrace();
            RESP_CODE = ce.getErrCode();
            response.put(APIConstants.ERROR_TAG, ce.getMessage());
            logger.error("Unable to createRecordPayment  for " + pojo.getCustId() + " :  request: { From : {}}; Response : {{}};Error :{} ;Exception:{}", MODULE, RESP_CODE, response, ce.getStackTrace());
        } catch (Exception ex) {
            ex.printStackTrace();
            RESP_CODE = HttpStatus.EXPECTATION_FAILED.value();
            response.put(APIConstants.ERROR_TAG, HttpStatus.EXPECTATION_FAILED.getReasonPhrase());
            logger.error("Unable to createRecordPayment  for " + pojo.getCustId() + " :  request: { From : {}}; Response : {{}};Error :{} ;Exception:{}", MODULE, RESP_CODE, response, ex.getStackTrace());
        }
        MDC.remove("type");
        return apiResponse(RESP_CODE, response, null);
    }
    @PostMapping(value = "/writeOffByDebitDocId", consumes = MediaType.APPLICATION_JSON_VALUE)
    public GenericDataDTO writeOffByDebitDocId(@RequestBody WriteOffRequestDTO request) {
        logger.info("********** Inside writeOffByDebitDocId method **********");
        MDC.put("type", "Fetch");
        GenericDataDTO genericDataDTO = new GenericDataDTO();
        try {
            return creditDocService.writeOffByDebitDocId(request);
        } catch (Exception ex) {
            genericDataDTO.setResponseMessage(HttpStatus.EXPECTATION_FAILED.getReasonPhrase());
            genericDataDTO.setResponseCode(HttpStatus.EXPECTATION_FAILED.value());
        }
        MDC.remove("type");
        return genericDataDTO;
    }


    @PostMapping("/recordPaymentStatusByInvoiceIds")
    public GenericDataDTO recordPaymentStatusByInvoiceIds(@RequestBody RecordPaymentPojo request) {
        GenericDataDTO dataDTO = new GenericDataDTO();
        try {
            if(request.getInvoiceId()==null || request.getInvoiceId().isEmpty()) throw new CustomValidationException(APIConstants.FAIL,"invoiceIds Can't be null",null);
            List<String> pendingInvoices = creditDocService.getPendingInvoiceIds(request.getInvoiceId(),request.getCustomerid());
            if(!pendingInvoices.isEmpty()) {
                dataDTO.setResponseMessage("Payment for this Invoice Number : " + pendingInvoices + " has already been Collected. Reprocessing the invoice may lead to duplicate financial adjustments. Do you want to proceed?");
                dataDTO.setDataList(pendingInvoices);
                dataDTO.setResponseCode(HttpStatus.OK.value());
            }else {
                dataDTO.setResponseMessage("No prior payment records found for the selected invoices. You may proceed with processing the payment.");
                dataDTO.setResponseCode(HttpStatus.NO_CONTENT.value());
            }
        } catch (Exception ex) {
            dataDTO.setResponseCode(HttpStatus.EXPECTATION_FAILED.value());
            dataDTO.setResponseMessage(ex.getMessage());
            ex.printStackTrace();
            logger.error("Record Payment Status By InvoiceIds failed | InvoiceIds: {} | CustomerId: {} | Error: {}", request.getInvoiceId(), request.getCustomerid(), ex.getMessage(), ex);
        }
        return dataDTO;
    }
    @GetMapping("/recordPaymentStatusByInvoiceId")
    public GenericDataDTO recordPaymentStatusByInvoiceId(@RequestParam(value = "invoiceId") Integer invoiceId,@RequestParam(value = "custId") Integer custId) {
        boolean flag=false;
        GenericDataDTO dataDTO=new GenericDataDTO();
        try {
            if(invoiceId==null) throw new CustomValidationException(APIConstants.FAIL,"invoiceId Can't be null",null);
            flag = creditDocService.getRecordPaymentStatusByInvoiceId(invoiceId,custId);
            if (flag==true) dataDTO.setResponseMessage("Record Payment Status For this InvoiceId Found Successfully");
            else  dataDTO.setResponseMessage("Record Payment Status For this InvoiceId Not Found");
            dataDTO.setResponseCode(HttpStatus.OK.value());
            dataDTO.setData(flag);
        } catch (Exception ex) {
            dataDTO.setData(false);
            dataDTO.setResponseCode(HttpStatus.EXPECTATION_FAILED.value());
            ex.printStackTrace();
            logger.error(LogConstants.REQUEST_FROM + LogConstants.REQUEST_FOR + " record Payment Status By InvoiceId : "+invoiceId+" ;" + LogConstants.REQUEST_BY  + LogConstants.LOG_STATUS + LogConstants.LOG_FAILED + LogConstants.LOG_ERROR + ex.getMessage() + LogConstants.LOG_STATUS_CODE);
        }
        return dataDTO;
    }
}
