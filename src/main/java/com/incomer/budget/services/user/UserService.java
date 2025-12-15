package com.incomer.budget.services.user;

import java.util.Optional;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.models.user.UserModel;

import java.util.List;

public interface UserService {
    public void registerUser(String username, String password, String email);
    public Boolean loginUser(UserLoginDto loginDto);
    public Optional<UserModel> findUserByEmail(String email);
    public Optional<UserModel> findUserById(Long id);
    public List<UserModel> getAllUsers();
}
