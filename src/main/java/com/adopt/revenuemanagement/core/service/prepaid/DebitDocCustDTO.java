package com.adopt.revenuemanagement.core.service.prepaid;

import com.adopt.revenuemanagement.core.entity.customers.Customers;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DebitDocCustDTO {
    private Integer id;
    private Integer custpackrelid;
    private String customerUsername;
    private Double totalamount;
}
