package com.employee_management_system.employee_management_system.controller;


import com.employee_management_system.employee_management_system.dto.Response;
import com.employee_management_system.employee_management_system.model.User;
import com.employee_management_system.employee_management_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
   private final UserService userService;

   @GetMapping("/all")
   @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Response> getAllUsers(){
       return ResponseEntity.ok(userService.getAllUsers());
   }

   @GetMapping("/get/{userId}")
    public ResponseEntity<Response> getUSerById(@PathVariable Long userId){
       return ResponseEntity.ok(userService.getUserById(userId));
   }

   @GetMapping("/current")
   public ResponseEntity<User> getCurrentLoggedInUsers(){
       return ResponseEntity.ok(userService.getCurrentLoggedInUser());
   }

//   @PutMapping("/update/{userId}")
//    public ResponseEntity<Response> updateUser(@PathVariable Long userId, @RequestBody UserDto userDto){
//       return ResponseEntity.ok(userService.updateUser(userId, userDto));
//   }

   @DeleteMapping("/delete/{userId}")
   @PreAuthorize("hasAuthority('SUPER_ADMIN')")
   public ResponseEntity<Response> deleteUser(@PathVariable Long userId){
       return ResponseEntity.ok(userService.deleteUser(userId));
   }

   @PutMapping("/{userId}/role")
   @PreAuthorize("hasAuthority('SUPER_ADMIN')")
   public ResponseEntity<User> updateUserRole(@PathVariable Long userId){
       User promoteUser = userService.promoteToAdmin(userId);
       return new ResponseEntity<>(promoteUser, HttpStatus.ACCEPTED);
   }

}
