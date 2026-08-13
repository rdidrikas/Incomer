package com.incomer.budget.dto.user;

public class LoginResponseDto {
    private String message;
    private Long accountId;

    public LoginResponseDto(String message, Long accountId) {
        this.message = message;
        this.accountId = accountId;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
}
