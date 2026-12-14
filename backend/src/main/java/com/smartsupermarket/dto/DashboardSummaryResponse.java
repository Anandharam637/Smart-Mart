package com.smartsupermarket.dto;

import java.util.List;
import java.util.Map;

public class DashboardSummaryResponse {
    private Long totalProducts;
    private Long totalCategories;
    private Long totalShelves;
    private Long totalSlots;
    private Long occupiedSlots;
    private Long availableSlots;
    private Double shelfUtilizationPercentage;
    
    private Long lowStockCount;
    private Long expiringSoonCount;
    private Long highPriorityCount;
    
    private List<ProductResponse> lowStockProducts;
    private List<ProductResponse> expiringSoonProducts;
    private List<ProductResponse> topPopularProducts;
    private List<ProductResponse> topProfitableProducts;
    
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> shelfUtilization;
    private List<Map<String, Object>> priorityDistribution;
    private List<Map<String, Object>> recentScans;
    private List<Map<String, Object>> recentAudits;

    public DashboardSummaryResponse() {}

    // Getters and Setters
    public Long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(Long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Long getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(Long totalCategories) {
        this.totalCategories = totalCategories;
    }

    public Long getTotalShelves() {
        return totalShelves;
    }

    public void setTotalShelves(Long totalShelves) {
        this.totalShelves = totalShelves;
    }

    public Long getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(Long totalSlots) {
        this.totalSlots = totalSlots;
    }

    public Long getOccupiedSlots() {
        return occupiedSlots;
    }

    public void setOccupiedSlots(Long occupiedSlots) {
        this.occupiedSlots = occupiedSlots;
    }

    public Long getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(Long availableSlots) {
        this.availableSlots = availableSlots;
    }

    public Double getShelfUtilizationPercentage() {
        return shelfUtilizationPercentage;
    }

    public void setShelfUtilizationPercentage(Double shelfUtilizationPercentage) {
        this.shelfUtilizationPercentage = shelfUtilizationPercentage;
    }

    public Long getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(Long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public Long getExpiringSoonCount() {
        return expiringSoonCount;
    }

    public void setExpiringSoonCount(Long expiringSoonCount) {
        this.expiringSoonCount = expiringSoonCount;
    }

    public Long getHighPriorityCount() {
        return highPriorityCount;
    }

    public void setHighPriorityCount(Long highPriorityCount) {
        this.highPriorityCount = highPriorityCount;
    }

    public List<ProductResponse> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<ProductResponse> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public List<ProductResponse> getExpiringSoonProducts() {
        return expiringSoonProducts;
    }

    public void setExpiringSoonProducts(List<ProductResponse> expiringSoonProducts) {
        this.expiringSoonProducts = expiringSoonProducts;
    }

    public List<ProductResponse> getTopPopularProducts() {
        return topPopularProducts;
    }

    public void setTopPopularProducts(List<ProductResponse> topPopularProducts) {
        this.topPopularProducts = topPopularProducts;
    }

    public List<ProductResponse> getTopProfitableProducts() {
        return topProfitableProducts;
    }

    public void setTopProfitableProducts(List<ProductResponse> topProfitableProducts) {
        this.topProfitableProducts = topProfitableProducts;
    }

    public List<Map<String, Object>> getCategoryDistribution() {
        return categoryDistribution;
    }

    public void setCategoryDistribution(List<Map<String, Object>> categoryDistribution) {
        this.categoryDistribution = categoryDistribution;
    }

    public List<Map<String, Object>> getShelfUtilization() {
        return shelfUtilization;
    }

    public void setShelfUtilization(List<Map<String, Object>> shelfUtilization) {
        this.shelfUtilization = shelfUtilization;
    }

    public List<Map<String, Object>> getPriorityDistribution() {
        return priorityDistribution;
    }

    public void setPriorityDistribution(List<Map<String, Object>> priorityDistribution) {
        this.priorityDistribution = priorityDistribution;
    }

    public List<Map<String, Object>> getRecentScans() {
        return recentScans;
    }

    public void setRecentScans(List<Map<String, Object>> recentScans) {
        this.recentScans = recentScans;
    }

    public List<Map<String, Object>> getRecentAudits() {
        return recentAudits;
    }

    public void setRecentAudits(List<Map<String, Object>> recentAudits) {
        this.recentAudits = recentAudits;
    }
}
