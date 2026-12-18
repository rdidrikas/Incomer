package com.incomer.budget;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Users log in through UserController, so Spring Boot should not add its default in-memory user
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class BudgetApplication {

	public static void main(String[] args) {
		SpringApplication.run(BudgetApplication.class, args);
	}

}
