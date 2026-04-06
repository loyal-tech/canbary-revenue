package com.adopt.revenuemanagement.core.controller.invoice.postpaid;

import com.adopt.revenuemanagement.core.dto.common.Auditable;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocumentTAXRel;
import com.adopt.revenuemanagement.core.entity.ladger.CreditDocument;
import com.adopt.revenuemanagement.core.repository.customer.CustomersPojo;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter

@Data
public class DebitShowDocumentPojo
{

    private Integer id;

    private String docnumber;

    private String createdByName;

    private Double tax;

    private Double totalamount;

    private Double adjustedAmount;

    private Double pendingAmt = 0d;

    private  String refundAbleAmount;

    private Double subtotal;

    private String billrunstatus;

    private String custStatus;

    private String currency;

    private Integer custId;


    public DebitShowDocumentPojo(Integer id, String docnumber, String createdByName, Double tax,
                                 Double totalamount, Double adjustedAmount,
                                 Double subtotal,
                                 String billrunstatus, String custStatus) {
        this.id = id;
        this.docnumber = docnumber;
        this.createdByName = createdByName;
        this.tax = tax;
        this.totalamount = totalamount;
        this.adjustedAmount = adjustedAmount;
        this.subtotal = subtotal;
        this.billrunstatus = billrunstatus;
        this.custStatus = custStatus;
    }

    public DebitShowDocumentPojo(Integer id, String docnumber, String createdByName, Double tax,
                                 Double totalamount, Double adjustedAmount,
                                 Double subtotal,
                                 String billrunstatus, String custStatus, String currency, Integer custId) {
        this.id = id;
        this.docnumber = docnumber;
        this.createdByName = createdByName;
        this.tax = tax;
        this.totalamount = totalamount;
        this.adjustedAmount = adjustedAmount;
        this.subtotal = subtotal;
        this.billrunstatus = billrunstatus;
        this.custStatus = custStatus;
        this.currency = currency;
        this.custId = custId;
    }
}





