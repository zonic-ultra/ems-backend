package com.employee_management_system.employee_management_system.service;


import com.employee_management_system.employee_management_system.dto.LoginRequest;
import com.employee_management_system.employee_management_system.dto.RegisterRequest;
import com.employee_management_system.employee_management_system.dto.Response;
import com.employee_management_system.employee_management_system.dto.UserDto;
import com.employee_management_system.employee_management_system.model.User;

public interface UserService {
    Response registerUser(RegisterRequest registerRequest);

    Response loginUser(LoginRequest loginRequest);

    Response getAllUsers();

    User getCurrentLoggedInUser();

    Response getUserById(Long id);

    Response updateUser(Long id, UserDto userDto);

    Response deleteUser(Long id);

    User promoteToAdmin(Long userId);

//    Response getUserTransaction(Long id);
}
