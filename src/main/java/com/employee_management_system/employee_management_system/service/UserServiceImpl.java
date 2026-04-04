package com.employee_management_system.employee_management_system.service;

import com.employee_management_system.employee_management_system.dto.LoginRequest;
import com.employee_management_system.employee_management_system.dto.RegisterRequest;
import com.employee_management_system.employee_management_system.dto.Response;
import com.employee_management_system.employee_management_system.dto.UserDto;
import com.employee_management_system.employee_management_system.enums.UserRole;
import com.employee_management_system.employee_management_system.exception.InvalidCredentialsException;
import com.employee_management_system.employee_management_system.exception.UserNotFoundException;
import com.employee_management_system.employee_management_system.model.User;
import com.employee_management_system.employee_management_system.repository.UserRepository;
import com.employee_management_system.employee_management_system.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public Response registerUser(RegisterRequest registerRequest) {
        UserRole role = registerRequest.getRole() != null ? registerRequest.getRole() : UserRole.USER;

        User userToSave = new User();
        userToSave.setName(registerRequest.getName());
        userToSave.setEmail(registerRequest.getEmail());
        userToSave.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        userToSave.setPhoneNumber(registerRequest.getPhoneNumber());
        userToSave.setRole(role);

        userRepository.save(userToSave);

        return Response.builder()
                .status(200)
                .message("User was successfully registered...")
                .build();
    }

    @Override
    public Response loginUser(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Email not found!"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Password Does Not Match");
        }

        String token = jwtUtils.generateToken(user.getEmail());

        return Response.builder()
                .status(200)
                .message("User login successfully")
                .role(user.getRole())
                .token(token)
                .expirationTime("6 months")
                .build();
    }

    @Override
    public Response getAllUsers() {
        List<User> users = userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        List<UserDto> userDtos = users.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return Response.builder()
                .status(200)
                .message("success")
                .users(userDtos)
                .build();
    }



    @Override
    public User getCurrentLoggedInUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    @Override
    public Response getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return Response.builder()
                .status(200)
                .message("success")
                .user(mapToDto(user))
                .build();
    }

    @Override
    public Response updateUser(Long id, UserDto userDto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (userDto.getEmail() != null) existingUser.setEmail(userDto.getEmail());
        if (userDto.getPhoneNumber() != null) existingUser.setPhoneNumber(userDto.getPhoneNumber());
        if (userDto.getName() != null) existingUser.setName(userDto.getName());
        if (userDto.getRole() != null) existingUser.setRole(userDto.getRole());

        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        userRepository.save(existingUser);

        return Response.builder()
                .status(200)
                .message("User successfully updated")
                .user(mapToDto(existingUser))
                .build();
    }

    @Override
    public Response deleteUser(Long id) {
        userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        userRepository.deleteById(id);

        return Response.builder()
                .status(200)
                .message("User successfully deleted")
                .build();
    }

    @Override
    public User promoteToAdmin(Long userId) {
        User promoteUser = userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException("User not found with Id: " + userId));

        promoteUser.setRole(UserRole.valueOf("ADMIN"));
        return userRepository.save(promoteUser);
    }

    // Manual mapping methods
    private UserDto mapToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    private User mapToEntity(UserDto dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(dto.getRole());
//        user.setCreatedAt(dto.getCreatedAt());
        if (dto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return user;
    }
}
