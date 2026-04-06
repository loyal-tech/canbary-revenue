package com.adopt.revenuemanagement.core.controller.invoice.postpaid;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface MvnoDebitDocDetailsProjection {
    Integer getDebitDocumentId();
    String getDocnumber();
    Integer getCustomerid();
    LocalDate getStartdate();
    LocalDate getEnddate();
    Double getOamamount();
    String getUsername();
    Double getTotalAmount();
}
