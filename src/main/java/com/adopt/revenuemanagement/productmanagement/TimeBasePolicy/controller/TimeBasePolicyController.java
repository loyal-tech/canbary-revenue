package com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.controller;


import com.adopt.revenuemanagement.core.constants.UrlConstants;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.module.TimeBasePolicyDTO;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.service.TimeBasePolicyService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping(path = UrlConstants.BASE_API_URL + UrlConstants.TIME_BASE_POLICY)
public class TimeBasePolicyController  {



    private static final Logger logger = LoggerFactory.getLogger(TimeBasePolicyController.class);
    @Autowired
    TimeBasePolicyService timeBasePolicyService;

    //@Autowired
   // private MessageSender messageSender;





}
