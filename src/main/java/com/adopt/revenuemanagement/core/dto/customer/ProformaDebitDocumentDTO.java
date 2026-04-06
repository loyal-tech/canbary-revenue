package com.adopt.revenuemanagement.core.dto.customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ProformaDebitDocumentDTO {

    private Integer proformadebitdocumentid;
    private Integer subscriberid;
    private LocalDateTime createdate;
    private String createbyname;
    private Integer custid;
    private String username;
    private String accountnumber;
    private String mobile;


    public ProformaDebitDocumentDTO(Integer proformadebitdocumentid, Integer subscriberid,
                                    LocalDateTime createdate, String createbyname,
                                    Integer custid, String username, String accountnumber, String mobile) {
        this.proformadebitdocumentid = proformadebitdocumentid;
        this.subscriberid = subscriberid;
        this.createdate = createdate;
        this.createbyname = createbyname;
        this.custid = custid;
        this.username = username;
        this.accountnumber = accountnumber;
        this.mobile = mobile;
    }
}

