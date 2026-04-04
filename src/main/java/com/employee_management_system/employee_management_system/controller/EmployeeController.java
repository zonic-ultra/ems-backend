package com.employee_management_system.employee_management_system.controller;

import com.employee_management_system.employee_management_system.dto.EmployeeDto;
import com.employee_management_system.employee_management_system.model.Employee;
import com.employee_management_system.employee_management_system.model.Job;
import com.employee_management_system.employee_management_system.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@CrossOrigin(origins = "https://employee-management-system-blue-five.vercel.app")
@CrossOrigin(origins = "http://localhost:3000") // allow only your React app
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;


    @GetMapping("/total-employees")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Long> getTotalEmployees() {
        long total = employeeService.getTotalEmployees();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/all")
//    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public List<Employee> getAllEmployees(){

        return (List<Employee>) ResponseEntity.ok(employeeService.getAllEmployees()).getBody();
    }

    @GetMapping("/{employeeId}")
//    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public Employee getEmployeeById(@PathVariable Long employeeId){
        return employeeService.getEmployeeById(employeeId);

//        return new ResponseEntity<>(emp, HttpStatus.FOUND);
    }

    @PostMapping("/add")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Employee> addEmployee(@RequestBody @Valid EmployeeDto employeeDto){

        Employee addEmp = employeeService.addEmployee(employeeDto);
        return new ResponseEntity<>(addEmp, HttpStatus.CREATED);
    }

    @PutMapping("/update/{employeeId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Employee> updateEmployee(@RequestBody @Valid EmployeeDto employeeDto, @PathVariable Long employeeId){
        Employee updateEmp = employeeService.updateEmployee(employeeDto, employeeId);

        return new ResponseEntity<>(updateEmp, HttpStatus.ACCEPTED);
    }
    @DeleteMapping("/delete/{employeeId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long employeeId){
        return  ResponseEntity.ok(employeeService.deleteEmployeeById(employeeId));
    }
}
