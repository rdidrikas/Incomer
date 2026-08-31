package com.incomer.budget.models;

import jakarta.persistence.*;
import lombok.Setter;

@Entity
public class CategoryRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long accountId; // Restricts rules to the specific logged-in user

    @Column(nullable = false)
    private String keyword; // e.g., "MAXIMA", "LIDL", "WOLT"

    @Setter
    @Column(nullable = false)
    private String category; // e.g., "GROCERIES", "GOING_OUT"

    @Column(nullable = false)
    private String type; // "expense" or "income"

    public CategoryRule() {
    }

    public CategoryRule(Long accountId, String keyword, String category, String type) {
        this.accountId = accountId;
        this.keyword = keyword.trim().toUpperCase();
        this.category = category;
        this.type = type;
    }

    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public String getKeyword() { return keyword; }
    public String getCategory() { return category; }
    public String getType() { return type; }

    public void setKeyword(String keyword) { this.keyword = keyword.trim().toUpperCase(); }
}