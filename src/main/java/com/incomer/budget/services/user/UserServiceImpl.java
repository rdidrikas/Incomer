package com.incomer.budget.services.user;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.repositories.user.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    // BCrypt only uses the first 72 bytes of a password
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    // Checked against when the email is unknown, so that login takes as long as for a wrong password
    private final String dummyPasswordHash;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.dummyPasswordHash = passwordEncoder.encode("dummy-password-for-unknown-emails");
    }

    @Override
    public UserModel registerUser(String username, String password, String email) {
        if(userRepository.existsByEmail(email)){
            throw new AppException("User already exists with this email", HttpStatus.CONFLICT, 1006);
        }
        if(password.length() < 6) throw new AppException("Password must be at least 6 characters long", HttpStatus.BAD_REQUEST, 1007);
        if(isTooLong(password)) {
            throw new AppException("Password must be at most 72 bytes long. Letters such as ą or ž count as two bytes", HttpStatus.BAD_REQUEST, 1009);
        }
        UserModel user = new UserModel(username, passwordEncoder.encode(password), email);
        userRepository.save(user);
        return user;
    }

    @Override
    public UserModel loginUser(UserLoginDto loginDto) {
        // An unknown email and a wrong password get the same response, so login does not reveal which emails have an account
        Optional<UserModel> user = userRepository.findByEmail(loginDto.email());
        String hash = user.map(UserModel::getPassword).orElse(dummyPasswordHash);
        // matches() ignores everything after 72 bytes, so a longer password has to be rejected here.
        // The unknown email check comes after matches(), so that the slow BCrypt check runs for it too.
        if(isTooLong(loginDto.password()) || !passwordEncoder.matches(loginDto.password(), hash) || user.isEmpty()) {
            throw new AppException("Incorrect email or password", HttpStatus.UNAUTHORIZED, 1005);
        }
        return user.get();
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

    private boolean isTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }
}
