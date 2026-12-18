package com.incomer.budget.models;

import com.incomer.budget.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Setter;

import java.util.Locale;
import java.util.regex.Pattern;

@Entity
public class CategoryRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false)
    private Long userId; // Restricts rules to the specific logged-in user

    @Column(nullable = false)
    private String keyword; // e.g., "MAXIMA", "LIDL", "WOLT"

    @Setter
    @Column(nullable = false)
    private String category; // e.g., "GROCERIES", "GOING_OUT"

    @Setter
    @Enumerated(EnumType.STRING)
    // Not a MySQL ENUM, because ddl-auto=update would not add new values to it
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private TransactionType type;

    @Transient
    private Pattern compiledPattern;

    public CategoryRule() {

    }

    public CategoryRule(Long userId, String keyword, String category, TransactionType type) {
        this.userId = userId;
        this.setKeyword(keyword); // Uses setter to initialize the pattern
        this.category = category;
        this.type = type;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getKeyword() { return keyword; }
    public String getCategory() { return category; }
    public TransactionType getType() { return type; }

    public void setKeyword(String keyword) {
        this.keyword = keyword != null ? keyword.trim().toUpperCase(Locale.ROOT) : "";
        updatePattern();
    }

    // Lazy initialization for JPA/Hibernate instantiation
    public Pattern getCompiledPattern() {
        if (compiledPattern == null && keyword != null) {
            updatePattern();
        }
        return compiledPattern;
    }

    private void updatePattern() {
        if (keyword != null && !keyword.isEmpty()) {
            // Not \b: it fails next to letters like Š and at keywords that start or end with punctuation
            String regex = "(?<![\\p{L}\\p{N}])" + Pattern.quote(this.keyword) + "(?![\\p{L}\\p{N}])";
            this.compiledPattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        }
    }
}