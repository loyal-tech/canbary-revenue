package com.adopt.revenuemanagement.productmanagement.Plan.repository;
import com.adopt.revenuemanagement.core.controller.invoice.postpaid.QosPojo;
import com.adopt.revenuemanagement.productmanagement.Plan.domain.PostpaidPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PostpaidPlanRepo extends JpaRepository<PostpaidPlan, Integer> {
    @Query("SELECT plan.name FROM PostpaidPlan plan where plan.id = :id")
    String findNameById(@Param("id") Integer id);

    @Query("SELECT new com.adopt.revenuemanagement.core.controller.invoice.postpaid.QosPojo(pp.qospolicy, pp.qospolicy_name) " +
            "FROM PostpaidPlan pp  " +
            "WHERE pp.id IN :planids and pp.qospolicy IS NOT NULL AND pp.qospolicy_name IS NOT NULL ")
    QosPojo findQosDetails(@Param("planids") Integer planids);

    @Query("SELECT  pp.qospolicy_name " +
            "FROM PostpaidPlan pp  " +
            "WHERE pp.id=:planid and pp.qospolicy IS NOT NULL AND pp.qospolicy_name IS NOT NULL ")
    String findQosName(@Param("planid") Integer planid);

    @Query("select new PostpaidPlan(p.id,p.name,p.category,p.newOfferPrice) from PostpaidPlan p where p.id=:id")
    PostpaidPlan getLightPostpaidDTO(Integer id);

    @Query(value = "SELECT t.serviceid FROM TBLMPOSTPAIDPLAN t WHERE t.POSTPAIDPLANID = :postpaidPlanId", nativeQuery = true)
    Integer findServiceIdByPostpaidPlanId(@Param("postpaidPlanId") int postpaidPlanId);
}
