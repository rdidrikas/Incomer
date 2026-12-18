package com.incomer.budget.models;

public class CategoryRuleDto {
    private String keyword;
    private String category;
    private String type;

    public CategoryRuleDto() {}

    public CategoryRuleDto(String keyword, String category, String type) {
        this.keyword = keyword;
        this.category = category;
        this.type = type;
    }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}