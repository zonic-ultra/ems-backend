package com.employee_management_system.employee_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class EmployeeDto {
    private Long employeeId;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    @NotBlank(message = "Job title is required")
    private String jobTitle;



    @NotNull(message = "Date Hired is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd") // ensures correct date parsing from form
    private LocalDate dateHired;

    @Positive(message = "Salary must be greater than 0")
    private double salary;

}
