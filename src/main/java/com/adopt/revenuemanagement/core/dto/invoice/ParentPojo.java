package com.adopt.revenuemanagement.core.dto.invoice;

import com.adopt.revenuemanagement.core.dto.common.Auditable;
import lombok.Data;

@Data
public class ParentPojo extends Auditable {

    Integer errCode;
    String errMessage;

}