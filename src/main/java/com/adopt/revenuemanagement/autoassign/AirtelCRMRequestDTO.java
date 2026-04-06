package com.adopt.revenuemanagement.autoassign;

import com.adopt.revenuemanagement.core.dto.customer.CustPayDTOMessage;
import lombok.Data;

@Data
public class AirtelCRMRequestDTO {
    private AirtelAppToCRMDTO airtelAppToCRMDTO;

    private CustPayDTOMessage custPayDTOMessage;
}
