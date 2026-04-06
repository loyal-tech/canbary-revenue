package com.adopt.revenuemanagement.productmanagement.childcustomer.repo;

import com.adopt.revenuemanagement.productmanagement.childcustomer.entity.ChildCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChildCustomerRepo extends JpaRepository<ChildCustomer,Long> {
    ChildCustomer findByIdAndMvnoId(Long id , Long mvnoId);
    List<ChildCustomer> findByParentCustIdAndMvnoId(Long id, Long mvnoIds);
}
