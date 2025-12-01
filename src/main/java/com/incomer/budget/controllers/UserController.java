package com.incomer.budget.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.incomer.budget.models.User;
import com.incomer.budget.repositories.user.UserRepository;
import java.util.Optional;

@Controller
@RequestMapping(path = "/user")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/createUser")
    public @ResponseBody String createUser(@RequestParam String name, @RequestParam String password, @RequestParam String email) {
        User user = new User(name, email, password);

        userRepository.save(user);
        return "User created: " + name + " with email: " + email;
    }

    @GetMapping("/getUsers")
    public @ResponseBody Iterable<User> getUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/getUserById")
    public @ResponseBody Optional<User> getUserById(@RequestParam Long id) {
        return id.equals(null) ? Optional.empty() : userRepository.findById(id);
    }
}
