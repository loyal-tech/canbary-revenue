package com.adopt.revenuemanagement.productmanagement.servicePlan.controller;


import com.adopt.revenuemanagement.core.controller.common.ExBaseAbstractController;
import com.adopt.revenuemanagement.productmanagement.servicePlan.model.ServicesDTO;
import com.adopt.revenuemanagement.productmanagement.servicePlan.service.ServicesService;
import org.springframework.beans.factory.annotation.Autowired;

public class ServicesController  extends ExBaseAbstractController<ServicesDTO> {
    private static String MODULE = " [ServicesController] ";
    @Autowired
    private ServicesService service;

    public ServicesController(ServicesService service) {
        super(service);
    }

    @Override
    public String getModuleNameForLog() {
        return "[ServicesController]";
    }

}
