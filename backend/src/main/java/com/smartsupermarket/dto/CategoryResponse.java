package com.smartsupermarket.dto;

public class CategoryResponse {
    private Long id;
    private String categoryName;
    private Integer priority;
    private String description;
    private String colorCode;
    private String icon;
    private Boolean active;
    private Long productCount;

    public CategoryResponse() {}

    public CategoryResponse(Long id, String categoryName, Integer priority, String description, String colorCode, String icon, Boolean active, Long productCount) {
        this.id = id;
        this.categoryName = categoryName;
        this.priority = priority;
        this.description = description;
        this.colorCode = colorCode;
        this.icon = icon;
        this.active = active;
        this.productCount = productCount;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColorCode() {
        return colorCode;
    }

    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Long getProductCount() {
        return productCount;
    }

    public void setProductCount(Long productCount) {
        this.productCount = productCount;
    }
}
