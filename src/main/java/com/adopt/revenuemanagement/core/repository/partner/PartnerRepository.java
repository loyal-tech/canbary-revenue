package com.adopt.revenuemanagement.core.repository.partner;


import com.adopt.revenuemanagement.core.entity.partner.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, Integer> {
}