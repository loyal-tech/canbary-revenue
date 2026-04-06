package com.adopt.revenuemanagement.productmanagement.Discount.repocitory;



import com.adopt.revenuemanagement.productmanagement.Discount.domain.DiscountMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

//@JaversSpringDataAuditable
@Repository
public interface DiscountMappingRepository extends JpaRepository<DiscountMapping, Integer>{
    List<DiscountMapping> findByDiscountId(Integer discountId);
}
