package com.incomer.budget.services.user;

import java.util.Optional;

import com.incomer.budget.models.User;

public interface UserService {
    public void registerUser(String username, String password, String email);
    public Optional<User> findUserByEmail(String email);
    public Optional<User> findUserById(Long id);
    public Iterable<User> getAllUsers();
}
