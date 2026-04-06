package com.adopt.revenuemanagement.rabbitmq.messages;

import com.adopt.revenuemanagement.rabbitmq.messages.DataSharedMessages.ProductManagreementMessage.ChangePlanMessage;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ChangePlanMessageList {
    List<ChangePlanMessage> changePlanMessageList = new ArrayList<>();
}
