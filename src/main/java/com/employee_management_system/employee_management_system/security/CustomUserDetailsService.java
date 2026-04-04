package com.employee_management_system.employee_management_system.security;

import com.employee_management_system.employee_management_system.exception.UserNotFoundException;
import com.employee_management_system.employee_management_system.model.User;
import com.employee_management_system.employee_management_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(()-> new UserNotFoundException("User Email not found!"));
        return AuthUser.builder()
                .user(user)
                .build();
    }
}
