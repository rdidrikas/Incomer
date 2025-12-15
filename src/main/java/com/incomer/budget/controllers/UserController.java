package com.incomer.budget.controllers;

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

import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping(path = "api/user")
public class UserController {
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        try {
            userService.registerUser(
                registrationDto.name().toLowerCase(), 
                registrationDto.password(),  
                registrationDto.email()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }

    @GetMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @ResponseBody UserLoginDto loginDto) {
        try {
            Boolean success = userService.loginUser(UserLoginDto loginDto);
            return success ? ResponseEntity.status(HttpStatus.ACCEPTED).body("User login successuful!") : ResponseEntity.status(HttpStatus.FORBIDDEN).body("User login unsuccessful!");   
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login failed: " + e.getMessage());
        }

    }

    @GetMapping("/getUsers")
    public @ResponseBody List<UserModel> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/getUserById")
    public ResponseEntity<UserModel> getUserById(@RequestParam Long id) {
        Optional<UserModel> userOptional = userService.findUserById(id);
        if (userOptional.isPresent()) {
            // Status 200 OK with the User object in the body
            return ResponseEntity.ok(userOptional.get());
        } else {
            // Status 404 NOT FOUND with no body
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/getUserByEmail")
    public ResponseEntity<UserModel> getUserByEmail(@RequestParam String email) {
        Optional<UserModel> userOptional = userService.findUserByEmail(email);
        if (userOptional.isPresent()) {
            return ResponseEntity.ok(userOptional.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}