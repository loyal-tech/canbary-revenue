package com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages;


import lombok.Data;

import java.util.List;

@Data
public class ChangeVasPackMessage {

    VasPackDTO newVasPackdto;
    List<Integer> oldVasPackId;
}
