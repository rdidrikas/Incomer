package com.incomer.budget.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.incomer.budget.models.User;
import com.incomer.budget.services.user.UserService;
import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping(path = "api/user")
public class UserController {
    
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/createUser")
    public @ResponseBody String createUser(@RequestParam String name, @RequestParam String password, @RequestParam String email) {
        userService.registerUser(name, password,  email);
        return "User created: " + name + " with email: " + email;
    }

    @GetMapping("/getUsers")
    public @ResponseBody List<User> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/getUserById")
    public ResponseEntity<User> getUserById(@RequestParam Long id) {
        Optional<User> userOptional = userService.findUserById(id);
        if (userOptional.isPresent()) {
            // Status 200 OK with the User object in the body
            return ResponseEntity.ok(userOptional.get());
        } else {
            // Status 404 NOT FOUND with no body
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/getUserByEmail")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        Optional<User> userOptional = userService.findUserByEmail(email);
        if (userOptional.isPresent()) {
            return ResponseEntity.ok(userOptional.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}