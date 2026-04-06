package com.adopt.revenuemanagement.productmanagement.Tax.service;


import com.adopt.revenuemanagement.core.service.AbstractService;
import com.adopt.revenuemanagement.productmanagement.Tax.domain.TaxTypeTier;
import com.adopt.revenuemanagement.productmanagement.Tax.dto.TaxTypeTierPojo;
import com.adopt.revenuemanagement.productmanagement.Tax.mapper.TaxTypeTierMapper;
import com.adopt.revenuemanagement.productmanagement.Tax.repository.TaxTypeTierRepository;
import com.itextpdf.text.Document;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaxTypeTierService extends AbstractService<TaxTypeTier, TaxTypeTierPojo, Integer> {

    @Autowired
    private TaxTypeTierRepository entityRepository;
    @Autowired
    private TaxTypeTierMapper taxTypeTierMapper;

    @Override
    protected JpaRepository<TaxTypeTier, Integer> getRepository() {
        return entityRepository;
    }


}
