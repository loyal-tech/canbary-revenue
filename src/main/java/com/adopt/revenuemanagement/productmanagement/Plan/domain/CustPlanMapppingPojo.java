package com.adopt.revenuemanagement.productmanagement.Plan.domain;

import com.adopt.revenuemanagement.core.dto.common.Auditable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustPlanMapppingPojo extends Auditable {

    private Integer id;

    @NotNull
    private Integer planId;

    private Integer vasId;

    @NotNull
    private Integer custid;

//    @ToString.Exclude
//    @EqualsAndHashCode.Exclude
//    @JsonBackReference
//    private CustomersPojo customer;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    private LocalDateTime startDate;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime endDate;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime expiryDate;

    private String startDateString;
    private String endDateString;
    private String expiryDateString;

    @NotNull
    private String status;

    private Long qospolicyId;

    private String uploadqos;

    private String downloadqos;

    private String uploadts;

    private String downloadts;

//    @JsonManagedReference
//    private List<CustQuotaDtlsPojo> quotaList = new ArrayList<>();

//    @Autowired
//    private MessageSender messageSender;

//    public void setQuotaList(List<CustQuotaDtlsPojo> quotaList) {
//        this.quotaList = quotaList;
//        QuotaDetailsMessage message = new QuotaDetailsMessage(quotaList);
//        messageSender.send(message, RabbitMqConstants.QUEUE_CUSTOMER_PACKAGE_REL);
//    }

    private String service;

    private Boolean isDelete = false;

    private Double offerPrice;
    private Double taxAmount;
    private Long creditdocid;
    private Double walletBalUsed = 0.0;
    private String purchaseType;
    private Long onlinePurchaseId;
    private String purchaseFrom;
    private Long debitdocid;

    private Double validity;

    private String planName;

    private Double discount;
    private Integer plangroupid;

    private Integer planValidityDays;

    private Boolean isInvoiceToOrg = false;

    private String billTo = "CUSTOMER";

    private Double newAmount = 0d;

    private Integer renewalId;

    private Integer custRefId;
    private String serialNumber;

    private String custRefName;

    private String expiry;

    private String custPlanStatus = "Active";

    private Boolean isinvoicestop = false;

    private Boolean istrialplan = false;

    private Boolean isInvoiceCreated = false;

    private Integer graceDays;

    private Integer custServiceMappingId;

    private String plangroup;

    private Integer serviceId;

    private String ezyBillServiceId;

    private Double oldDiscount;
    private String remarks;
    private String invoiceType;
    private Long traildebitdocid;
    private Double isTrialValidityDays;
    private Integer trialPlanValidityCount;

    private String ezBillPackageId;
    private String casId;

    private String invoiceformat;

    private Integer billableCustomerId=null;

    private String unitsOfValidity;

    private String extendValidityremarks;

//    private LinkAcceptanceDTO linkAcceptanceDTO;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime extendDate;

    private String discountType="One-time";

    private LocalDate discountExpiryDate;

    private LocalDateTime startServiceDate;

    private Integer cprIdForPromiseToPay;

    private Boolean isHold = Boolean.FALSE;

    private Boolean isVoid = Boolean.FALSE;

    private Boolean isContainsCustomerInvoice;

    private Integer customerCpr;
    private  String serviceParamName;

    private  boolean trailPlanFromToday;
    private  boolean trailPlanFromTrailDay;
    public CustPlanMapppingPojo() {
    }



    public CustPlanMapppingPojo(LocalDateTime startDate, LocalDateTime expiryDate) {
        this.startDate = startDate;
        this.expiryDate = expiryDate;
    }

    public CustPlanMapppingPojo(
            Integer planId,
            String service,
            String billTo,
            String custPlanStatus,
            Double discount,
            Boolean isInvoiceToOrg,
            Integer billableCustomerId,
            Integer custServiceMappingId,
            LocalDateTime startDate,
            LocalDateTime expiryDate,
            Integer vasId
    ) {
        this.planId = planId;
        this.service = service;
        this.billTo = billTo;
        this.custPlanStatus = custPlanStatus;
        this.discount = discount;
        this.isInvoiceToOrg = isInvoiceToOrg;
        this.billableCustomerId = billableCustomerId;
        this.custServiceMappingId = custServiceMappingId;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.vasId = vasId;
    }


    @Override
    public String toString() {
        return "CustPlanMapppingPojo [id=" + id + ", planId=" + planId + ", custid=" + custid + ", startDate=" + startDate + ", endDate=" + endDate + ", expiryDate=" + expiryDate + ", status=" + status + ", validity=" + validity + ", planValidityDays=" + planValidityDays + "]";
    }




}
