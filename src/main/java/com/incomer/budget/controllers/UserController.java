package com.incomer.budget.controllers;

import com.incomer.budget.dto.user.LoginResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.services.user.UserService;

import jakarta.validation.Valid;

import com.incomer.budget.dto.user.UserRegistrationDto;
import com.incomer.budget.dto.user.UserLoginDto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/api/user")
public class UserController {
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        UserModel user = userService.registerUser(
            registrationDto.name(), 
            registrationDto.password(),  
            registrationDto.email().trim()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("accountId", user.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody UserLoginDto loginDto) {
        UserModel user = userService.loginUser(loginDto);
        return ResponseEntity.ok(new LoginResponseDto("User login successful!", user.getId()));
    }

    @GetMapping("/getUsers")
    public @ResponseBody List<UserModel> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/getUserById")
    public ResponseEntity<UserModel> getUserById(@RequestParam Long id) {
        return ResponseEntity.ok(userService.findUserById(id));
    }
    
    @GetMapping("/getUserByEmail")
    public ResponseEntity<UserModel> getUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(userService.findUserByEmail(email));
    }

}