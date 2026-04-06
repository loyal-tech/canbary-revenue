package com.adopt.revenuemanagement.rabbitmq.messages;


import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.productmanagement.childcustomer.entity.ChildCustomer;
import com.adopt.revenuemanagement.rabbitmq.RabbitMqConstants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInvoiceMessage {

    private String messageId;
    private String message;
    private Date messageDate;
    private String sourceName;
    private String emailTemplate;
    private String smsTemplate;
    private String appendUrl;
    private String username;
    private String password;
    private String mobileNumber;
    private String emailId;
    private Integer mvnoId;
    private boolean isSmsConfigured;
    private boolean isEmailConfigured;
    private String staffPersonName;
    private String ticketNumber;
    private String parentStaffPersonName;
    private String remark ;
    private Map<String,Object> customerData = new HashMap<>();
    private Long staffid;
    private Integer createdById;

    public CustomerInvoiceMessage(String customerMobileNumber , String countryCode, String customerEmailId,
                                  String customerName, String password, String filename, String filepath,
                                  Integer mvnoId, Long buId, Long staffid, Integer createdById, ChildCustomer childCustomer, DebitDocument debitDocument) {

        this.setMessage("Customer Invoice Message");
        this.setSourceName(sourceName);
        this.setEmailTemplate("");
        this.setSmsTemplate("");
        this.setAppendUrl("");
        this.messageDate = new Date();
        this.messageId = UUID.randomUUID().toString();
        this.staffid = staffid;
        this.customerData.put("staffId", staffid);
        this.customerData.put("userName", childCustomer.getUserName());
        this.customerData.put("password", password);
        this.customerData.put("fullName", childCustomer.getFirstName() + " " + childCustomer.getLastName());
        this.customerData.put("accountnumber",childCustomer.getParentAccountNumber());
        this.customerData.put("password", childCustomer.getPassword());
        this.customerData.put("mobileNumber", customerMobileNumber);
        this.customerData.put("emailId", customerEmailId);
        this.customerData.put("countryCode", countryCode);
        this.customerData.put("fileName", filename);
        this.customerData.put("filePath", filepath);
        this.customerData.put("mvnoId", mvnoId);
        this.customerData.put("createdById", createdById);
        this.customerData.put("invoiceNumber",debitDocument.getId());
        this.customerData.put("amount",debitDocument.getTotalamount());
        this.customerData.put("Currency",debitDocument.getCustomer().getCurrency());
        this.customerData.put("date",  LocalDate.now());
        String monthName = LocalDate.now()
                .getMonth()
                .name();
        this.customerData.put("month", monthName);

        if (Objects.nonNull(buId)) {
            this.customerData.put(RabbitMqConstants.BU_ID, buId);
        } else {
            this.customerData.put(RabbitMqConstants.BU_ID, null);
        }

        this.isEmailConfigured = true;
        this.isSmsConfigured = true;
    }

}
