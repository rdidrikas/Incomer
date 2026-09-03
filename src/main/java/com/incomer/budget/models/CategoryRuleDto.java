package com.incomer.budget.models;

public class CategoryRuleDto {
    private Long userId;
    private String keyword;
    private String category;
    private String type;

    public CategoryRuleDto() {}

    public CategoryRuleDto(Long userId, String keyword, String category, String type) {
        this.userId = userId;
        this.keyword = keyword;
        this.category = category;
        this.type = type;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}