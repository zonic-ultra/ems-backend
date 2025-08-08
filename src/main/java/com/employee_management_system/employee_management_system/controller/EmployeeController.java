package com.employee_management_system.employee_management_system.controller;

import com.employee_management_system.employee_management_system.dto.EmployeeDto;
import com.employee_management_system.employee_management_system.model.Employee;
import com.employee_management_system.employee_management_system.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "https://employee-management-system-blue-five.vercel.app")
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;


    @GetMapping("/total-employees")
    public ResponseEntity<Long> getTotalEmployees() {
        long total = employeeService.getTotalEmployees();
        return ResponseEntity.ok(total);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllEmployees(){
        List<Employee> employeeList = employeeService.getAllEmployees();

        return new ResponseEntity<>(employeeList, HttpStatus.FOUND);
    }

    @GetMapping("employee/{employeeId}")
    public Employee getEmployeeById(@PathVariable Long employeeId){
        return employeeService.getEmployeeById(employeeId);

//        return new ResponseEntity<>(emp, HttpStatus.FOUND);
    }

    @PostMapping("/add")
    public ResponseEntity<Employee> addEmployee(@Valid @RequestBody EmployeeDto employeeDto){
        Employee addEmp = employeeService.addEmployee(employeeDto);

        return new ResponseEntity<>(addEmp, HttpStatus.CREATED);
    }

    @PutMapping("/update/{employeeId}")
    public ResponseEntity<Employee> updateEmployee(@Valid @RequestBody EmployeeDto employeeDto, @PathVariable Long employeeId){
        Employee updateEmp = employeeService.updateEmployee(employeeDto, employeeId);

        return new ResponseEntity<>(updateEmp, HttpStatus.ACCEPTED);
    }
    @DeleteMapping("/delete/{employeeId}")
    public String deleteEmployee(@PathVariable Long employeeId){
        return employeeService.deleteEmployeeById(employeeId);
    }
}
