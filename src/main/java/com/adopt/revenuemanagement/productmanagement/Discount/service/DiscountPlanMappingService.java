package com.adopt.revenuemanagement.productmanagement.Discount.service;


import com.adopt.revenuemanagement.core.mapper.common.CycleAvoidingMappingContext;
import com.adopt.revenuemanagement.core.service.AbstractService;
import com.adopt.revenuemanagement.productmanagement.Discount.domain.DiscountMapping;
import com.adopt.revenuemanagement.productmanagement.Discount.dto.DiscountMappingPojo;
import com.adopt.revenuemanagement.productmanagement.Discount.mapper.DiscountPlanMappingMapper;
import com.adopt.revenuemanagement.productmanagement.Discount.repocitory.DiscountMappingRepository;
import com.itextpdf.text.Document;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiscountPlanMappingService extends AbstractService<DiscountMapping, DiscountMappingPojo
        , Integer> {

    @Autowired
    private DiscountMappingRepository entityRepository;
    @Autowired
    private DiscountPlanMappingMapper mapper;

    @Override
    protected JpaRepository<DiscountMapping, Integer> getRepository() {
        return entityRepository;
    }



}
