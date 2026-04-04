package com.employee_management_system.employee_management_system.controller;

import com.employee_management_system.employee_management_system.dto.JobDto;
import com.employee_management_system.employee_management_system.model.Employee;
import com.employee_management_system.employee_management_system.model.Job;
import com.employee_management_system.employee_management_system.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@CrossOrigin(origins = "http://localhost:3000") // allow only your React app
@RestController
@RequiredArgsConstructor
@RequestMapping("/c/jobs")
public class JobController {
    private final JobService jobService;

    @GetMapping("/total")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Long> getTotalJobs(){
        long total = jobService.totalJobs();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/all")
//    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public List<Job> getAll(){
        return (List<Job>) ResponseEntity.ok(jobService.getAllJobs()).getBody();
    }

    @GetMapping("/{jobId}")
//    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Job> getJobById(@PathVariable Long jobId){
        return new ResponseEntity<>(jobService.getJobById(jobId), HttpStatus.FOUND);
    }

    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Job> addJob(@RequestBody @Valid JobDto jobDto){
        Job add = jobService.addJob(jobDto);

        return  new ResponseEntity<>(add, HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Job> updateJob(@RequestBody @Valid JobDto jobDto, @PathVariable Long id){
        Job update = jobService.updateJob(jobDto, id);

        return new ResponseEntity<>(update, HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public String deleteJob(@PathVariable Long id){
        return jobService.deleteJob(id);
    }

}
