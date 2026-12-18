package com.incomer.budget.services.user;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.models.user.UserModel;

public interface UserService {
    public UserModel registerUser(String username, String password, String email);
    public UserModel loginUser(UserLoginDto loginDto);
    public UserModel findUserById(Long id);
}
