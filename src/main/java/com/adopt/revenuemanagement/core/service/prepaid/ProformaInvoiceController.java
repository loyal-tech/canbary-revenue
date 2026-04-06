package com.adopt.revenuemanagement.core.service.prepaid;


import brave.Tracer;
import brave.propagation.TraceContext;
import com.adopt.revenuemanagement.core.constants.Constants;
import com.adopt.revenuemanagement.core.constants.MenuConstants;
import com.adopt.revenuemanagement.core.constants.UrlConstants;
import com.adopt.revenuemanagement.core.dto.common.GenericDataDTO;
import com.adopt.revenuemanagement.core.dto.common.ResponseObject;
import com.adopt.revenuemanagement.core.dto.customer.PlanAndChargeRequest;
import com.adopt.revenuemanagement.core.dto.customer.ProformaDebitDocumentDTO;
import com.adopt.revenuemanagement.core.entity.customers.CustChargeDetails;
import com.adopt.revenuemanagement.core.entity.customers.CustPlanMappping;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.entity.debitdoc.*;
import com.adopt.revenuemanagement.core.repository.debit.ProfomaDebitDocDetailsRepository;
import com.adopt.revenuemanagement.core.repository.debit.ProfomaDebitDocRepository;
import com.adopt.revenuemanagement.core.security.spring.SpringContext;
import com.adopt.revenuemanagement.kafka.KafkaMessageData;
import com.adopt.revenuemanagement.productmanagement.Charge.domain.Charge;
import com.adopt.revenuemanagement.rabbitmq.messages.CustomerBillingMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;


@RestController
@RequestMapping(UrlConstants.BASE_API_URL)
public class ProformaInvoiceController {
    private final Logger logger = LoggerFactory.getLogger(ProformaInvoiceController.class);

    @Autowired
    Tracer tracer;
    @Autowired
    ProfomaDebitDocDetailsRepository profomaDebitDocDetailsRepository;
    @Autowired
    ProformaInvoiceService proformaInvoiceService;
    @Autowired
    ProfomaDebitDocRepository profomaDebitDocRepository;

    @PostMapping(value = "/ProformaInvoice")
    public  ResponseEntity<GenericDataDTO> processMessageApi(@RequestBody PlanAndChargeRequest request) {
        DebitDocument debitDocument = null;
        GenericDataDTO response = new GenericDataDTO();
        ProformaDebitDocument proformaDebitDocument=null;
        CustomerBillingMessage message = new CustomerBillingMessage();
        Map<String, Object> data = new HashMap<>();
        data.put("currentUserLoggedInId",proformaInvoiceService.getLoggedInUserId());
        data.put("postpaidAdvance", "Advance");
        data.put("mvnoId", request.getMvnoId());
        data.put("custId", request.getCustId());
        data.put("billRunId", 74);
        data.put("Bullable_CUST_ID", null); // explicitly setting null

        message.setData(data);
        TraceContext traceContext =tracer.currentSpan().context();
        message.setTraceContext(traceContext);
        try {
                proformaDebitDocument = proformaInvoiceService.createPrepaidInvoiceCaf(message, request);

        if(proformaDebitDocument!=null)
        {
            Optional<ProformaDebitDocument> proformaDebitDocument1=profomaDebitDocRepository.findById(proformaDebitDocument.getId());
            if(proformaDebitDocument1.isPresent())
            {
                String xml = proformaInvoiceService.setInvoiceXml(proformaDebitDocument1.get(),proformaDebitDocument1.get().getProfomaDebitDocumentDetails());
                proformaDebitDocument1.get().setDuedate(proformaDebitDocument1.get().getEndate());
                proformaDebitDocument1.get().setDocument(xml);
                proformaDebitDocument1.get().setProfomaDebitDocumentDetails(null);
                profomaDebitDocRepository.save(proformaDebitDocument1.get());
            }
            response.setResponseCode(HttpStatus.CREATED.value());
            response.setResponseMessage("Proforma invoice created successfully");
            response.setData(proformaDebitDocument);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }else
        {
            response.setResponseCode(HttpStatus.NOT_FOUND.value());
            response.setResponseMessage("Proforma Invoice creation Failed");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        } catch (Exception ex) {
            ex.printStackTrace();
            logger.error("Error in processMessage: "+ex.getMessage());
            response.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setResponseMessage("Error processing message: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping(value = "/proformaInvoiceList")
    public  ResponseEntity<GenericDataDTO> getProformaInvoiceList() {
        GenericDataDTO response = new GenericDataDTO();
        try
        {
            List<ProformaDebitDocumentDTO> proformaDebitDocumentList = proformaInvoiceService.getAll();
            if (!proformaDebitDocumentList.isEmpty()) {
                response.setResponseCode(HttpStatus.OK.value());
                response.setResponseMessage("Data fetched successfully");
                response.setDataList(proformaDebitDocumentList);
                response.setTotalRecords(proformaDebitDocumentList.size());
                return ResponseEntity.ok(response);
            } else {
                response.setResponseCode(HttpStatus.NO_CONTENT.value());
                response.setResponseMessage("No records found");
                return ResponseEntity.ok(response);
            }
        }catch (Exception ex){
            ex.printStackTrace();
            logger.error("Error in getList Of proformaInvoice: "+ex.getMessage());
            response.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setResponseMessage("Error processing message: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }



    @PreAuthorize("validatePermission(\"" + MenuConstants.postpaid_invoice_master +  "\" ,\"" + MenuConstants.pre_cust_invoices  + "\",\"" + MenuConstants.post_cust_invoices_generate+ "\",\"" + MenuConstants.pre_cust_invoices_generate+ "\")")
    @RequestMapping(value = "/generateProformaInvoicePdfByInvoiceId/{debitDocId}", method = RequestMethod.GET)
    public ResponseObject generatePdfByInvoiceNumber(@PathVariable("debitDocId") Integer proformaDebitDocId, HttpServletRequest request) {
        logger.info("[" + this.getClass().getName() + "] generatePdfByInvoiceNumber() method started. invoiceId :" + proformaDebitDocId);
        ResponseObject response = new ResponseObject();
        try {
//			LoggedInUser user=authorizationService.getLoggedInUser(request);
            Optional<ProformaDebitDocument> debitDocument = profomaDebitDocRepository.findById(proformaDebitDocId);
            if(debitDocument.isPresent()) {
                if(debitDocument.get().getDocument() == null || debitDocument.get().getDocument().isEmpty()) {
                    proformaInvoiceService.setInvoiceXml(debitDocument.get());
                    profomaDebitDocRepository.save(debitDocument.get());
                }
                boolean pdfGenerationFlag=proformaInvoiceService.generatePDF(debitDocument.get(),false);
                if (pdfGenerationFlag) {
                    debitDocument.get().setBillrunstatus(Constants.INVOICE_STATUS.EXPORTED.status());
                    profomaDebitDocRepository.save(debitDocument.get());
//                    PrepaidInvoiceCharges prepaidInvoiceCharges=new PrepaidInvoiceCharges(debitDocument.get().getCustomer().getId(),debitDocument.get().getCustomer().getUsername(),null,debitDocument.get().getTotalamount(),debitDocument.get().getId().longValue(),null,false,debitDocument.get().getTotalamount(),null,null,null,"null","false",null,0L,debitDocument.get(),debitDocument.get().getCustomer().getWalletbalance(),debitDocument.get().getPaymentStatus(),debitDocument.get().getBillrunid(),null,null,debitDocument.get().getAdjustedAmount(),debitDocument.get().getBillrunstatus(),true,  debitDocument.get().getIsDirectChargeInvoice(),null,null,null,null);
//					messageSender.send(prepaidInvoiceCharges, RabbitMqConstants.QUEUE_PREPAID_CUSTOMER_INVOICE_CREATION);
//                    kafkaMessageSender.send(new KafkaMessageData(prepaidInvoiceCharges,PrepaidInvoiceCharges.class.getSimpleName()));

                }
            } else {
                throw new RuntimeException("Invalid debit doc id: "+proformaDebitDocId);
            }

            logger.info("[" + this.getClass().getName() + "] generatePdfByInvoiceNumber() method completed.");
            response.setResponseCode(HttpStatus.OK.toString());
            response.setResponseMessage("Invoice PDF generation done. Please Check Current Status of BillRun.");
            response.setResponseObject(null);
        } catch (Exception e) {
            logger.error("Error while export invoice pdf: "+e.getMessage());
            e.printStackTrace();
            response.setResponseCode(HttpStatus.EXPECTATION_FAILED.toString());
            response.setResponseMessage(e.getMessage());
            response.setResponseObject(null);
            logger.error(e.toString(),e);
        }
        return response;
    }
    @RequestMapping(value = "/proformaInvoicePdf/download/{debitDocId}", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseEntity download(@PathVariable("debitDocId") Integer debitDocId, HttpServletResponse servletResponse) {
        Optional<ProformaDebitDocument> debitDocument = profomaDebitDocRepository.findById(debitDocId);
        if(!debitDocument.isPresent()) {
            throw new RuntimeException("Invoice not found for given id: "+debitDocId);
        }
        logger.info("[" + this.getClass().getName() + "]: ****** REST BillingProcessRestController() method called. invoicenumber :" + debitDocument.get().getDocnumber()+" ****** ");
        return proformaInvoiceService.downloadInvoicePdf(debitDocument.get(), servletResponse);
    }

    @PreAuthorize("validatePermission(\"" + MenuConstants.pre_cust_invoices_reprint +  "\" ,\"" + MenuConstants.post_cust_invoices_view   + MenuConstants.pre_cust_invoices_view   + MenuConstants.post_cust_invoices_reprint  + "\")")
    @RequestMapping(value = "/regenerateProformapdfsub/{debitDocId}", method = RequestMethod.GET)
    public ResponseObject regeneratepdfsub(@PathVariable("debitDocId") Integer debitDocId, HttpServletResponse servletResponse, HttpServletRequest req){
        ResponseObject response = new ResponseObject();
        Optional<ProformaDebitDocument> debitDocument = profomaDebitDocRepository.findById(debitDocId);
        if(!debitDocument.isPresent()) {
            response.setResponseCode(HttpStatus.EXPECTATION_FAILED.toString());
            response.setResponseMessage("Invoice not available!");
            response.setResponseObject(null);
            logger.error("Invoice not available for given id: "+debitDocId);
        }
        logger.info("[" + this.getClass().getName() + "] regeneratepdfsub() method started. invoiceNumber :" + debitDocument.get().getDocument());
        try {
            proformaInvoiceService.generatePDF(debitDocument.get(),true);
            proformaInvoiceService.downloadInvoicePdf(debitDocument.get(), servletResponse);
            logger.info("[" + this.getClass().getName() + "] regeneratepdfsub() method completed.");
            response.setResponseCode(HttpStatus.OK.toString());
            response.setResponseMessage("Invoice PDF regeneration is in-progress. Please check bill run status to know the current status.");
            response.setResponseObject(null);
        } catch (Exception e) {
            response.setResponseCode(HttpStatus.EXPECTATION_FAILED.toString());
            response.setResponseMessage(e.getMessage());
            response.setResponseObject(null);
            logger.error(e.toString(),e);
        }
        return response;
    }
}
