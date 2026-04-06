package com.adopt.revenuemanagement.core.entity.ladger;

import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@ToString
@Table(name = "TBLTCUSTLEDGERDETAILS")
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLedgerDtls {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CUSTLEDGERDTLSID", nullable = false, length = 40)
    private Integer id;

    @Column(name = "TRANSTYPE", nullable = false, length = 40)
    private String transtype;

    @Column(name = "PAYMENTMODE", nullable = false, length = 40)
    private String paymentMode;

    @Column(name = "BANK", length = 40)
    private String bank;

    @Column(name = "BRANCH", length = 40)
    private String branch;

    @Column(name = "PAYMENTREFNO", length = 40)
    private String paymentRefNo;

    @Column(name = "TRANSCATEGORY", nullable = false, length = 40)
    private String transcategory;

    @Column(name = "amount", nullable = false, length = 40)
    private Double amount;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "CUSTID")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Customers customer;

    @Column(name = "CREDITDOCID", nullable = false, length = 40)
    private Integer creditdocid;

    @Column(name = "DEBITDOCID", nullable = false, length = 40)
    private Integer debitdocid;

    @Column(name = "DESCRIPTION", nullable = false, length = 40)
    private String description;

    @CreationTimestamp
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "CREATEDATE", nullable = false, updatable = false)
    private LocalDateTime CREATE_DATE;

    @Transient
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime END_DATE;

    @Transient
    private Integer refNo;

    @Transient
    private Double balAmount;

    @Column(name = "is_delete", nullable = false, columnDefinition = "boolean default false")
    private Boolean isDelete=false;

    @Column(name = "is_void")
    private Boolean isVoid=false;

    @Column(name = "from_id")
    private Integer fromId;

    @Column(name = "to_id")
    private Integer toId;

    @Transient
    private Integer custId;

    public CustomerLedgerDtls(Integer debitdocid, String transtype, Double amount) {
        this.debitdocid = debitdocid;
        this.transtype = transtype;
        this.amount = amount;
    }
}
