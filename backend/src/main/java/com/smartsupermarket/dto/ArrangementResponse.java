package com.smartsupermarket.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ArrangementResponse {
    private Long id;
    private String arrangementName;
    private String createdByName;
    private String status;
    private String algorithmType;
    private Double popularityWeight;
    private Double profitWeight;
    private Double categoryWeight;
    private Double demandWeight;
    private Double expiryWeight;
    private String notes;
    private Integer totalProductsArranged;
    private Integer totalSlotsUsed;
    private Double averagePriorityScore;
    private Integer highPriorityCount;
    private LocalDateTime createdAt;
    private List<ArrangementItemDto> items;

    public ArrangementResponse() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getArrangementName() {
        return arrangementName;
    }

    public void setArrangementName(String arrangementName) {
        this.arrangementName = arrangementName;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Integer getTotalProductsArranged() {
        return totalProductsArranged;
    }

    public void setTotalProductsArranged(Integer totalProductsArranged) {
        this.totalProductsArranged = totalProductsArranged;
    }

    public Integer getTotalSlotsUsed() {
        return totalSlotsUsed;
    }

    public void setTotalSlotsUsed(Integer totalSlotsUsed) {
        this.totalSlotsUsed = totalSlotsUsed;
    }

    public Double getAveragePriorityScore() {
        return averagePriorityScore;
    }

    public void setAveragePriorityScore(Double averagePriorityScore) {
        this.averagePriorityScore = averagePriorityScore;
    }

    public Integer getHighPriorityCount() {
        return highPriorityCount;
    }

    public void setHighPriorityCount(Integer highPriorityCount) {
        this.highPriorityCount = highPriorityCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<ArrangementItemDto> getItems() {
        return items;
    }

    public void setItems(List<ArrangementItemDto> items) {
        this.items = items;
    }
}
