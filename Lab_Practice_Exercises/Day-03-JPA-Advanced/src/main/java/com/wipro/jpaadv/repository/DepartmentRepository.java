package com.wipro.jpaadv.repository;

import com.wipro.jpaadv.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {}
