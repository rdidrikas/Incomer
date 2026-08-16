package com.incomer.budget.services.user;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.models.user.UserModel;
import org.springframework.security.core.userdetails.User;

import java.util.List;

public interface UserService {
    public UserModel registerUser(String username, String password, String email);
    public UserModel loginUser(UserLoginDto loginDto);
    public UserModel findUserByEmail(String email);
    public UserModel findUserById(Long id);
    public List<UserModel> getAllUsers();
}
