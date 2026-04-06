package com.adopt.revenuemanagement.productmanagement.Tax.dto;

import com.adopt.revenuemanagement.core.dto.common.Auditable;
import com.adopt.revenuemanagement.productmanagement.Tax.domain.TaxTypeSlab;
import com.adopt.revenuemanagement.core.security.AuditableListener;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.LazyCollection;
import org.hibernate.annotations.LazyCollectionOption;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor

public class TaxDto extends Auditable {

    String invoiceId;

    String name;

    double percentage;

    double absoluteAmount;

    /* SLAB */
    double rangefrom;
    double rangeupto;

    int level;

    Date startDate;

    Date endDate;

    double taxAmount;

    String description;

    String tiertaxid;

    String slabtaxid;

    boolean beforetax;

    String chargeid;

    String ledgerId;

}
