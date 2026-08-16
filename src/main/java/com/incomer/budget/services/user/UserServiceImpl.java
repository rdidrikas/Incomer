package com.incomer.budget.services.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.repositories.user.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserModel registerUser(String username, String password, String email) {
        System.out.println("Registering email: " + email); // debug
        if(userRepository.existsByEmail(email)){
            throw new AppException("User already exists with this email", HttpStatus.CONFLICT, 1006);
        }
        if(password.length() < 6) throw new AppException("Password must be at least 6 characters long", HttpStatus.BAD_REQUEST, 1007);
        UserModel user = new UserModel(username, password, email);
        userRepository.save(user);
        return user;
    }

    @Override
    public UserModel loginUser(UserLoginDto loginDto) {
        UserModel user = findUserByEmail(loginDto.email());
        if(!user.getPassword().equals(loginDto.password())) {
            throw new AppException("Incorrect password", HttpStatus.UNAUTHORIZED, 1005);
        }
        return user;
    }

    @Override
    public UserModel findUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new AppException(
                "User with email: " + email + " not found",
                HttpStatus.NOT_FOUND,
                4041));
    }

    @Override
    public UserModel findUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new AppException(
                "User with ID: " + id + " not found", 
                HttpStatus.NOT_FOUND, 
                4041
            ));
    }


    @Override
    public List<UserModel> getAllUsers() {
        return userRepository.findAll();
    }
}
