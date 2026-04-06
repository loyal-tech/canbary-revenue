package com.adopt.revenuemanagement.core.repository.customer;


import com.adopt.revenuemanagement.core.vasplan.VasPlan;
import com.adopt.revenuemanagement.core.vasplan.VasPlanCharge;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
public interface VasPlanChargeRepository extends JpaRepository<VasPlanCharge,Integer>, QuerydslPredicateExecutor<VasPlanCharge> {

    List<VasPlanCharge> findByVasPlanId(Integer vasPlanId);
    //void deleteByVasPlan(VasPlan vasPlan);

    @Modifying
    @Transactional
    @Query("delete from VasPlanCharge v where v.vasPlan = :vasPlan")
    void deleteByVasPlan(@Param("vasPlan") VasPlan vasPlan);

}
