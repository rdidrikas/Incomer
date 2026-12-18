package com.incomer.budget.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

public final class TestLogins {

    private TestLogins() {
    }

    // The same login that UserController stores in the session: the user id is the principal
    public static RequestPostProcessor loggedInAs(long userId) {
        return authentication(UsernamePasswordAuthenticationToken.authenticated(userId, null, List.of()));
    }
}
