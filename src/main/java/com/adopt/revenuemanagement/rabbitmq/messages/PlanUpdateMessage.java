package com.adopt.revenuemanagement.rabbitmq.messages;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanUpdateMessage {
    private List<PlanUpdateCafApprovalMessage> planUpdateCafApprovalMessages;
}