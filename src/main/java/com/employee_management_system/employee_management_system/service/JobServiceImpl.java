package com.employee_management_system.employee_management_system.service;

import com.employee_management_system.employee_management_system.dto.JobDto;
import com.employee_management_system.employee_management_system.exception.EmployeeNotFoundException;
import com.employee_management_system.employee_management_system.exception.JobNotFoundException;
import com.employee_management_system.employee_management_system.model.Employee;
import com.employee_management_system.employee_management_system.model.Job;
import com.employee_management_system.employee_management_system.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService{
    private final JobRepository jobRepository;


    @Override
    public Job addJob(JobDto jobDto) {
        Job job = mapToEntity(jobDto);
        return jobRepository.save(job);
    }

    @Override
    public Job updateJob(JobDto jobDto, Long id) {
        return jobRepository.findById(id).map(job ->{
            job.setJobTitle(jobDto.getJobTitle());
            return jobRepository.save(job);
        }).orElseThrow(()-> new JobNotFoundException("Job id: "+ id+" was not found!"));
    }

    @Override
    public Job getJobById(Long jobId) {
        return jobRepository.findById(jobId).orElseThrow(()-> new JobNotFoundException("Job Id: " + jobId + " not found!"));
    }

    @Override
    public String deleteJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new JobNotFoundException("Job id: " + id + " was not found!"));

        job.getEmployees().forEach(emp -> emp.setJob(null)); // unlink employees
        jobRepository.delete(job);

        return "Job with id: " + id + " was successfully deleted!";
    }

    @Override
    public List<Job> getAllJobs() {
         List<Job> jobList = jobRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        jobList.forEach(job -> job.setEmployees(null));

        return jobList;


    }


    @Override
    public long totalJobs() {
        return jobRepository.count();
    }

    @Override
    public Job mapToEntity(JobDto jobDto) {
        Job job = new Job();
        job.setJobTitle(jobDto.getJobTitle());

        return job;
    }
}
