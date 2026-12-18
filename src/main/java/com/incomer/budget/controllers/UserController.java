package com.incomer.budget.controllers;

import com.incomer.budget.dto.user.LoginResponseDto;
import com.incomer.budget.dto.user.UserDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.services.user.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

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
    public ResponseEntity<?> loginUser(@Valid @RequestBody UserLoginDto loginDto,
                                       HttpServletRequest request, HttpServletResponse response) {
        UserModel user = userService.loginUser(loginDto);
        startSession(user.getId(), request, response);
        return ResponseEntity.ok(new LoginResponseDto("User login successful!", user.getId()));
    }

    @GetMapping("/me")
    public UserDto getCurrentUser(@AuthenticationPrincipal Long userId) {
        UserModel user = userService.findUserById(userId);
        return new UserDto(user.getId(), user.getUsername(), user.getEmail());
    }

    // The user id becomes the principal, which the other endpoints read with @AuthenticationPrincipal
    private void startSession(Long userId, HttpServletRequest request, HttpServletResponse response) {
        // A new session id, so that an id someone planted before the login does not become logged in
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(userId, null, List.of()));
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

}
