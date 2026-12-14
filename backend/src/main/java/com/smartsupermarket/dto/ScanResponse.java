package com.smartsupermarket.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ScanResponse {
    private boolean found;
    private String message;
    private Long productId;
    private String barcode;
    private String qrCode;
    private String productName;
    private String brand;
    private String categoryName;
    private String categoryColor;
    private BigDecimal costPrice;
    private BigDecimal sellingPrice;
    private BigDecimal profit;
    private Integer stockQuantity;
    private Double popularityScore;
    private Integer categoryPriority;
    private Double priorityScore;
    private LocalDate expiryDate;
    private String imageUrl;
    
    // Placement details
    private String currentShelfCode;
    private String currentShelfName;
    private String currentSlotCode;
    private Double currentSlotVisibility;
    
    // Recommended placement
    private String recommendedShelfCode;
    private String recommendedSlotCode;
    private String recommendationReason;

    public ScanResponse() {}

    // Getters and Setters
    public boolean isFound() {
        return found;
    }

    public void setFound(boolean found) {
        this.found = found;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryColor() {
        return categoryColor;
    }

    public void setCategoryColor(String categoryColor) {
        this.categoryColor = categoryColor;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    public void setProfit(BigDecimal profit) {
        this.profit = profit;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Double getPopularityScore() {
        return popularityScore;
    }

    public void setPopularityScore(Double popularityScore) {
        this.popularityScore = popularityScore;
    }

    public Integer getCategoryPriority() {
        return categoryPriority;
    }

    public void setCategoryPriority(Integer categoryPriority) {
        this.categoryPriority = categoryPriority;
    }

    public Double getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Double priorityScore) {
        this.priorityScore = priorityScore;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCurrentShelfCode() {
        return currentShelfCode;
    }

    public void setCurrentShelfCode(String currentShelfCode) {
        this.currentShelfCode = currentShelfCode;
    }

    public String getCurrentShelfName() {
        return currentShelfName;
    }

    public void setCurrentShelfName(String currentShelfName) {
        this.currentShelfName = currentShelfName;
    }

    public String getCurrentSlotCode() {
        return currentSlotCode;
    }

    public void setCurrentSlotCode(String currentSlotCode) {
        this.currentSlotCode = currentSlotCode;
    }

    public Double getCurrentSlotVisibility() {
        return currentSlotVisibility;
    }

    public void setCurrentSlotVisibility(Double currentSlotVisibility) {
        this.currentSlotVisibility = currentSlotVisibility;
    }

    public String getRecommendedShelfCode() {
        return recommendedShelfCode;
    }

    public void setRecommendedShelfCode(String recommendedShelfCode) {
        this.recommendedShelfCode = recommendedShelfCode;
    }

    public String getRecommendedSlotCode() {
        return recommendedSlotCode;
    }

    public void setRecommendedSlotCode(String recommendedSlotCode) {
        this.recommendedSlotCode = recommendedSlotCode;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public void setRecommendationReason(String recommendationReason) {
        this.recommendationReason = recommendationReason;
    }
}
