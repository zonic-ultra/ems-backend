package com.employee_management_system.employee_management_system.service;

import com.employee_management_system.employee_management_system.dto.EmployeeDto;
import com.employee_management_system.employee_management_system.dto.JobDto;
import com.employee_management_system.employee_management_system.model.Employee;
import com.employee_management_system.employee_management_system.model.Job;

import java.util.List;

public interface JobService {
    Job addJob(JobDto jobDto);
    Job updateJob(JobDto jobDto, Long id);
    String deleteJob(Long id);
    Job getJobById(Long jobId);
    List<Job> getAllJobs();
    long totalJobs();
    Job mapToEntity (JobDto jobDto);

}
