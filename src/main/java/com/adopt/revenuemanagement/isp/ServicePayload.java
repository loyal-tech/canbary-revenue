package com.adopt.revenuemanagement.isp;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ServicePayload {
    private String service;
    private double amount;
    private List<Item> items;
}
