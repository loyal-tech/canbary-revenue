package com.adopt.revenuemanagement.core.vasplan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VasPlanRepository extends JpaRepository<VasPlan, Integer> {

    @Query("SELECT v FROM VasPlan v WHERE v.mvnoId in :mvnoId AND v.isdefault = true AND v.isdelete = false ORDER BY v.id DESC")
    List<VasPlan> findDefaultVasPlansByMvnoIdIn(@Param("mvnoId") List<Integer> mvnoId);

}
