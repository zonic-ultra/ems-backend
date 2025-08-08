package com.employee_management_system.employee_management_system.service;

import com.employee_management_system.employee_management_system.dto.EmployeeDto;
import com.employee_management_system.employee_management_system.exception.EmployeeAlreadyExistsException;
import com.employee_management_system.employee_management_system.exception.EmployeeNotFoundException;
import com.employee_management_system.employee_management_system.model.Employee;
import com.employee_management_system.employee_management_system.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService{

    private final EmployeeRepository employeeRepository;


    @Override
    public Employee addEmployee(EmployeeDto employeeDto) {
        if (employeeAlreadyExists(employeeDto.getEmail())){
            throw new EmployeeAlreadyExistsException(employeeDto.getEmail() + " email already exists!");
        }

        Employee saveEmp = mapToEntity(employeeDto);

        return employeeRepository.save(saveEmp);
    }

    @Override
    public Employee updateEmployee(EmployeeDto employeeDto, Long employeeId) {
        return employeeRepository.findById(employeeId).map(emp ->{
            emp.setFullName(employeeDto.getFullName());
            emp.setGender(employeeDto.getGender());
            emp.setEmail(employeeDto.getEmail());
            emp.setPhoneNumber(employeeDto.getPhoneNumber());
            emp.setJobTitle(employeeDto.getJobTitle());
            emp.setSalary(employeeDto.getSalary());
            emp.setDateHired(employeeDto.getDateHired());
            return employeeRepository.save(emp);
        }).orElseThrow(()-> new EmployeeNotFoundException("Employee Id: " + employeeId + " not found!"));

    }

    @Override
    public List<Employee> getAllEmployees() {
       return  employeeRepository.findAll();
    }

    @Override
    public Employee getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId).orElseThrow(()-> new EmployeeNotFoundException("Employee Id: " + employeeId + " not found!"));
    }

    @Override
    public String  deleteEmployeeById(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(()-> new EmployeeAlreadyExistsException("Employee Id: " + employeeId + " not found!"));
        employeeRepository.delete(employee);
         return "Employee with Id: " + employeeId + " was successfully deleted!";
    }
   public boolean employeeAlreadyExists(String email){
        return employeeRepository.findByEmail(email).isPresent();
   }

    @Override
    public Employee mapToEntity(EmployeeDto employeeDto) {
        Employee employee = new Employee();

        employee.setFullName(employeeDto.getFullName());
        employee.setGender(employeeDto.getGender());
        employee.setEmail(employeeDto.getEmail());
        employee.setPhoneNumber(employeeDto.getPhoneNumber());
        employee.setJobTitle(employeeDto.getJobTitle());
        employee.setSalary(employeeDto.getSalary());
        employee.setDateHired(employeeDto.getDateHired());

        return employee;
    }

    public long getTotalEmployees() {
        return employeeRepository.count();
    }

}
