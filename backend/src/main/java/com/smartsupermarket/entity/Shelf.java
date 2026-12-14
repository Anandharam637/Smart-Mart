package com.smartsupermarket.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shelves")
public class Shelf {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shelf_code", nullable = false, unique = true, length = 50)
    private String shelfCode;

    @Column(name = "shelf_name", nullable = false, length = 100)
    private String shelfName;

    @Column(nullable = false, length = 50)
    private String aisle;

    @Column(nullable = false, length = 100)
    private String section;

    @Column(name = "number_of_rows", nullable = false)
    private Integer numberOfRows = 3;

    @Column(name = "number_of_columns", nullable = false)
    private Integer numberOfColumns = 4;

    @Column(name = "total_slots", nullable = false)
    private Integer totalSlots = 12;

    private Double width = 120.0;
    private Double height = 180.0;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "shelf", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<ShelfSlot> slots = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Shelf() {}

    public Shelf(String shelfCode, String shelfName, String aisle, String section, Integer numberOfRows, Integer numberOfColumns) {
        this.shelfCode = shelfCode;
        this.shelfName = shelfName;
        this.aisle = aisle;
        this.section = section;
        this.numberOfRows = numberOfRows;
        this.numberOfColumns = numberOfColumns;
        this.totalSlots = (numberOfRows != null && numberOfColumns != null) ? numberOfRows * numberOfColumns : 0;
        this.active = true;
    }

    @PrePersist
    @PreUpdate
    public void calculateTotalSlots() {
        if (this.numberOfRows != null && this.numberOfColumns != null) {
            this.totalSlots = this.numberOfRows * this.numberOfColumns;
        }
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShelfCode() {
        return shelfCode;
    }

    public void setShelfCode(String shelfCode) {
        this.shelfCode = shelfCode;
    }

    public String getShelfName() {
        return shelfName;
    }

    public void setShelfName(String shelfName) {
        this.shelfName = shelfName;
    }

    public String getAisle() {
        return aisle;
    }

    public void setAisle(String aisle) {
        this.aisle = aisle;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public Integer getNumberOfRows() {
        return numberOfRows;
    }

    public void setNumberOfRows(Integer numberOfRows) {
        this.numberOfRows = numberOfRows;
    }

    public Integer getNumberOfColumns() {
        return numberOfColumns;
    }

    public void setNumberOfColumns(Integer numberOfColumns) {
        this.numberOfColumns = numberOfColumns;
    }

    public Integer getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(Integer totalSlots) {
        this.totalSlots = totalSlots;
    }

    public Double getWidth() {
        return width;
    }

    public void setWidth(Double width) {
        this.width = width;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<ShelfSlot> getSlots() {
        return slots;
    }

    public void setSlots(List<ShelfSlot> slots) {
        this.slots = slots;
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
