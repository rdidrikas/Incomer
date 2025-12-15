package com.incomer.budget.models.user;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

@Entity
public class UserModel {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Username is required.")
    private String username;

    @Email(message = "Email should be valid.")
    @NotNull(message = "Email is required.")
    private String email;

    // This field should only store a securely hashed password, never plain text.
    @NotNull(message = "Password is required.")
    private String passwordHash;

    public UserModel(String username, String passwordHash, String email) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    protected UserModel() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return passwordHash;
    }

    public void setPassword(String password) {
        this.passwordHash = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
