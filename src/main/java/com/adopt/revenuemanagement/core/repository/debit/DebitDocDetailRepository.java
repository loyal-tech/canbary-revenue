package com.adopt.revenuemanagement.core.repository.debit;

import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocDetails;
import com.adopt.revenuemanagement.core.entity.debitdoc.DebitDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DebitDocDetailRepository extends JpaRepository<DebitDocDetails, Integer> {

    List<DebitDocDetails> findAllByDebitdocumentid(Integer debitdocId);

//    @Query(value ="select t.chargetype from DebitDocDetails t where t.debitdocumentid =:debitdocId ORDER BY t.debitdocdetailid DESC LIMIT 1" )
//    String findByDebitdocumentid(Integer debitdocId);

    @Query(value ="SELECT t.chargetype FROM tbltdebitdocumentdetail t WHERE t.debitdocumentid = :debitdocId ORDER BY t.debitdocdetailid DESC LIMIT 1", nativeQuery = true)
    String findByDebitdocumentid(@Param("debitdocId") Integer debitdocId);

    @Query(value =
            "SELECT MAX(d.enddate) " +
                    "FROM tbltdebitdocumentdetail d " +
                    "JOIN tbltdebitdocument doc ON doc.debitdocumentid = d.debitdocumentid " +
                    "WHERE doc.subscriberid = :customerId",
            nativeQuery = true)
    LocalDateTime findLatestEndDateFromDetails(@Param("customerId") Integer customerId);

    @Modifying
    @Transactional
    @Query("UPDATE DebitDocDetails d SET d.mvnodebitdocumentid = :mvnodebitdocumentid WHERE d.debitdocdetailid IN :ids")
    void updateMvNodeBitDocumentId(@Param("mvnodebitdocumentid") Integer mvnodebitdocumentid, @Param("ids") List<Integer> ids);

    @Query("SELECT d.debitdocumentid FROM DebitDocDetails d WHERE d.debitdocdetailid IN :ids")
    List<Integer> findDebitDocIdByDebitDocDetailsIds(@Param("ids") List<Integer> debitDocDetailsId);

    @Query("SELECT d.debitdocumentid FROM DebitDocDetails d WHERE d.mvnodebitdocumentid= :debitDocId")
    List<Integer> findDebitDocIdByMvnoDebitDocId(@Param("debitDocId") Integer debitDocId);

    @Query("SELECT d FROM DebitDocDetails d WHERE d.mvnodebitdocumentid= :debitDocId")
    List<DebitDocDetails> findDebitDocIdAndServiceIdByMvnoDebitDocId(@Param("debitDocId") Integer debitDocId);
    @Query("SELECT d.debitdocdetailid FROM DebitDocDetails d WHERE d.mvnodebitdocumentid= :debitDocId")
    List<Integer> findDebitDocDetailsIdsByMvnoDebitDocId(@Param("debitDocId") Integer debitDocId);


    @Query("SELECT COUNT(d) FROM DebitDocDetails d WHERE d.mvnodebitdocumentid=  :mvnodebitdocumentid")
    Long countByMvnoDebitDocumentId(@Param("mvnodebitdocumentid") Integer mvnodebitdocumentid);

    @Query(value ="SELECT t.debitdocdetailid FROM tbltdebitdocumentdetail t WHERE t.debitdocumentid IN (:debitDocumentIds) AND t.mvnodebitdocumentid IS NOT NULL", nativeQuery = true)
    List<Integer> findAllDebitDocDetailIdsByDebitDocIds(@Param("debitDocumentIds") List<Integer> debitDocumentIds);


    @Query(value ="SELECT * FROM tbltdebitdocumentdetail t WHERE t.debitdocumentid  = :debitDocumentId AND t.chargetype not in ('REFUNDABLE','CUSTOMER_DIRECT')", nativeQuery = true)
    List<DebitDocDetails> findAllDebitDocDetailsByDebitDocIdAndChargeType(@Param("debitDocumentId") Integer debitDocumentId);

    @Query(
            value = "SELECT d2.* " +
                    "FROM tbltdebitdocumentdetail d2 " +
                    "JOIN TBLTDEBITDOCUMENT dd2 ON d2.debitdocumentid = dd2.debitdocumentid " +
                    "WHERE dd2.subscriberid = :subscriberId " +
                    "AND d2.chargetype = 'VAS_CHARGE' " +
                    "AND dd2.payment_status != 'Cancelled' "+
                    "ORDER BY d2.debitdocdetailid DESC",
            nativeQuery = true
    )
    List<DebitDocDetails> findVasChargeDetailsExcludingAdvanceDocs(@Param("subscriberId") Integer subscriberId);

    @Query(
            value = "SELECT t.startdate, t.enddate " +
                    "FROM tbltdebitdocumentdetail t " +
                    "JOIN tbltdebitdocument d " +
                    "ON t.debitdocumentid = d.debitdocumentid " +
                    "WHERE t.custpackrelid = :custpackrelid " +
                    "AND d.billrunstatus <> 'VOID' " +
                    "AND d.payment_status <> 'Cancelled' " +
                    "ORDER BY t.debitdocdetailid DESC " +
                    "LIMIT 1",
            nativeQuery = true
    )
    List<Object[]> getLatestStartEndDate(@Param("custpackrelid") Integer custpackrelid);

    @Query(value ="select t.vasid from tbltdebitdocumentdetail t where debitdocumentid = :debitDocumentId", nativeQuery = true)
    List<Integer> findVasIdByDebitDocumentId(@Param("debitDocumentId") Integer debitDocumentId);

    @Query(
            value = "SELECT d.startdate, d.enddate, d.chargeid , d.subtotal ,d.tax ,d.discount " +
                    "FROM tbltdebitdocumentdetail d " +
                    "WHERE d.debitdocumentid = :debitDocId " +
                    "AND d.planid IS NOT NULL",
            nativeQuery = true
    )
    List<Object[]> findDetailsWithPlanId(@Param("debitDocId") Integer debitDocId);

    @Query(
            value = "SELECT d.debitdocumentid FROM tbltdebitdocument d " +
                    "JOIN tbltdebitdocumentdetail t " +
                    "ON t.debitdocumentid = d.debitdocumentid " +
                    "WHERE t.custpackrelid IN (:cprList) " +
                    "ORDER BY d.debitdocumentid DESC LIMIT 1",
            nativeQuery = true
    )
    Integer findFirstByCpr(@Param("cprList") List<Integer> cprList);

    @Query(value ="select t.custpackrelid from tbltdebitdocumentdetail t where t.debitdocumentid = :debitDocumentId and t.vasid Is NOT NULL", nativeQuery = true)
    List<Integer> findDebitdocDetailWithByVas(@Param("debitDocumentId") Integer debitDocumentId);

    @Query(value = "SELECT DISTINCT ddd.chargeid FROM tbltdebitdocumentdetail ddd JOIN tbltdebitdocument dd ON dd.debitdocumentid = ddd.debitdocumentid WHERE ddd.debitdocumentid = :debitDocumentId AND dd.is_direct_invoice = 1", nativeQuery = true)
    List<Integer> findChargeIdsByDebitDocumentId(@Param("debitDocumentId") Integer debitDocumentId);

    @Query(value = "SELECT * FROM tbltdebitdocumentdetail WHERE debitdocumentid IN (:debitDocIds)", nativeQuery = true)
    List<DebitDocDetails> findByDebitdocumentidIn(@Param("debitDocIds") List<Integer> debitDocIds);
}
