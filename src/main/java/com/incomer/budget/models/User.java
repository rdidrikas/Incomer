package com.incomer.budget.models;

import com.incomer.budget.enums.Roles;

public class User {
    private long id;
    private String username;
    private String password;
    private Roles role;

    public User(String username, String password, Roles role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}
