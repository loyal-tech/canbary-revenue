package com.adopt.revenuemanagement.core.repository.debit;

import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.ProfomaDebitDocumentDetail;
import org.javers.spring.annotation.JaversSpringDataAuditable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@JaversSpringDataAuditable
public interface ProfomaDebitDocDetailsRepository extends JpaRepository<ProfomaDebitDocumentDetail , Integer> {
    List<ProfomaDebitDocumentDetail> findAllByDebitdocumentid(Integer debitdocId);

    @Query("SELECT d FROM ProfomaDebitDocumentDetail d WHERE d.debitdocumentid= :debitDocId")
    List<ProfomaDebitDocumentDetail> findDebitDocIdAndServiceIdByMvnoDebitDocId(@Param("debitDocId") Integer debitDocId);
}
