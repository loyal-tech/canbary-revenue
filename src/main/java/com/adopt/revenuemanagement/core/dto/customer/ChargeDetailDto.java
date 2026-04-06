package com.adopt.revenuemanagement.core.dto.customer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChargeDetailDto {
    private String type;
    private Integer chargeid;
    private Integer validity;
    private Integer id;
    private Integer billingCycle;
    private Double actualprice;
    private Double taxamount;
    private Double price;
    private String charge_date;
    private Integer planid; // If this is actually an integer, change to Integer
    private String planName;
    private String unitsOfValidity;
    private Integer paymentOwnerId;
    private Double discount;
    private String staticIPAdrress;
    private String expiry;
    private String expiryDate;
    private String connection_no;
    private String currency;
    private Double chargeprice;
    private Boolean isTaxCalculate;

}
