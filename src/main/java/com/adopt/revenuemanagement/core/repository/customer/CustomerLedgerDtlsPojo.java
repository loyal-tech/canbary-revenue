package com.adopt.revenuemanagement.core.repository.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerLedgerDtlsPojo {
    private Integer id;
    private Integer custId;
    private String paymentMode;
    private String bank;
    private String branch;
    private String paymentRefNo;
    private String description;
    private String transtype;
    private String transcategory;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate CREATE_DATE;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate END_DATE;
    private Integer refNo;
    private Double balAmount;
    private Double amount;
    private Boolean isDelete=false;
    private Boolean isVoid=false;
    private List<String> invoiceNo;
    private String receiptNo;
    private String category;
    private String remarks;
    private Integer creditdocid;
    private Integer debitdocid;
    public CustomerLedgerDtlsPojo(
            Integer id,
            Integer custId,
            String paymentMode,
            String bank,
            String branch,
            String paymentRefNo,
            String description,
            String transtype,
            String transcategory,
            LocalDate CREATE_DATE,
            LocalDate END_DATE,
            Integer refNo,
            Double balAmount,
            Double amount,
            Boolean isDelete,
            Boolean isVoid,
            Integer creditdocid,
            Integer debitdocid
    ) {
        this.id = id;
        this.custId = custId;
        this.paymentMode = paymentMode;
        this.bank = bank;
        this.branch = branch;
        this.paymentRefNo = paymentRefNo;
        this.description = description;
        this.transtype = transtype;
        this.transcategory = transcategory;
        this.CREATE_DATE = CREATE_DATE;
        this.END_DATE = END_DATE;
        this.refNo = refNo;
        this.balAmount = balAmount;
        this.amount = amount;
        this.isDelete = isDelete;
        this.isVoid = isVoid;
        this.creditdocid = creditdocid;
        this.debitdocid = debitdocid;
    }

}
