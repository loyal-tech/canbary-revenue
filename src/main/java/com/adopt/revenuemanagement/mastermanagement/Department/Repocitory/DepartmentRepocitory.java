package com.adopt.revenuemanagement.mastermanagement.Department.Repocitory;

import com.adopt.revenuemanagement.mastermanagement.Department.domain.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepocitory extends JpaRepository<Department,Integer> {
}
