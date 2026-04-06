package com.adopt.revenuemanagement.core.controller.invoice.postpaid;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MvnoDebitDocDetailsPojo {

    Integer debitdocumentid;
    String debitdocumentnumber;
    Integer subscriberid;
    LocalDate startdate;
    LocalDate enddate;
    Double oamamount;
    String username;
    Double totalamount;

    public MvnoDebitDocDetailsPojo(Integer debitdocumentid, String debitdocumentnumber, Integer subscriberid,
                                   LocalDate startdate, LocalDate enddate, Double oamamount, String username , Double totalamount) {
        this.debitdocumentid = debitdocumentid;
        this.debitdocumentnumber = debitdocumentnumber;
        this.subscriberid = subscriberid;
        this.startdate = startdate;
        this.enddate = enddate;
        this.oamamount = oamamount;
        this.username = username;
        this.totalamount = totalamount;
    }
}
