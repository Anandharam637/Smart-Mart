package com.smartsupermarket.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "arrangement_items")
public class ArrangementItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrangement_id", nullable = false)
    @JsonBackReference
    private Arrangement arrangement;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "shelf_id", nullable = false)
    private Shelf shelf;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "slot_id", nullable = false)
    private ShelfSlot slot;

    @Column(name = "priority_score", nullable = false)
    private Double priorityScore = 0.0;

    @Column(name = "slot_visibility_score", nullable = false)
    private Double slotVisibilityScore = 0.0;

    @Column(name = "assignment_score", nullable = false)
    private Double assignmentScore = 0.0;

    @Column(name = "position_index", nullable = false)
    private Integer positionIndex = 0;

    @Column(name = "placement_reason", columnDefinition = "TEXT")
    private String placementReason;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ArrangementItem() {}

    public ArrangementItem(Arrangement arrangement, Product product, Shelf shelf, ShelfSlot slot, Double priorityScore, Double slotVisibilityScore, Double assignmentScore, Integer positionIndex, String placementReason) {
        this.arrangement = arrangement;
        this.product = product;
        this.shelf = shelf;
        this.slot = slot;
        this.priorityScore = priorityScore;
        this.slotVisibilityScore = slotVisibilityScore;
        this.assignmentScore = assignmentScore;
        this.positionIndex = positionIndex;
        this.placementReason = placementReason;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Arrangement getArrangement() {
        return arrangement;
    }

    public void setArrangement(Arrangement arrangement) {
        this.arrangement = arrangement;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Shelf getShelf() {
        return shelf;
    }

    public void setShelf(Shelf shelf) {
        this.shelf = shelf;
    }

    public ShelfSlot getSlot() {
        return slot;
    }

    public void setSlot(ShelfSlot slot) {
        this.slot = slot;
    }

    public Double getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Double priorityScore) {
        this.priorityScore = priorityScore;
    }

    public Double getSlotVisibilityScore() {
        return slotVisibilityScore;
    }

    public void setSlotVisibilityScore(Double slotVisibilityScore) {
        this.slotVisibilityScore = slotVisibilityScore;
    }

    public Double getAssignmentScore() {
        return assignmentScore;
    }

    public void setAssignmentScore(Double assignmentScore) {
        this.assignmentScore = assignmentScore;
    }

    public Integer getPositionIndex() {
        return positionIndex;
    }

    public void setPositionIndex(Integer positionIndex) {
        this.positionIndex = positionIndex;
    }

    public String getPlacementReason() {
        return placementReason;
    }

    public void setPlacementReason(String placementReason) {
        this.placementReason = placementReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
