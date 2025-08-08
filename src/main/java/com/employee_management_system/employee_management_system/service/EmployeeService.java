package com.employee_management_system.employee_management_system.service;

import com.employee_management_system.employee_management_system.dto.EmployeeDto;
import com.employee_management_system.employee_management_system.model.Employee;

import java.util.List;

public interface EmployeeService {
    Employee addEmployee(EmployeeDto employeeDto);
    Employee updateEmployee(EmployeeDto employeeDto, Long employeeId);

    List<Employee> getAllEmployees();
    Employee getEmployeeById(Long employeeId);
    String deleteEmployeeById(Long employeeId);

    boolean employeeAlreadyExists(String email);
    Employee mapToEntity (EmployeeDto employeeDto);
    long getTotalEmployees() ;

}
