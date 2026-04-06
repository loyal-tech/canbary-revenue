package com.adopt.revenuemanagement.rabbitmq.messages;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class CustChargeInstallmentsMessage {

    private Integer custChargeDetailsId;
    private Integer custChargeHistoryId;
    private LocalDate installmentStartDate;
    private LocalDate nextInstallmentDate;
    private LocalDate lastInstallmentDate;
    private Integer installmentNo;

    public CustChargeInstallmentsMessage(Integer custChargeDetailsId, LocalDate installmentStartDate, LocalDate nextInstallmentDate, LocalDate lastInstallmentDate, Integer installmentNo){
        this.custChargeDetailsId = custChargeDetailsId;
        this.nextInstallmentDate = nextInstallmentDate;
        this.lastInstallmentDate = lastInstallmentDate;
        this.installmentStartDate = installmentStartDate;
        this.installmentNo = installmentNo;
    }

    public CustChargeInstallmentsMessage(LocalDate installmentStartDate, LocalDate nextInstallmentDate, LocalDate lastInstallmentDate, Integer installmentNo, Integer custChargeHistoryId){
        this.installmentStartDate = installmentStartDate;
        this.custChargeHistoryId = custChargeHistoryId;
        this.nextInstallmentDate = nextInstallmentDate;
        this.lastInstallmentDate = lastInstallmentDate;
        this.installmentNo = installmentNo;
    }

}
