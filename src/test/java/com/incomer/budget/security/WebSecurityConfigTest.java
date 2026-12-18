package com.incomer.budget.security;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static com.incomer.budget.security.TestLogins.loggedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WebSecurityConfigTest {

    private static final String REGISTRATION = """
            {"name": "Ona", "email": "ona.testiene@example.com", "password": "slaptas-zodis-1"}
            """;
    private static final String LOGIN = """
            {"email": "ona.testiene@example.com", "password": "slaptas-zodis-1"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext context;

    // Includes the user lookups that were removed, which must not come back as open endpoints
    @ParameterizedTest
    @CsvSource({
            "GET,    /api/user/me",
            "GET,    /api/user/getUsers",
            "GET,    /api/transaction/getTransactions",
            "POST,   /api/transaction/addTransaction",
            "DELETE, /api/transaction/1",
            "POST,   /api/transaction/uploadCsv",
            "POST,   /api/transaction/previewCsv",
            "GET,    /api/categories/income",
            "GET,    /api/categories/expense",
            "POST,   /api/categories/rules/batch",
    })
    void endpointsNeedALogin(String method, String url) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(method), url).with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.errorCode").value(1010))
                .andExpect(jsonPath("$.message").value("You need to log in first"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void aChangeWithoutACsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/categories/rules/batch").with(loggedInAs(1))
                        .contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(1011));
    }

    @Test
    void loginWithoutACsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/user/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(1011));
    }

    // What the browser does: the first request, even one that gets a 401, sets the cookie,
    // and axios copies the cookie into the header of the next request.
    // A new context, because csrf() in any earlier test swaps the real cookie repository for a test one
    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.BEFORE_METHOD)
    void theFirstRequestSetsTheCsrfCookieThatRegistrationAndLoginNeed() throws Exception {
        Cookie token = mockMvc.perform(get("/api/user/me"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");

        assertThat(token).isNotNull();
        assertThat(token.isHttpOnly()).isFalse();

        mockMvc.perform(post("/api/user/register").cookie(token).header("X-XSRF-TOKEN", token.getValue())
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/user/login").cookie(token).header("X-XSRF-TOKEN", token.getValue())
                        .contentType(MediaType.APPLICATION_JSON).content(LOGIN))
                .andExpect(status().isOk());
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.BEFORE_METHOD)
    void aCsrfHeaderThatDoesNotMatchTheCookieIsRejected() throws Exception {
        Cookie token = mockMvc.perform(get("/api/user/me")).andReturn().getResponse().getCookie("XSRF-TOKEN");

        mockMvc.perform(post("/api/user/register").cookie(token).header("X-XSRF-TOKEN", "wrong-token")
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value(1011));
    }

    @Test
    void thereIsNoInMemoryUser() {
        assertThat(context.getBeanNamesForType(UserDetailsService.class)).isEmpty();
    }
}
