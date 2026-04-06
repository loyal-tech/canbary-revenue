package com.adopt.revenuemanagement.core.repository.partner;


import com.adopt.revenuemanagement.core.entity.partner.Partner;
import com.adopt.revenuemanagement.core.entity.partner.PartnerCreditDocument;
import com.adopt.revenuemanagement.core.entity.partner.PartnerDebitDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PartnerCreditDocRepository extends JpaRepository<PartnerCreditDocument, Integer> {
    List<PartnerCreditDocument> getAllByLcoidAndPaytypeNotIgnoreCaseAndTypeNotIgnoreCaseOrderByIdDesc(Integer custId, String payType, String type);
}
