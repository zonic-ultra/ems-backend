package com.employee_management_system.employee_management_system.repository;

import com.employee_management_system.employee_management_system.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
}
