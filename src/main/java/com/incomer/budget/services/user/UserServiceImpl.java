package com.incomer.budget.services.user;

import java.util.Optional;
import java.util.List;

import org.springframework.stereotype.Service;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.repositories.user.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void registerUser(String username, String password, String email) {
        // Implement validation later
        

        UserModel user = new UserModel(username, email, password);
        userRepository.save(user);
    }

    @Override
    public Boolean loginUser(UserLoginDto loginDto) {
        Optional<UserModel> user = findUserByEmail(loginDto.email());
        if(user.isPresent()) {
            return user.get().getPassword().equals(loginDto.password());
        }
        return false;
    }

    @Override
    public Optional<UserModel> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Optional<UserModel> findUserById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return userRepository.findById(id);
    }

    @Override
    public List<UserModel> getAllUsers() {
        return userRepository.findAll();
    }
}
