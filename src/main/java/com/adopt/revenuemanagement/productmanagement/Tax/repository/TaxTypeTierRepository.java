package com.adopt.revenuemanagement.productmanagement.Tax.repository;

import com.adopt.revenuemanagement.productmanagement.Tax.domain.TaxTypeTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxTypeTierRepository extends JpaRepository<TaxTypeTier, Integer> {
}
