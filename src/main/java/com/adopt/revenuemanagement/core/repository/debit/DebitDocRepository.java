package com.adopt.revenuemanagement.core.repository.debit;

import com.adopt.revenuemanagement.InvoiceIntigration.SendInvoiceDTO;
import com.adopt.revenuemanagement.core.controller.invoice.postpaid.DebitDocNumberMappingPojo;
import com.adopt.revenuemanagement.core.controller.invoice.postpaid.DebitShowDocumentPojo;
import com.adopt.revenuemanagement.core.controller.invoice.postpaid.MvnoDebitDocDetailsProjection;
import com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO;
import com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO;
import com.adopt.revenuemanagement.core.dto.invoice.DebitDocCustDto;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocumentDTOForAdjustment;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocumentTAXRel;
import com.adopt.revenuemanagement.core.service.prepaid.DebitDocCustDTO;
import com.adopt.revenuemanagement.core.service.prepaid.TrialDebitDocCustDTO;
import com.adopt.revenuemanagement.server.DebitDocData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
//@JaversSpringDataAuditable
public interface DebitDocRepository extends JpaRepository<DebitDocument, Integer> {

    @Query(nativeQuery = true, value = "SELECT nextval('invoiceno')")
    String getInvoiceNo();

    @Query(nativeQuery = true, value = "SELECT nextval('invoiceno')")
    String getInvoiceNoForLCOPartner();

    @Query(nativeQuery = true, value = "SELECT nextvaltrial('invoicenotrial')")
    String getInvoiceNoForTrial();
//    @Query("select deb from DebitDocument deb where deb.id in : debitDocList and deb.billrunstatus='VOID' ")
//    List<DebitDocument>findAllByDebiidocidAndBillrunStatus(List<Integer>debitDocList);

    @Query(value = "SELECT * from TBLTDEBITDOCUMENT deb where deb.subscriberid=:id", nativeQuery = true)
    List<DebitDocument> findByCustomerId(Integer id);

    @Query("select deb from DebitDocument deb where deb.id  IN :debitDocList and deb.billrunstatus = :status ")
    List<DebitDocument> findAllByDebiidocidAndBillrunStatusNotEquals(@Param("debitDocList") List<Integer> debitDocList, @Param("status") String status);

    @Query("select new DebitDocumentTAXRel(t.taxlevel ,t.chargeid ,t.taxname ,t.percentage ,sum(t.amount)) from DebitDocumentTAXRel t where t.debitdocumentid = :debitDocId group by t.taxlevel ,t.chargeid ,t.taxname ,t.percentage")
    List<DebitDocumentTAXRel> getAllDebitDocTaxDetails(@Param(value = "debitDocId") Integer debitDocId);

    @Query("select m from DebitDocDetails  m where m.debitdocumentid = :debitDocId")
    List<DebitDocDetails> debitDocDetailsByDebitDocId(@Param(value = "debitDocId") Integer debitdocumentid);

    @Query("select m from DebitDocument m where  m.customer.id=:customerId")
    List<DebitDocument> pendingDebitDocumentList(@Param(value = "customerId") Integer customerid);

    @Query("select t.id from DebitDocument t where t.custpackrelid in (:custPackRelIds) and t.billrunstatus NOT IN ('Cancelled', 'Void')")
    List<Integer> findOldDebitDocIds(List<Integer> custPackRelIds);

    @Query(value = "select t.id from DebitDocument t where t.custpackrelid in (:custPackRelIds) and t.isDirectChargeInvoice != true and t.billrunstatus NOT IN ('Cancelled', 'Void') ORDER BY t.id DESC LIMIT 1", nativeQuery = true)
    List<Integer> findOldDebitDocIdsWithoutDirectCharge(List<Integer> custPackRelIds);

    @Query(value = "select t from DebitDocument t where t.customer.id=:id and t.billrunstatus=('Generated') OR t.billrunstatus= ('Exported') ORDER BY t.id desc limit  1", nativeQuery = true)
    List<DebitDocument> findAllByCustIdAndBillRunStatus(Integer id);

    @Query("SELECT deb FROM DebitDocument  deb WHERE deb.customer.id=:id and deb.billrunstatus!='VOID' and deb.billrunstatus!='CANCELLED' AND (deb.totalamount - COALESCE(deb.adjustedAmount, 0.0)) <> 0.0 ")
    List<DebitDocument> findAllByTotalamount(Integer id);

    @Query("SELECT new com.adopt.revenuemanagement.core.controller.invoice.postpaid.DebitShowDocumentPojo(deb.id, deb.docnumber,deb.createdByName, deb.tax,deb.totalamount,deb.adjustedAmount,deb.subtotal,deb.billrunstatus, deb.customer.status) " +
            "FROM DebitDocument deb " +
            "WHERE deb.customer.id = :id " +
            "AND deb.billrunstatus != 'VOID' AND deb.paymentStatus != 'CANCELLED' " +
            "AND ABS(deb.totalamount - COALESCE(deb.adjustedAmount, 0.0)) > 0.01")
    List<DebitShowDocumentPojo> findAllInvoiceByTotalamount(Integer id);


    List<DebitDocument> findAllByIdIn(List<Integer> oldDebitIds);

    @Query("select t.id from DebitDocument t where t.id = :oldDebitIds and t.isDirectChargeInvoice != true and t.billrunstatus NOT IN ('Cancelled', 'Void')")
    Integer findAllByIdandStatus(Integer oldDebitIds);

    @Query("select deb from DebitDocument deb where deb.id in :debitDocList and deb.billrunstatus='VOID' ")
    List<DebitDocument> findAllByDebiidocidAndBillrunStatus(List<Integer> debitDocList);


    @Query(value = "select deb from DebitDocument deb where deb.id = :debitDocId and deb.customer.id = :custId ")
    DebitDocument findAllDebitDocSearhcResult(@Param("debitDocId") Integer debitDocId, @Param("custId") Integer custId);

    List<DebitDocument> findAllByIdInAndBillrunstatusIsNot(List<Integer> debitdocids, String status);

    @Query("select deb  from DebitDocument deb where deb.docnumber=:invoiceNumber")
    DebitDocument findOneByDebiDocNo(String invoiceNumber);

    boolean existsByIdInAndStatus(List<Integer> debitDocids, String status);

    List<DebitDocument> findByCustomerIdAndStartdateAfter(Integer custId, LocalDateTime date);

    @Query(value = "SELECT * from TBLTDEBITDOCUMENT deb where deb.subscriberid=:custId  and deb.billrunstatus != 'VOID' ORDER BY deb.debitdocumentid desc limit 1", nativeQuery = true)
    List<DebitDocument> lastInvoice(Integer custId);

    List<DebitDocument> findAllByCustomer(Customers customer);

    List<DebitDocument> findAllByInventoryMappingId(Long inventoryMappingId);

    @Query(value = "SELECT deb.debitdocumentid from TBLTDEBITDOCUMENT deb where deb.subscriberid=:custId  and deb.billrunstatus = 'Generated' or deb.billrunstatus = 'Exported' ORDER BY deb.debitdocumentid desc limit 1", nativeQuery = true)
    Integer lastInvoiceForCancelAndRegen(Integer custId);


//    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO(d.id) from DebitDocument d where d.customer.id IN :customerIds")
//    @Query(value = "Select new com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO(e.id) from DebitDocument e where e.customer.id in:customerIds")
//    List<CustomDebitDocumentDTO> findCustomDebitDocumentsByCustomerIds(@Param("customerIds") List<Integer> customerIds);


//    @Query(value = "Select e from DebitDocument e where e.customer.id in:customerIds")
//    List<DebitDocument> findAllByCustomerIds(@Param("customerIds") List<Integer> customerIds);

    //select * from adoptrevenuemanagement.tbltdebitdocument t where subscriberid in (select t2.custid  from adoptrevenuemanagement.tblcustomers t2 where t2.MVNOID = 2)

//    @Query(value = "select * from tbltdebitdocument t where subscriberid in (select t2.custid from adoptrevenuemanagement.tblcustomers t2 where t2.MVNOID =:mvnoId)",nativeQuery = true)
//    List<DebitDocument> findAllByMvnoId(Integer mvnoId);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO(d.id, d.totalamount, cust.username, d.billdate, d.docnumber) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId")
    List<CustomDebitDocumentDTO> findAllByMvnoId(Integer mvnoId);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO(d.id, d.totalamount, cust.username, d.billdate, d.docnumber) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billdate >=:billDate")
    List<CustomDebitDocumentDTO> findAllByMvnoIdAndBillDate(Integer mvnoId, LocalDateTime billDate);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO(d.id, d.totalamount, cust.username, d.billdate, d.docnumber) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus != 'VOID' ")
    List<CustomDebitDocumentDTO> findAllByMvnoIdAndStatusIsNotVoid(Integer mvnoId);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.CustomDebitDocumentDTO(d.id, d.totalamount, cust.username, d.billdate, d.docnumber) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus != 'VOID' and d.billdate >=:billDate")
    List<CustomDebitDocumentDTO> findAllByMvnoIdAndStatusIsNotVoidAndBillDate(Integer mvnoId, LocalDateTime billDate);


//    Get total amount from DebitDoc by mvno


    /// //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Query(value = "SELECT SUM(d.totalamount)" +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE d.billrunstatus != 'Cancel' and cust.mvnoId = :mvnoId")
    Double getAmountByMvnoId(Integer mvnoId);

    @Query(value = "SELECT SUM(d.totalamount) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE d.billrunstatus != 'Cancel' and cust.mvnoId = :mvnoId and d.billdate >=:billDate")
    Double getAmountByMvnoIdAndBillDate(Integer mvnoId, LocalDateTime billDate);

    @Query(value = "SELECT SUM(d.totalamount) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus NOT IN ('VOID', 'Cancel')")
    Double getAmountByMvnoIdAndStatusIsNotVoid(Integer mvnoId);

    @Query(value = "SELECT SUM(d.totalamount) " +
            "FROM DebitDocument d " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus  NOT IN ('VOID', 'Cancel') and d.billdate >=:billDate")
    Double getAmountByMvnoIdAndStatusIsNotVoidAndBillDate(Integer mvnoId, LocalDateTime billDate);

    // Get total amount by charge

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO(dd.chargetype, dd.totalamount) " +
            "FROM com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails dd " +
            "JOIN DebitDocument d on d.id = dd.debitdocumentid " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId " +
            "GROUP BY dd.chargetype")
    List<DebitDocDetailDTO> getAmountFromDebitDocdetailByMvnoId(Integer mvnoId);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO(dd.chargetype, dd.totalamount) " +
            "FROM com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails dd " +
            "JOIN DebitDocument d on d.id = dd.debitdocumentid " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billdate >=:billDate " +
            "GROUP BY dd.chargetype")
    List<DebitDocDetailDTO> getAmountFromDebitDocdetailByMvnoIdAndBillDate(Integer mvnoId, LocalDateTime billDate);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO(dd.chargetype, SUM(dd.totalamount)) " +
            "FROM com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails dd " +
            "JOIN DebitDocument d on d.id = dd.debitdocumentid " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus != 'VOID' " +
            "GROUP BY dd.chargetype")
    List<DebitDocDetailDTO> getAmountFromDebitDocdetailByMvnoIdAndStatusIsNotVoid(Integer mvnoId);

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO(dd.chargetype, SUM(dd.totalamount)) " +
            "FROM com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails dd " +
            "JOIN DebitDocument d on d.id = dd.debitdocumentid " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus != 'VOID' and d.billdate >= :billDate " +
            "GROUP BY dd.chargetype")
    List<DebitDocDetailDTO> getAmountFromDebitDocdetailByMvnoIdAndStatusIsNotVoidAndBillDate(Integer mvnoId, LocalDateTime billDate);


    @Query(value = "SELECT dd.chargetype, SUM(dd.totalamount) " +
            "FROM com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails dd " +
            "JOIN DebitDocument d on d.id = dd.debitdocumentid " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus != 'VOID' and d.billdate >= :billDate " +
            "GROUP BY dd.chargetype")
    List<Object[]> findChargetypeTotalAmount(@Param("mvnoId") Integer mvnoId, @Param("billDate") LocalDateTime billDate);


    boolean existsByCustpackrelidAndDiscountIsGreaterThan(Integer custpackrelid, double disAmt);

    /**
     * SQL query
     * select dd.debitdocdetailid, dd.debitdocumentid, d.debitdocumentnumber, dd.startdate, dd.enddate, d.billdate, d.totalamount, dd.totalamount as chargeamount, d.subscriberid, cust.MVNOID, dd.chargetype
     * from tbltdebitdocumentdetail dd join tbltdebitdocument d on d.debitdocumentid = dd.debitdocumentid
     * join tblcustomers cust on d.subscriberid = cust.custid
     * where cust.MVNOID = 8 and d.billdate  <= "2024-04-15 23:59:59" and d.billdate  >= "2024-04-01 00:00:00" ;
     */

    @Query(value = "SELECT new com.adopt.revenuemanagement.core.dto.invoice.DebitDocDetailDTO(dd.chargetype, dd.totalamount,dd.tax, dd.subtotal, dd.debitdocdetailid, d.docnumber, cust.username, d.billdate) " +
            "FROM com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails dd " +
            "JOIN DebitDocument d on d.id = dd.debitdocumentid " +
            "JOIN Charge c on c.id = dd.chargeid " +
            "JOIN com.adopt.revenuemanagement.core.entity.customers.Customers cust ON d.customer.id = cust.id " +
            "WHERE cust.mvnoId = :mvnoId and d.billrunstatus  NOT IN ('VOID', 'Cancel', 'Cancelled') and  dd.mvnodebitdocumentid is null and d.startdate >= :fromDate and d.startdate < :toDate and dd.totalamount > 0  and c.mvnoId = 1 and d.isDelete = 0")
    List<DebitDocDetailDTO> getDebitDocDTOByMvnoAndBillDate(Integer mvnoId, LocalDateTime fromDate, LocalDateTime toDate);


    @Query("SELECT MIN(d.billdate) FROM DebitDocument d WHERE d.id IN :ids")
    LocalDateTime findMinStartDateByDebitDocIds(@Param("ids") List<Integer> debitDocId);

    @Query("SELECT MAX(d.endate) FROM DebitDocument d WHERE d.id IN :ids")
    LocalDateTime findMaxEndDateByDebitDocIds(@Param("ids") List<Integer> debitDocId);

/*
    @Query("SELECT new com.adopt.revenuemanagement.core.controller.invoice.postpaid.MvnoDebitDocDetailsPojo(t1.id, \n" +
            "    t1.docnumber,\n" +
            "    t1.customer.id,\n" +
            "    t1.startdate,\n" +
            "    t1.endate,\n" +
            "    t1.totalamount ,\n" +
            "    t2.username)\n" +
            "FROM \n" +
            "    DebitDocument t1\n" +
            "JOIN \n" +
            "    Customers t2  ON t1.customer = t2.id \n" +
            "WHERE\n" +
            "    t1.id IN :custDebitDocIds")
    Page<MvnoDebitDocDetailsPojo> findInvoiceDetailsofCusMvno(@Param("custDebitDocIds") List<Integer> custDebitDocIds, Pageable pageable);
*/

    @Query(value = "SELECT d.debitdocumentid AS debitDocumentId, " +
            "       d.debitdocumentnumber AS docnumber, " +
            "       d.subscriberid AS customerid, " +
            "       DATE(d.startdate) AS startdate, " +
            "       DATE(d.enddate) AS enddate, " +
            "       COALESCE(SUM(dd.totalamount), 0) AS oamamount, " +
            "       c.username, " +
            "       d.totalamount AS totalAmount " +
            "FROM tbltdebitdocument as d " +
            "INNER JOIN tblcustomers as c ON c.custid = d.subscriberid " +
            "INNER JOIN tbltdebitdocumentdetail as dd ON d.debitdocumentid = dd.debitdocumentid " +
            "INNER JOIN tblmcharges as ch ON dd.chargeid = ch.chargeid " +
            "WHERE dd.mvnodebitdocumentid = :mvnoDebitDocId " +
            " AND d.billrunstatus != 'Cancel'  AND ch.mvnoid = 1 " +
            "GROUP BY d.debitdocumentid, d.debitdocumentnumber, d.subscriberid, " +
            "         d.startdate, d.enddate, c.username, d.totalamount " +
            "ORDER BY d.subscriberid DESC",
            countQuery = "SELECT COUNT(*) FROM tbltdebitdocument as d " +
                    "JOIN tbltdebitdocumentdetail as dd ON d.debitdocumentid = dd.debitdocumentid " +
                    "JOIN tblmcharges as ch ON dd.chargeid = ch.chargeid " +
                    "WHERE dd.mvnodebitdocumentid = :mvnoDebitDocId " +
                    "  AND ch.mvnoid = 1",
            nativeQuery = true)
    Page<MvnoDebitDocDetailsProjection> findMvnoDebitDocDetailsNative(
            @Param("mvnoDebitDocId") Integer mvnoDebitDocId,
            Pageable pageable);

    @Query(value = "SELECT d.debitdocumentid AS debitDocumentId, " +
            "       d.debitdocumentnumber AS docnumber, " +
            "       d.subscriberid AS customerid, " +
            "       DATE(d.startdate) AS startdate, " +
            "       DATE(d.enddate) AS enddate, " +
            "       COALESCE(SUM(dd.totalamount), 0) AS oamamount, " +
            "       c.username, " +
            "       d.totalamount AS totalAmount " +
            "FROM tbltdebitdocument as d " +
            "INNER JOIN tblcustomers as c ON c.custid = d.subscriberid " +
            "INNER JOIN tbltdebitdocumentdetail as dd ON d.debitdocumentid = dd.debitdocumentid " +
            "INNER JOIN tblmcharges as ch ON dd.chargeid = ch.chargeid " +
            "WHERE dd.mvnodebitdocumentid = :mvnoDebitDocId " +
            " AND d.billrunstatus != 'Cancel' AND ch.mvnoid = 1 " +
            "GROUP BY d.debitdocumentid, d.debitdocumentnumber, d.subscriberid, " +
            "         d.startdate, d.enddate, c.username, d.totalamount " +
            "ORDER BY d.subscriberid DESC",
            nativeQuery = true)
    List<MvnoDebitDocDetailsProjection> findMvnoDebitDocDetailsNative(@Param("mvnoDebitDocId") Integer mvnoDebitDocId);


    DebitDocument getByCustomerId(Integer customerId);

    @Query(value = "SELECT * FROM TBLTDEBITDOCUMENT t " +
            "WHERE t.debitdocumentid = " +
            "(SELECT t2.invoiceid FROM tbltcreditdoc t2 WHERE t2.referenceno = :referenceNo)",
            nativeQuery = true)
    DebitDocument findByReferenceNo(@Param("referenceNo") String referenceNo);

    @Query(value = "SELECT t.debitdocumentid as debitDocumentId,t.subscriberid as subscriberId FROM TBLTDEBITDOCUMENT t WHERE (debitdocumentnumber is null OR debitdocumentnumber='') and used_by_thread=0 and t.billrunstatus not in ('VOID', 'Cancelled')", nativeQuery = true)
    List<DebitDocData> findByDocnumberIsEmptyAndUsedByThreadIsFalse();

    @Query(value = "UPDATE TBLTDEBITDOCUMENT t SET t.used_by_thread=1 WHERE t.debitdocumentid in (:ids)", nativeQuery = true)
    void updateByDebitDocIds(@Param("ids") List<Integer> ids);

    @Modifying
    @Transactional
    @Query(value = "UPDATE TBLTDEBITDOCUMENT SET xmldocument=:xml WHERE debitdocumentid=:id ", nativeQuery = true)
    void updateXML(@Param("id") Integer id, @Param("xml") String xml);

    @Query("Select new com.adopt.revenuemanagement.core.dto.invoice.DebitDocCustDto(deb.id, deb.customer.id) " +
            "from DebitDocument deb " +
            "where deb.docnumber = :docnumber and " +
            "deb.customer.id = (SELECT m.custInvoiceRefId from Mvno m where m.clientId = :clientid)")
    DebitDocCustDto findDebitDocumentIdByDocNumberAndMvnoId(
            @Param("docnumber") String docnumber,
            @Param("clientid") String clientid);


    @Query(value = "SELECT t.debitdocumentid  FROM TBLTDEBITDOCUMENT t WHERE (is_delete=true OR billrunstatus='VOID') AND t.debitdocumentid IN (:debitDocumentIds)", nativeQuery = true)
    List<Integer> findDebitDocumentIdsByBillRunStatusIsVoidOrIsDeleteIsTrueAndDebitDocIdsIn(@Param("debitDocumentIds") List<Integer> debitDocumentIds);

    @Query("SELECT new com.adopt.revenuemanagement.InvoiceIntigration.SendInvoiceDTO(dd.id,dd.docnumber,dd.billdate,ddd.subtotal,dt.amount,dd.totalamount , mv.clientId , dd.customer.mvnoId , dd.customer.customerNid , dd.customer.customerVrn , dd.customer.pan , dd.customer.passportNo, dd.customer.drivingLicence , dd.customer.firstname , dd.customer.lastname , dd.customer.mobile) " +
            "FROM DebitDocument dd " +
            "JOIN DebitDocDetails ddd ON dd.id = ddd.debitdocumentid " +
            "LEFT JOIN DebitDocumentTAXRel dt ON dd.id = dt.debitdocumentid " +
            "LEFT JOIN dd.customer c " +
            "LEFT JOIN Mvno mv ON mv.id = CAST(c.mvnoId AS long) " +
            "WHERE dd.qrCode IS NULL and c.pan IS NOT NULL and dd.id IN :debitdocIds " +
            "ORDER BY dt.id ASC")
    List<SendInvoiceDTO> findDebitDocumentsWithTaxesAsList(@Param("debitdocIds") List<Integer> debitdocIds);

    @Query("select  new com.adopt.revenuemanagement.core.controller.invoice.postpaid.DebitDocNumberMappingPojo( t.id,t.docnumber,t.billrunstatus) from DebitDocument t where t.billrunstatus !='VOID'  and t.isDelete=false and t.paymentStatus!='Fully Paid' and t.customer.id in (:custIds)")
    List<DebitDocNumberMappingPojo> findDebitDocumentByCustId(List<Integer> custIds);

    @Query("SELECT new com.adopt.revenuemanagement.core.controller.invoice.postpaid.DebitShowDocumentPojo(deb.id, deb.docnumber,deb.createdByName, deb.tax,deb.totalamount,deb.adjustedAmount,deb.subtotal,deb.billrunstatus, deb.customer.status) " +
            "FROM DebitDocument deb " +
            "WHERE deb.custpackrelid = :custpackrelid ")
    List<DebitShowDocumentPojo> findAllInvoiceByCustomerPlanMappingId(Integer custpackrelid);

    @Query("SELECT new com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocumentDTOForAdjustment(d.id, d.totalamount, d.adjustedAmount,d.customer.id) " +
            "FROM DebitDocument d " +
            "WHERE d.customer.id IN :custIds " +
            "AND d.paymentStatus NOT IN ('Fully Paid', 'Cancelled') " +
            "AND (d.totalamount - d.adjustedAmount) >= 0")
    List<DebitDocumentDTOForAdjustment> getDebitDocForPaymentAdjustment(@Param("custIds") List<Integer> custIds);

    @Modifying
    @Transactional
    @Query("UPDATE DebitDocument d SET d.docnumber = :number WHERE d.id = :debitDocId")
    void updateDebitDocumentNumber(@Param("debitDocId") Integer debitDocId, @Param("number") String number);

    @Modifying
    @Transactional
    @Query("UPDATE DebitDocument d SET d.billrunstatus = :status WHERE d.id = :debitDocId")
    void updateDebitDocumentBillRunStatus(@Param("debitDocId") Integer debitDocId, @Param("status") String status);

    @Query("SELECT d FROM DebitDocument d " +
            "WHERE d.customer.id = :custId " +
            "AND d.billrunstatus NOT IN :excludedStatuses " +
            "AND d.isDelete = false " +
            "AND d.paymentStatus IN :paymentStatuses")
    List<DebitDocument> findDebitDocumentsByCustId(
            @Param("custId") Integer custId,
            @Param("excludedStatuses") List<String> excludedStatuses,
            @Param("paymentStatuses") List<String> paymentStatuses);


    @Modifying
    @Transactional
    @Query("UPDATE DebitDocument d SET d.qrCode = :qrCode WHERE d.id = :debitDocId")
    void updateDebitDocumentQr(@Param("debitDocId") Integer debitDocId, @Param("qrCode") String qrCode);

    @Query("Select  d from DebitDocument d where  d.custpackrelid = :custPlanmappigId")
    DebitDocument findByCprId(Integer custPlanmappigId);

    @Query(value = "select * from TBLTDEBITDOCUMENT t where t.billrunstatus not in (:status) ORDER BY t.debitdocumentid desc", nativeQuery = true)
    List<DebitDocument> findAllByBillRunStatusNotIn(List<String> status);

    @Query(value = "select debitdocumentid from TBLTDEBITDOCUMENT t where t.billrunstatus not in (:status) ORDER BY t.debitdocumentid desc", nativeQuery = true)
    List<Integer> findAllDebitDocIdByBillRunStatusNotIn(List<String> status);

    @Query(value = "select debitdocumentid from TBLTDEBITDOCUMENT t JOIN tblcustomers c ON t.subscriberid = c.custid where t.billrunstatus not in (:status) AND c.MVNOID = :mvnoId ORDER BY t.debitdocumentid desc", nativeQuery = true)
    List<Integer> findAllDebitDocIdByBillRunStatusNotInWithMvnoId(List<String> status, Integer mvnoId);

    @Query(value = "select * from TBLTDEBITDOCUMENT t where t.billrunstatus in (:status) ORDER BY t.debitdocumentid desc", nativeQuery = true)
    List<DebitDocument> findAllByBillRunStatusIn(List<String> status);

    @Query(value = "SELECT t.debitdocumentid, t.debitdocumentnumber, t.subscriberid FROM TBLTDEBITDOCUMENT t WHERE t.billrunstatus IN (:status) ORDER BY t.debitdocumentid DESC ", nativeQuery = true)
    List<Object[]> findDebitDocDetailsByBillRunStatusIn(List<String> status);

    @Query(value = "SELECT t.debitdocumentid, t.debitdocumentnumber, t.subscriberid FROM TBLTDEBITDOCUMENT t JOIN tblcustomers c ON t.subscriberid = c.custid WHERE t.billrunstatus IN (:status) AND c.MVNOID = :mvnoId ORDER BY t.debitdocumentid DESC ", nativeQuery = true)
    List<Object[]> findDebitDocDetailsByBillRunStatusInWithMvnoId(List<String> status, Integer mvnoId);


    @Query(value = "SELECT (t.totalamount - t.adjustedamount) FROM TBLTDEBITDOCUMENT t WHERE t.debitdocumentid < :debitDocId AND t.subscriberid = :custId ORDER BY t.debitdocumentid DESC LIMIT 1", nativeQuery = true)
    Double findPreviousInvoiceRemainingAmount(@Param("debitDocId") Integer debitDocId, @Param("custId") Integer custId);

    @Query(
            value = "SELECT t.plantype, t.validity " +
                    "FROM tblmpostpaidplan t " +
                    "WHERE t.POSTPAIDPLANID = (" +
                    "   SELECT r.planid " +
                    "   FROM tblcustpackagerel r " +
                    "   WHERE r.custpackageid = (" +
                    "       SELECT d.custpackrelid " +
                    "       FROM tbltdebitdocument d " +
                    "       WHERE d.debitdocumentid = :debitDocId))",
            nativeQuery = true)
    Object[] findPlanTypeByDebitDocumentId(@Param("debitDocId") Integer debitDocId);

    @Query(
            value = "SELECT t.startdate " +
                    "FROM tbltdebitdocument t " +
                    "WHERE t.subscriberid = :subscriberId " +
                    "ORDER BY t.debitdocumentid ASC LIMIT 1",
            nativeQuery = true)
    Timestamp findFirstDebitDocumentStartDate(@Param("subscriberId") Integer subscriberId);


    @Query(
            value = "SELECT t.billing_cycle " +
                    "FROM tbltcustchargehistory t " +
                    "WHERE t.cust_id = :custId " +
                    "AND t.plan_id = ( " +
                    "    SELECT c.planid " +
                    "    FROM tblcustpackagerel c " +
                    "    WHERE c.custpackageid = ( " +
                    "        SELECT d.custpackrelid " +
                    "        FROM tbltdebitdocument d " +
                    "        WHERE d.debitdocumentid = :debitDocumentId " +
                    "    ) " +
                    ") " +
                    "ORDER BY t.billing_cycle ASC LIMIT 1",
            nativeQuery = true)
    Integer findLowestBillingCycle(@Param("custId") Integer custId, @Param("debitDocumentId") Integer debitDocumentId);


    @Query(value = "SELECT t.plangroup FROM tblmpostpaidplan t " +
            "WHERE t.POSTPAIDPLANID = (" +
            "SELECT t1.planid FROM tblcustpackagerel t1 " +
            "WHERE t1.custpackageid = (" +
            "SELECT t2.custpackrelid FROM tbltdebitdocument t2 " +
            "WHERE t2.debitdocumentid = :debitDocId))", nativeQuery = true)
    String findPlanGroupByDebitDocumentId(@Param("debitDocId") Integer debitDocId);

    @Query(value = "SELECT t.offerprice FROM tblmpostpaidplan t " +
            "WHERE t.POSTPAIDPLANID = (" +
            "SELECT t1.planid FROM tblcustpackagerel t1 " +
            "WHERE t1.custpackageid = (" +
            "SELECT t2.custpackrelid FROM tbltdebitdocument t2 " +
            "WHERE t2.debitdocumentid = :debitDocId))", nativeQuery = true)
    Optional<Double> findOfferPriceByDebitDocumentId(@Param("debitDocId") Integer debitDocId);

    @Query(value = "SELECT t.NAME FROM tblmpostpaidplan t " +
            "WHERE t.POSTPAIDPLANID = (" +
            "SELECT t1.planid FROM tblcustpackagerel t1 " +
            "WHERE t1.custpackageid = (" +
            "SELECT t2.custpackrelid FROM tbltdebitdocument t2 " +
            "WHERE t2.debitdocumentid = :debitDocId))", nativeQuery = true)
    Optional<String> findPlanNameByDebitDocumentId(@Param("debitDocId") Integer debitDocId);

    @Modifying
    @Transactional
    @Query("UPDATE DebitDocument d SET d.document = :document WHERE d.id = :debitDocId")
    void updateDebitDocumentXmlDocument(@Param("debitDocId") Integer debitDocId, @Param("document") String document);

    @Query("SELECT new com.adopt.revenuemanagement.core.service.prepaid.DebitDocCustDTO(" +
            "d.id , d.custpackrelid, d.customer.username, d.totalamount) " +
            "FROM DebitDocument d WHERE d.id = :invoiceId")
    DebitDocCustDTO findDebitDocById(@Param("invoiceId") Integer invoiceId);


    @Query("SELECT d.docnumber FROM DebitDocument d WHERE d.id = :id")
    String findDocnumberById(@Param("id") Integer id);


    @Query("SELECT d.totalamount FROM DebitDocument d WHERE d.id = :id")
    Double findTotalAmountById(@Param("id") Integer id);

    @Query("SELECT new com.adopt.revenuemanagement.core.service.prepaid.TrialDebitDocCustDTO(" +
            "t.id , t.custpackrelid, t.customer.username, t.totalamount) " +
            "FROM TrialDebitDocument t WHERE t.id = :invoiceId")
    TrialDebitDocCustDTO findTrialDebitDocById(@Param("invoiceId") Integer invoiceId);

    @Query(value = "SELECT debitdocumentid, debitdocumentnumber FROM tbltdebitdocument WHERE debitdocumentid IN (:ids)", nativeQuery = true)
    List<Object[]> findDocNumberByIds(@Param("ids") List<Integer> ids);


    @Query(value = "SELECT d.* FROM tbltdebitdocument d " +
            "JOIN tblcustchargedtls c ON d.debitdocumentid = c.debitdocid " +
            "WHERE c.chargetype = 'REFUNDABLE' AND c.custid = :custId", nativeQuery = true)
    List<DebitDocument> findRefundableDebitDocuments(@Param("custId") Integer id);

    @Query(value = "SELECT COUNT(DISTINCT d.debitdocumentid) " +
            "FROM TBLTDEBITDOCUMENT d " +
            "JOIN tbltdebitdocumentdetail dd ON d.debitdocumentid = dd.debitdocumentid " +
            "WHERE d.subscriberid = :subscriberId " +
            "AND dd.planid = :planId " +
            "AND ABS(d.totalamount - d.adjustedamount) <= 0.1", nativeQuery = true)
    long countFullyPaidInvoicesNative(@Param("subscriberId") Integer subscriberId,
                                      @Param("planId") Integer planId);

    @Query(
            value = "SELECT dd.custpackrelid AS cprid " +
                    "FROM TBLTDEBITDOCUMENT d " +
                    "JOIN tbltdebitdocumentdetail dd " +
                    "ON d.debitdocumentid = dd.debitdocumentid " +
                    "WHERE d.subscriberid = :subscriberId " +
                    "AND dd.chargetype = 'ADVANCE' " +
                    "AND d.status != 'STOP' " +
                    "ORDER BY d.debitdocumentid DESC",
            nativeQuery = true
    )
    List<Integer> findCustPackRelIdsBySubscriberIdAndAdvanceCharge(@Param("subscriberId") Integer subscriberId);

    @Query(
            value = "SELECT dd.custpackrelid AS cprid " +
                    "FROM TBLTDEBITDOCUMENT d " +
                    "JOIN tbltdebitdocumentdetail dd " +
                    "ON d.debitdocumentid = dd.debitdocumentid " +
                    "WHERE d.debitdocumentid = :debitDocId " +
                    "AND dd.chargetype = 'ADVANCE' " +
                    "AND d.status != 'STOP' " +
                    "ORDER BY d.debitdocumentid DESC",
            nativeQuery = true
    )
    List<Integer> findCustPackRelIdsBydebitDocIdAndAdvanceCharge(@Param("debitDocId") Integer debitDocId);

    @Query("SELECT d.status FROM DebitDocument d WHERE d.id = :id")
    String findStatusById(@Param("id") Integer id);



    @Query(
            value = "SELECT SUM(dd.totalamount) AS total_amount_sum, " +
                    "SUM(dd.tax) AS total_tax_sum, " +
                    "SUM(dd.subtotal) AS total_subtotal_sum " +
                    "FROM tbltdebitdocumentdetail dd " +
                    "WHERE dd.debitdocdetailid IN :ids",
            nativeQuery = true
    )
    Map<String, Object> getDebitDocDetailSums(@Param("ids") List<Integer> ids);

    @Modifying
    @Transactional
    @Query("UPDATE DebitDocument d SET d.billrunstatus = 'Cancelled' WHERE d.id = :id")
    void cancelBillRunStatusById(@Param("id") Integer id);

    @Query(value = "SELECT COUNT(*) FROM tbltdebitdocument t WHERE t.subscriberid = :custId and t.startdate = :startDate", nativeQuery = true)
    long countDebitdocByStartDate( @Param("custId") Integer custId, @Param("startDate") LocalDate startDate);

    @Query("SELECT COUNT(d) FROM DebitDocument d WHERE d.customer.id = :customerId AND d.isDelete = FALSE AND d.billrunstatus != 'VOID' AND d.startdate <= :newEndDate AND d.endate >= :newStartDate AND d.isDirectChargeInvoice = false ")
    long countOverlappingInvoices(
            @Param("customerId") Integer customerId,
            @Param("newStartDate") LocalDateTime newStartDate,
            @Param("newEndDate") LocalDateTime newEndDate
    );

    @Query("SELECT MAX(d.endate) FROM DebitDocument d WHERE d.customer.id = :customerId AND d.isDelete = false AND d.billrunstatus != 'VOID'")
    LocalDateTime findLatestEndDateByCustomerId(@Param("customerId") Integer customerId);

    @Query(value = "SELECT debitdocumentnumber " + "FROM tbltdebitdocument " + "WHERE debitdocumentid = :id", nativeQuery = true)
    String findInvoiceNumberByDebitDocId(@Param("id") Integer debitDocId);

    @Query("SELECT d.id FROM DebitDocument d WHERE d.customer.id = :custId AND d.billrunstatus = 'Cancelled'")
    List<Integer> findCancelledInvoiceIds(@Param("custId") Integer custId);

    @Query("SELECT d FROM DebitDocument d " +
            "WHERE d.id IN :ids " +
            "AND LOWER(d.billrunstatus) NOT IN ('void','cancel') " +
            "AND LOWER(d.status) <> 'void' " +
            "AND d.isDelete = false " +
            "ORDER BY d.id DESC")
    List<DebitDocument> findCancelledOrVoidDebitDocs(@Param("ids") List<Integer> ids);

}
