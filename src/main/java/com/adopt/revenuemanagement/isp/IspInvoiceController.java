package com.adopt.revenuemanagement.isp;


import brave.Tracer;
import brave.propagation.TraceContext;
import com.adopt.revenuemanagement.autoassign.AutoRenewOrAddonPlanController;
import com.adopt.revenuemanagement.core.constants.APIConstants;
import com.adopt.revenuemanagement.core.constants.LogConstants;
import com.adopt.revenuemanagement.core.constants.UrlConstants;
import com.adopt.revenuemanagement.core.controller.common.ApiBaseController;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.core.exceptions.CustomValidationException;
import com.adopt.revenuemanagement.core.repository.customer.CustomersRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocDetailRepository;
import com.adopt.revenuemanagement.core.repository.debit.DebitDocRepository;
import com.adopt.revenuemanagement.core.security.dto.LoggedInUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.http.MediaType;

import static com.adopt.revenuemanagement.core.util.ResponseUtil.setPaginationDetails;

@RestController
@RequestMapping(UrlConstants.BASE_API_URL)
public class IspInvoiceController extends ApiBaseController {

    private static final String MODULE = " [IspInvoiceController] ";

    @Autowired
    private Tracer tracer;

    @Autowired
    private IspInvoiceService ispInvoiceService;

    @Autowired
    private CustomersRepository customersRepository;
    @Autowired
    private DebitDocRepository debitDocRepository;
    @Autowired
    private DebitDocDetailRepository debitDocDetailRepository;

    private static final Logger logger = LoggerFactory.getLogger(AutoRenewOrAddonPlanController.class);

    @PostMapping("/createCustChargeOverride")
    public ResponseEntity<?> createCustChargeOverride(@RequestBody CustChargeOverrideDTO custChargeOverrideDTO, HttpServletRequest request) throws Exception {
        HashMap<String, Object> response = new HashMap<>();
        TraceContext traceContext = tracer.currentSpan().context();
        MDC.put("type", "Create");
        MDC.put("userName", getLoggedInUser().getUsername());
        MDC.put(LogConstants.TRACE_ID, request.getHeader(LogConstants.TRACE_ID));
        MDC.put("spanId", traceContext.spanIdString());

        Integer responseCode = APIConstants.FAIL;
        try {
            DebitDocument debitDocument = ispInvoiceService.createIspInvoice(custChargeOverrideDTO);

            if (debitDocument != null){
                responseCode = APIConstants.SUCCESS;
                response.put("status", APIConstants.SUCCESS);
                response.put("debitDocument", debitDocument);
            } else {
                responseCode = APIConstants.NO_CONTENT;
                response.put("status", APIConstants.NO_CONTENT);
                response.put("Message","Customer Invoices not found for the ISP Billing");
            }

//            if (custChargeOverrideDTO != null) {
//                List<DebitDocDetails> debitDocDetailsList = new ArrayList<>();
//                DebitDocument debitDocument = new DebitDocument();
//                DebitDocDetails debitDocDetails = new DebitDocDetails();
//                for (CustChargeDetailsPojo custChargeDetailsPojo : custChargeOverrideDTO.getCustChargeDetailsPojoList()) {
//                    debitDocDetails = ispInvoiceService.setDebitDocDetails(custChargeOverrideDTO, customers, custChargeDetailsPojo);
//                    debitDocDetailsList.add(debitDocDetails);
//                }
//
//                if (!CollectionUtils.isEmpty(debitDocDetailsList)) {
//                    responseCode = APIConstants.SUCCESS;
//                    debitDocument = ispInvoiceService.setDebitDocBasicDetails(custChargeOverrideDTO, debitDocument, debitDocDetailsList, customers);
//                    logger.warn("Invoice Details startDate: " + debitDocument.getStartdate() + " endDate: " + debitDocument.getEndate());
//                }
//                debitDocument = debitDocRepository.save(debitDocument);
//                for (DebitDocDetails details : debitDocDetailsList) {
//                    details.setDebitdocumentid(debitDocument.getId()); // or setDebitdocumentid(debitDocument.getId()) if using ID
//                }
//                debitDocDetailRepository.saveAll(debitDocDetailsList);
//                ispInvoiceService.updateDebitDocDetailsForMvnoInoivce(custChargeOverrideDTO.getDebitDocDetailIds(), debitDocument.getId());
//
//
//                response.put("status", responseCode);
//                response.put("debitDocument", debitDocument);
//
//            }

        } catch (CustomValidationException ce) {
            //		ApplicationLogger.logger.error(MODULE + ce.getStackTrace(), ce);
            ce.printStackTrace();
            responseCode = ce.getErrCode();
            response.put(APIConstants.ERROR_TAG, ce.getMessage());
            logger.error(LogConstants.REQUEST_FROM + request.getHeader("requestFrom") + LogConstants.REQUEST_FOR + "create customer ChargeOverride" + LogConstants.LOG_BY_NAME + custChargeOverrideDTO.getPaymentOwner() + LogConstants.REQUEST_BY + getLoggedInUser().getUsername() + LogConstants.LOG_STATUS + LogConstants.LOG_FAILED + LogConstants.LOG_ERROR + ce.getMessage() + LogConstants.LOG_STATUS_CODE + responseCode);
        } catch (Exception ex) {
            //		ApplicationLogger.logger.error(MODULE + ex.getStackTrace(), ex);
            ex.printStackTrace();
            responseCode = HttpStatus.EXPECTATION_FAILED.value();
            response.put(APIConstants.ERROR_TAG, HttpStatus.EXPECTATION_FAILED.getReasonPhrase());
            response.put(APIConstants.MESSAGE, ex.getStackTrace());
            logger.error(LogConstants.REQUEST_FROM + request.getHeader("requestFrom") + LogConstants.REQUEST_FOR + "create customer ChargeOverride" + LogConstants.LOG_BY_NAME + custChargeOverrideDTO.getPaymentOwner() + LogConstants.REQUEST_BY + getLoggedInUser().getUsername() + LogConstants.LOG_STATUS + LogConstants.LOG_FAILED + LogConstants.LOG_ERROR + ex.getMessage() + LogConstants.LOG_STATUS_CODE + responseCode);
        }

        return apiResponse(responseCode, response);
    }

    public LoggedInUser getLoggedInUser() {
        LoggedInUser user = null;
        try {
            SecurityContext securityContext = SecurityContextHolder.getContext();
            if (null != securityContext.getAuthentication()) {
                user = ((LoggedInUser) securityContext.getAuthentication().getPrincipal());
            }
        } catch (Exception e) {
            user = null;
        }
        return user;
    }




}
