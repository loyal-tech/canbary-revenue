package com.adopt.revenuemanagement.core.repository.customer;

import com.adopt.revenuemanagement.core.entity.customers.CustChargeDetails;
import com.adopt.revenuemanagement.core.entity.customers.Customers;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CustChargeDetailsRepository extends JpaRepository<CustChargeDetails, Integer> {
    List<CustChargeDetails> findAllByCustPlanMapppingIdIn(List<Integer> custPlanIds);
    List<CustChargeDetails> findAllByCustomerId(Integer custId);
    CustChargeDetails findAllByDebitdocid(Long deitDocId);
    List<CustChargeDetails> findByDebitdocid(Long deitDocId);
    List<CustChargeDetails> findAllByCustomerInAndIsUsed(List<Customers> customers, boolean isUsed);

    @Modifying
    @Transactional
    @Query("UPDATE CustChargeDetails c SET " +
            "c.nextInstallmentDate = :nextInstallmentDate, " +
            "c.lastInstallmentDate = :lastInstallmentDate, " +
            "c.installmentNo = :installmentNo " +
            "WHERE c.id = :custChargeId")
    void updateInstallmentDatesAndNo(@Param("nextInstallmentDate") LocalDate nextInstallmentDate,
                                     @Param("lastInstallmentDate") LocalDate lastInstallmentDate,
                                     @Param("installmentNo") Integer installmentNo,
                                     @Param("custChargeId") Integer custChargeId);

    @Query(
            value = "SELECT * " +
                    "FROM tblcustchargedtls t " +
                    "WHERE t.debitdocid = :debitDocId " +
                    "AND t.chargetype = 'REFUNDABLE'",
            nativeQuery = true
    )
    List<CustChargeDetails> findRefundableChargesByDebitDocId(@Param("debitdocid") Long debitDocId);

    @Query(
            value =
                    "SELECT ccd.cstchargeid " +
                            "FROM tblcustchargedtls ccd " +
                            "WHERE ccd.custid = :customerId " +
                            "AND ccd.is_used = :isUsed " +
                            "AND ccd.is_deleted = false",
            nativeQuery = true
    )
    List<Integer> findIdsByCustomerIdsAndIsUsed(
            @Param("customerId") Integer customerId,
            @Param("isUsed") boolean isUsed
    );


}
