package com.adopt.revenuemanagement.core.repository.debit;

import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.TrialDebitDocumentDetail;
import org.javers.spring.annotation.JaversSpringDataAuditable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrialDebitDocumentDetailRepository extends JpaRepository<TrialDebitDocumentDetail,Integer> {
    List<TrialDebitDocumentDetail> findAllByDebitdocumentid(Integer debitdocId);

    @Query(
            value = "SELECT d2.* " +
                    "FROM TBLTTRIALDEBITDOCUMENTDETAIL d2 " +
                    "JOIN TBLTTRIALDEBITDOCUMENT dd2 ON d2.trialdebitdocumentid = dd2.trialdebitdocumentid " +
                    "WHERE dd2.subscriberid = :subscriberId " +
                    "AND d2.chargetype = 'VAS_CHARGE' " +
                    "AND dd2.paymentstatus != 'Cancelled' ",
            nativeQuery = true
    )
    List<TrialDebitDocumentDetail> findVasChargeDetailsExcludingAdvanceDocs(@Param("subscriberId") Integer subscriberId);


    @Query(
            value = "SELECT d.trialdebitdocumentid FROM TBLTTRIALDEBITDOCUMENT d " +
                    "JOIN TBLTTRIALDEBITDOCUMENTDETAIL t " +
                    "ON t.trialdebitdocumentid = d.trialdebitdocumentid " +
                    "WHERE t.custpackrelid IN (:cprList) " +
                    "ORDER BY d.trialdebitdocumentid DESC LIMIT 1",
            nativeQuery = true
    )
    Integer findFirstByCpr(@Param("cprList") List<Integer> cprList);

    @Query(
            value = "SELECT d.startdate, d.enddate, d.chargeid , d.subtotal ,d.tax ,d.discount " +
                    "FROM TBLTTRIALDEBITDOCUMENTDETAIL d " +
                    "WHERE d.trialdebitdocumentid = :debitDocId " +
                    "AND d.planid IS NOT NULL",
            nativeQuery = true
    )
    List<Object[]> findDetailsWithPlanId(@Param("debitDocId") Integer debitDocId);







}
