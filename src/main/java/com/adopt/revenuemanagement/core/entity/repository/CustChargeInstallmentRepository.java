package com.adopt.revenuemanagement.core.entity.repository;

import com.adopt.revenuemanagement.core.entity.customers.CustChargeInstallment;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CustChargeInstallmentRepository extends JpaRepository<CustChargeInstallment, Integer> {

    CustChargeInstallment findByCustChargeDetails_Id(Integer custChargeDetailsId);

    CustChargeInstallment findByCustChargeHistory_Id(Integer custChargeHistoryId);
    CustChargeInstallment findTopByCustChargeHistory_IdOrderByIdDesc(Integer custChargeHistoryId);



    @Modifying
    @Transactional
    @Query("UPDATE CustChargeInstallment c SET " +
            "c.installmentStartDate = :installmentStartDate, " +
            "c.nextInstallmentDate = :nextInstallmentDate, " +
            "c.lastInstallmentDate = :lastInstallmentDate, " +
            "c.installmentNo = :installmentNo " +
            "WHERE c.custChargeDetails.id = :custChargeId")
    void updateChargeDetailsInstallmentDatesAndNo(@Param("installmentStartDate") LocalDate installmentStartDate,
                                                  @Param("nextInstallmentDate") LocalDate nextInstallmentDate,
                                                  @Param("lastInstallmentDate") LocalDate lastInstallmentDate,
                                                  @Param("installmentNo") Integer installmentNo,
                                                  @Param("custChargeId") Integer custChargeId);

    @Modifying
    @Transactional
    @Query("UPDATE CustChargeInstallment c SET " +
            "c.installmentStartDate = :installmentStartDate, " +
            "c.nextInstallmentDate = :nextInstallmentDate, " +
            "c.lastInstallmentDate = :lastInstallmentDate, " +
            "c.installmentNo = :installmentNo " +
            "WHERE c.custChargeHistory.id = :custChargeId")
    void updateChargeHistoryInstallmentDatesAndNo(@Param("installmentStartDate") LocalDate installmentStartDate,
                                                  @Param("nextInstallmentDate") LocalDate nextInstallmentDate,
                                                  @Param("lastInstallmentDate") LocalDate lastInstallmentDate,
                                                  @Param("installmentNo") Integer installmentNo,
                                                  @Param("custChargeId") Integer custChargeId);

    @Query(value =
            "SELECT CASE WHEN EXISTS ( " +
                    "   SELECT 1 FROM adoptrevenuemanagement.tblcustchargeinstallments i " +
                    "   JOIN adoptrevenuemanagement.tbltcustchargehistory h " +
                    "     ON h.history_id = i.cust_charge_history_id " +
                    "   WHERE h.cust_plan_mapping_id = :custPlanMappingId " +
                    ") THEN 1 ELSE 0 END",
            nativeQuery = true)
    Integer hasInstallments(@Param("custPlanMappingId") Integer custPlanMappingId);

    @Query(value =
            "SELECT i.* " +
                    "FROM adoptrevenuemanagement.tblcustchargeinstallments i " +
                    "JOIN adoptrevenuemanagement.tbltcustchargehistory h " +
                    "  ON h.history_id = i.cust_charge_history_id " +
                    "WHERE h.cust_plan_mapping_id = :custPlanMappingId",
            nativeQuery = true)
    List<CustChargeInstallment> findInstallmentsByCustPlanMappingId(
            @Param("custPlanMappingId") Integer custPlanMappingId
    );

    @Query(
            value = "SELECT COUNT(1) " +
                    "FROM tblcustchargeinstallments i " +
                    "JOIN tbltdebitdocument dd ON dd.subscriberid = i.cust_id " +
                    "JOIN tbltdebitdocumentdetail d ON d.debitdocumentid = dd.debitdocumentid " +
                    "WHERE d.custpackrelid = :custpackrelid " +
                    "AND i.installment_enabled = true " +
                    "AND i.cust_charge_history_id IS NOT NULL",
            nativeQuery = true
    )
    int existsActiveInstallment(
            @Param("custpackrelid") Integer custpackrelid
    );



}
