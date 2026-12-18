package com.incomer.budget.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incomer.budget.dto.exception.ExceptionDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

	private final ObjectMapper objectMapper;

	public WebSecurityConfig(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Bean
	UrlBasedCorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
		configuration.setAllowedMethods(Arrays.asList("GET","POST", "DELETE", "UPDATE"));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		// Spring Security normally loads the token only when a request needs it. Without a name here it is
		// loaded on every request, so any first request, even one that gets a 401, sets the XSRF-TOKEN cookie
		CsrfTokenRequestAttributeHandler csrfRequestHandler = new CsrfTokenRequestAttributeHandler();
		csrfRequestHandler.setCsrfRequestAttributeName(null);

		http
			.cors(Customizer.withDefaults())

			// The frontend reads the XSRF-TOKEN cookie and sends it back in the X-XSRF-TOKEN header
			.csrf(csrf -> csrf
				.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
				.csrfTokenRequestHandler(csrfRequestHandler))

			.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.POST, "/api/user/register", "/api/user/login").permitAll()
				.anyRequest().authenticated()
			)
			// Without this, every request that gets a 401 would create a session to remember the request
			.requestCache(cache -> cache.disable())
			.exceptionHandling(handling -> handling
				.authenticationEntryPoint((request, response, ex) ->
					writeError(response, HttpStatus.UNAUTHORIZED, "You need to log in first", 1010))
				// No endpoint needs a role, so this only happens when the CSRF token is missing or wrong
				.accessDeniedHandler((request, response, ex) ->
					writeError(response, HttpStatus.FORBIDDEN, "The security token is missing or invalid. Reload the page and try again.", 1011))
			)
			.logout(logout -> logout
				.logoutUrl("/api/user/logout")
				.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
			);

		return http.build();
	}

    @Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Same body as AppExceptionHandler, which these errors never reach because they happen before any controller
	private void writeError(HttpServletResponse response, HttpStatus status, String message, int errorCode) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		objectMapper.writeValue(response.getOutputStream(), new ExceptionDto(LocalDateTime.now(), status, message, errorCode));
	}
}
