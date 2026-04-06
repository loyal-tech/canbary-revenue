package com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.service;

import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.domain.TimeBasePolicy;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.mapper.TimeBasePolicyMapper;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.module.TimeBasePolicyDTO;
import com.adopt.revenuemanagement.productmanagement.TimeBasePolicy.repository.TimeBasePolicyRepository;
//import com.adopt.revenuemanagement.productmanagement.qosPolicy.repository.QOSPolicyRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class TimeBasePolicyService  {



//    @Autowired
//    private QOSPolicyRepository qosPolicyRepository;
    @Autowired
    private TimeBasePolicyRepository timeBasePolicyRepository;

    //Get All Time Base Policy with Pagination

}
