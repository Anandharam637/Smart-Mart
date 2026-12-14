package com.smartsupermarket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ArrangementGenerateRequest {

    @NotBlank(message = "Arrangement name is required")
    private String arrangementName = "Smart Automated Arrangement";

    private String algorithmType = "WEIGHTED_PRIORITY"; // WEIGHTED_PRIORITY, PROFIT_BASED, POPULARITY_BASED, CATEGORY_PRIORITY, EXPIRY_URGENCY

    @NotNull(message = "Popularity weight is required")
    @Min(value = 0, message = "Weight cannot be negative")
    @Max(value = 100, message = "Weight cannot exceed 100")
    private Double popularityWeight = 35.0;

    @NotNull(message = "Profit weight is required")
    @Min(value = 0, message = "Weight cannot be negative")
    @Max(value = 100, message = "Weight cannot exceed 100")
    private Double profitWeight = 25.0;

    @NotNull(message = "Category weight is required")
    @Min(value = 0, message = "Weight cannot be negative")
    @Max(value = 100, message = "Weight cannot exceed 100")
    private Double categoryWeight = 20.0;

    @NotNull(message = "Demand weight is required")
    @Min(value = 0, message = "Weight cannot be negative")
    @Max(value = 100, message = "Weight cannot exceed 100")
    private Double demandWeight = 10.0;

    @NotNull(message = "Expiry weight is required")
    @Min(value = 0, message = "Weight cannot be negative")
    @Max(value = 100, message = "Weight cannot exceed 100")
    private Double expiryWeight = 10.0;

    private String notes;

    public ArrangementGenerateRequest() {}

    public boolean isWeightsTotal100() {
        if ("WEIGHTED_PRIORITY".equalsIgnoreCase(algorithmType)) {
            double sum = popularityWeight + profitWeight + categoryWeight + demandWeight + expiryWeight;
            return Math.abs(sum - 100.0) < 0.01;
        }
        return true;
    }

    // Getters and Setters
    public String getArrangementName() {
        return arrangementName;
    }

    public void setArrangementName(String arrangementName) {
        this.arrangementName = arrangementName;
    }

    public String getAlgorithmType() {
        return algorithmType;
    }

    public void setAlgorithmType(String algorithmType) {
        this.algorithmType = algorithmType;
    }

    public Double getPopularityWeight() {
        return popularityWeight;
    }

    public void setPopularityWeight(Double popularityWeight) {
        this.popularityWeight = popularityWeight;
    }

    public Double getProfitWeight() {
        return profitWeight;
    }

    public void setProfitWeight(Double profitWeight) {
        this.profitWeight = profitWeight;
    }

    public Double getCategoryWeight() {
        return categoryWeight;
    }

    public void setCategoryWeight(Double categoryWeight) {
        this.categoryWeight = categoryWeight;
    }

    public Double getDemandWeight() {
        return demandWeight;
    }

    public void setDemandWeight(Double demandWeight) {
        this.demandWeight = demandWeight;
    }

    public Double getExpiryWeight() {
        return expiryWeight;
    }

    public void setExpiryWeight(Double expiryWeight) {
        this.expiryWeight = expiryWeight;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
