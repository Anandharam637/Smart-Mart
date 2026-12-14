package com.smartsupermarket.algorithm;

import com.smartsupermarket.entity.Product;

public class ProductScoringFactors {
    private Product product;
    private double popularityScore;
    private double normalizedProfitScore;
    private double categoryPriorityScore;
    private double stockDemandScore;
    private double expiryUrgencyScore;
    private double calculatedPriorityScore;

    public ProductScoringFactors() {}

    public ProductScoringFactors(Product product, double popularityScore, double normalizedProfitScore, double categoryPriorityScore, double stockDemandScore, double expiryUrgencyScore, double calculatedPriorityScore) {
        this.product = product;
        this.popularityScore = popularityScore;
        this.normalizedProfitScore = normalizedProfitScore;
        this.categoryPriorityScore = categoryPriorityScore;
        this.stockDemandScore = stockDemandScore;
        this.expiryUrgencyScore = expiryUrgencyScore;
        this.calculatedPriorityScore = calculatedPriorityScore;
    }

    // Getters and Setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public double getPopularityScore() {
        return popularityScore;
    }

    public void setPopularityScore(double popularityScore) {
        this.popularityScore = popularityScore;
    }

    public double getNormalizedProfitScore() {
        return normalizedProfitScore;
    }

    public void setNormalizedProfitScore(double normalizedProfitScore) {
        this.normalizedProfitScore = normalizedProfitScore;
    }

    public double getCategoryPriorityScore() {
        return categoryPriorityScore;
    }

    public void setCategoryPriorityScore(double categoryPriorityScore) {
        this.categoryPriorityScore = categoryPriorityScore;
    }

    public double getStockDemandScore() {
        return stockDemandScore;
    }

    public void setStockDemandScore(double stockDemandScore) {
        this.stockDemandScore = stockDemandScore;
    }

    public double getExpiryUrgencyScore() {
        return expiryUrgencyScore;
    }

    public void setExpiryUrgencyScore(double expiryUrgencyScore) {
        this.expiryUrgencyScore = expiryUrgencyScore;
    }

    public double getCalculatedPriorityScore() {
        return calculatedPriorityScore;
    }

    public void setCalculatedPriorityScore(double calculatedPriorityScore) {
        this.calculatedPriorityScore = calculatedPriorityScore;
    }
}
