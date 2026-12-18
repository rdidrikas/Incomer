package com.incomer.budget.controllers;

import com.incomer.budget.models.user.UserModel;
import com.incomer.budget.repositories.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class UserControllerTest {

    private static final String EMAIL = "ona.testiene@example.com";
    private static final String PASSWORD = "slaptas-zodis-1";

    // 36 letters of two bytes each in UTF-8, which is exactly the 72 byte limit
    private static final String LONGEST_PASSWORD = "ž".repeat(36);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registrationStoresABcryptHash() throws Exception {
        register(PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").isNumber());

        String stored = savedUser().getPassword();
        assertThat(stored).startsWith("$2").isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, stored)).isTrue();
    }

    @Test
    void loginAcceptsTheCorrectPassword() throws Exception {
        register(PASSWORD).andExpect(status().isCreated());

        login(PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(savedUser().getId()));
    }

    @Test
    void loginRejectsAWrongPassword() throws Exception {
        register(PASSWORD).andExpect(status().isCreated());

        expectIncorrectEmailOrPassword(login("kitas-zodis-2"));
    }

    @Test
    void loginRejectsTheStoredHashAsAPassword() throws Exception {
        register(PASSWORD).andExpect(status().isCreated());

        expectIncorrectEmailOrPassword(login(savedUser().getPassword()));
    }

    @Test
    void loginGivesTheSameErrorForAnUnknownEmailAndAWrongPassword() throws Exception {
        register(PASSWORD).andExpect(status().isCreated());
        String unknownEmail = "nera.tokio@example.com";

        String wrongPassword = expectIncorrectEmailOrPassword(login("kitas-zodis-2"));
        String unknownUser = expectIncorrectEmailOrPassword(login(unknownEmail, PASSWORD));

        assertThat(wrongPassword).doesNotContain(EMAIL);
        assertThat(unknownUser).doesNotContain(unknownEmail);
    }

    @Test
    void getUserByEmailStillReturnsNotFoundForAnUnknownEmail() throws Exception {
        mockMvc.perform(get("/api/user/getUserByEmail")
                        .param("email", "nera.tokio@example.com").with(user("tester")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(4041));
    }

    @Test
    void registrationRejectsAPasswordOver72Bytes() throws Exception {
        // 37 characters, but 73 bytes
        register(LONGEST_PASSWORD + "a")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(1009))
                .andExpect(jsonPath("$.message").value(containsString("72 bytes")));

        assertThat(userRepository.existsByEmail(EMAIL)).isFalse();
    }

    @Test
    void aPasswordOfExactly72BytesWorks() throws Exception {
        register(LONGEST_PASSWORD).andExpect(status().isCreated());

        login(LONGEST_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void loginRejectsAPasswordOver72BytesThatStartsWithTheCorrectOne() throws Exception {
        register(LONGEST_PASSWORD).andExpect(status().isCreated());

        // BCrypt ignores everything after 72 bytes, so without a length check this would log in
        expectIncorrectEmailOrPassword(login(LONGEST_PASSWORD + "a"));
    }

    @Test
    void registrationAndLoginDoNotLogCredentials(CapturedOutput output) throws Exception {
        // The captured output also holds what earlier tests in this class printed
        int start = output.getAll().length();

        register(PASSWORD).andExpect(status().isCreated());
        login(PASSWORD).andExpect(status().isOk());
        login("kitas-zodis-2").andExpect(status().isUnauthorized());

        assertThat(output.getAll().substring(start))
                .doesNotContain(EMAIL, PASSWORD, "kitas-zodis-2", savedUser().getPassword());
    }

    @Test
    void userEndpointsDoNotReturnThePasswordHash() throws Exception {
        register(PASSWORD).andExpect(status().isCreated());
        UserModel saved = savedUser();

        expectNoHash(mockMvc.perform(get("/api/user/getUsers").with(user("tester"))), saved);
        expectNoHash(mockMvc.perform(get("/api/user/getUserById")
                .param("id", String.valueOf(saved.getId())).with(user("tester"))), saved);
        expectNoHash(mockMvc.perform(get("/api/user/getUserByEmail")
                .param("email", EMAIL).with(user("tester"))), saved);
    }

    private void expectNoHash(ResultActions result, UserModel saved) throws Exception {
        result.andExpect(status().isOk())
                .andExpect(content().string(containsString(EMAIL)))
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString(saved.getPassword()))));
    }

    private String expectIncorrectEmailOrPassword(ResultActions result) throws Exception {
        return result.andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value(1005))
                .andExpect(jsonPath("$.message").value("Incorrect email or password"))
                .andReturn().getResponse().getContentAsString();
    }

    private UserModel savedUser() {
        return userRepository.findByEmail(EMAIL).orElseThrow();
    }

    private ResultActions register(String password) throws Exception {
        return postJson("/api/user/register", """
                {"name": "Ona", "email": "%s", "password": "%s"}
                """.formatted(EMAIL, password));
    }

    private ResultActions login(String password) throws Exception {
        return login(EMAIL, password);
    }

    private ResultActions login(String email, String password) throws Exception {
        return postJson("/api/user/login", """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password));
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
