package com.adopt.revenuemanagement.rabbitmq.messages.inventory;

import com.adopt.revenuemanagement.core.entity.inventory.CustomerInventoryMapping;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInventoryRevenueMessage {
    private Map<String,Object> customerInventoryData = new HashMap<>();

}
