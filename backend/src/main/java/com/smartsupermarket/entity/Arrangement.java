package com.smartsupermarket.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "arrangements")
public class Arrangement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "arrangement_name", nullable = false, length = 150)
    private String arrangementName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE"; // ACTIVE, DRAFT, ARCHIVED

    @Column(name = "algorithm_type", nullable = false, length = 50)
    private String algorithmType = "WEIGHTED_PRIORITY";

    @Column(name = "popularity_weight", nullable = false)
    private Double popularityWeight = 35.0;

    @Column(name = "profit_weight", nullable = false)
    private Double profitWeight = 25.0;

    @Column(name = "category_weight", nullable = false)
    private Double categoryWeight = 20.0;

    @Column(name = "demand_weight", nullable = false)
    private Double demandWeight = 10.0;

    @Column(name = "expiry_weight", nullable = false)
    private Double expiryWeight = 10.0;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "arrangement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<ArrangementItem> items = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Arrangement() {}

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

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

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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

    public List<ArrangementItem> getItems() {
        return items;
    }

    public void setItems(List<ArrangementItem> items) {
        this.items = items;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
