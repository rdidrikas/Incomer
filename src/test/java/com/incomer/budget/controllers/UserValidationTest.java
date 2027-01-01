package com.incomer.budget.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({
            "'', slaptas-zodis-1, Email is required",
            "ona.testiene@example.com, '', Password is required",
    })
    void loginNamesABlankField(String email, String password, String message) throws Exception {
        String body = """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);

        mockMvc.perform(post("/api/user/login").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(1008))
                .andExpect(jsonPath("$.message").value(message));
    }

    @ParameterizedTest
    @CsvSource({
            "'', ona.testiene@example.com, slaptas-zodis-1, Name is required",
            "Ona, ona-be-eto, slaptas-zodis-1, Email should be valid.",
            "Ona, ona.testiene.example.com, slaptas-zodis-1, Email should be valid.",
            "Ona, ona.testiene@example, slaptas-zodis-1, Email should be valid.",
            "Ona, ona.testiene@example.com, abc, Password must be at least 6 characters",
    })
    void registrationNamesAnInvalidField(String name, String email, String password, String message) throws Exception {
        String body = """
                {"name": "%s", "email": "%s", "password": "%s"}
                """.formatted(name, email, password);

        mockMvc.perform(post("/api/user/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(1008))
                .andExpect(jsonPath("$.message").value(message));
    }

    @Test
    void registrationAcceptsAnEmailWithALongDomainEnding() throws Exception {
        String body = """
                {"name": "Ona", "email": "ona.testiene@studio.technology", "password": "slaptas-zodis-1"}
                """;

        mockMvc.perform(post("/api/user/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").isNumber());
    }
}
