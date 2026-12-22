package com.incomer.budget.services.user;

import com.incomer.budget.dto.user.UserLoginDto;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.repositories.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String DUMMY_HASH = "$2a$10$dummy";
    private static final String EMAIL = "nera.tokio@example.com";
    private static final String PASSWORD = "slaptas-zodis-1";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn(DUMMY_HASH);
        userService = new UserServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    void loginWithAnUnknownEmailChecksThePasswordAgainstTheDummyHash() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        AppException ex = catchThrowableOfType(AppException.class,
                () -> userService.loginUser(new UserLoginDto(EMAIL, PASSWORD)));

        assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(ex.getErrorCode()).isEqualTo(1005);
        verify(passwordEncoder).matches(PASSWORD, DUMMY_HASH);
    }

    @Test
    void loginWithAnUnknownEmailFailsEvenIfThePasswordMatchesTheDummyHash() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.matches(PASSWORD, DUMMY_HASH)).thenReturn(true);

        AppException ex = catchThrowableOfType(AppException.class,
                () -> userService.loginUser(new UserLoginDto(EMAIL, PASSWORD)));

        assertThat(ex.getErrorCode()).isEqualTo(1005);
    }

    @Test
    void theDummyHashIsComputedOnceNotPerLogin() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        for (int i = 0; i < 3; i++) {
            catchThrowableOfType(AppException.class,
                    () -> userService.loginUser(new UserLoginDto(EMAIL, PASSWORD)));
        }

        verify(passwordEncoder, times(1)).encode(anyString());
    }

    @Test
    void registrationTrimsTheEmailBeforeCheckingAndSavingIt() {
        UserModel user = userService.registerUser("Ona", PASSWORD, "  " + EMAIL + " ");

        verify(userRepository).existsByEmail(EMAIL);
        assertThat(user.getEmail()).isEqualTo(EMAIL);
    }
}
