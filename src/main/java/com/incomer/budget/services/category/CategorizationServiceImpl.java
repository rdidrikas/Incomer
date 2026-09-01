package com.incomer.budget.services.category;

public class CategorizationServiceImpl implements CategorizationService{
    @Override
    public String determineCategory(Long accountId, String bankDescription, String defaultCategory) {
        return "";
    }

    @Override
    public void createRuleIfNotExist(Long userId, String rawKeyword, String assignedCategory, String type) {

    }
}
