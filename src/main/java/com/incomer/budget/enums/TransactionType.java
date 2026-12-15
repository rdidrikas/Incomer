package com.incomer.budget.enums;

import com.incomer.budget.exceptions.AppException;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum TransactionType {
    INCOME(IncomeCategories.values()),
    EXPENSE(ExpenseCategories.values());

    private final List<String> categories;

    TransactionType(Enum<?>[] categories) {
        this.categories = Arrays.stream(categories).map(Enum::name).toList();
    }

    // Accepts any letter case
    public static TransactionType parse(String type) {
        return Arrays.stream(values())
                .filter(value -> value.name().equalsIgnoreCase(type))
                .findFirst()
                .orElseThrow(() -> new AppException("Unknown transaction type: " + type, HttpStatus.BAD_REQUEST, 4001));
    }

    // Accepts any letter case, and returns the category as it is stored
    public String parseCategory(String category) {
        return categories.stream()
                .filter(name -> name.equalsIgnoreCase(category))
                .findFirst()
                .orElseThrow(() -> new AppException("Unknown " + lowercaseName() + " category: " + category, HttpStatus.BAD_REQUEST, 4002));
    }

    // How the API sends the type
    public String lowercaseName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
