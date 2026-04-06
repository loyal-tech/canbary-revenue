package com.adopt.revenuemanagement.core.repository.debit;

import com.adopt.revenuemanagement.core.dto.customer.ProformaDebitDocumentDTO;
import com.adopt.revenuemanagement.core.entity.debitdoc.ProformaDebitDocument;

import org.javers.spring.annotation.JaversSpringDataAuditable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
@JaversSpringDataAuditable
public interface ProfomaDebitDocRepository extends JpaRepository<ProformaDebitDocument,Integer> {


    @Query(
            value = "SELECT t.plantype, t.validity " +
                    "FROM tblmpostpaidplan t " +
                    "WHERE t.POSTPAIDPLANID = (" +
                    "   SELECT r.planid " +
                    "   FROM tblcustpackagerel r " +
                    "   WHERE r.custpackageid = (" +
                    "       SELECT d.custpackrelid " +
                    "       FROM TBLTTRIALDEBITDOCUMENT d " +
                    "       WHERE d.trialdebitdocumentid = :TraildebitDocId))",
            nativeQuery = true)
    Object[] findPlanTypeByDebitDocumentId(@Param("TraildebitDocId") Integer TraildebitDocId);



    @Query(
            value = "SELECT t.plantype, t.validity " +
                    "FROM tblmpostpaidplan t " +
                    "WHERE t.POSTPAIDPLANID = (" +
                    "   SELECT r.planid " +
                    "   FROM tbltproformadebitdocumentdetail r " +
                    "   WHERE r.proformadebitdocaddrid = :proformaAddrId)",
            nativeQuery = true
    )
    Object[] findPlanTypeByProformaAddrId(@Param("proformaAddrId") Integer proformaAddrId);

    @Query("SELECT new com.adopt.revenuemanagement.core.dto.customer.ProformaDebitDocumentDTO(" +
            "pd.id, " +
            "pd.customer.id, " +
            "pd.createdate, " +
            "pd.createdByName, " +
            "pd.customer.id, " +
            "pd.customer.username, " +
            "pd.customer.acctno, " +
            "pd.customer.mobile) " +
            "FROM ProformaDebitDocument pd " +
            "ORDER BY pd.id DESC")
    List<ProformaDebitDocumentDTO> fetchProformaDebitDocumentDetails();


    @Query(
            value = "SELECT t.startdate " +
                    "FROM tblproformadebitdocument t " +
                    "WHERE t.subscriberid = :subscriberId " +
                    "ORDER BY t.proformadebitdocumentid ASC LIMIT 1",
            nativeQuery = true)
    Timestamp findFirstDebitDocumentStartDate(@Param("subscriberId") Integer subscriberId);




}
