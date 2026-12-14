package com.smartsupermarket.dto;

import java.util.List;

public class ShelfResponse {
    private Long id;
    private String shelfCode;
    private String shelfName;
    private String aisle;
    private String section;
    private Integer numberOfRows;
    private Integer numberOfColumns;
    private Integer totalSlots;
    private Double width;
    private Double height;
    private Boolean active;
    private Long occupiedSlotsCount;
    private Double utilizationPercentage;
    private List<ShelfSlotDto> slots;

    public ShelfResponse() {}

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

    public Long getOccupiedSlotsCount() {
        return occupiedSlotsCount;
    }

    public void setOccupiedSlotsCount(Long occupiedSlotsCount) {
        this.occupiedSlotsCount = occupiedSlotsCount;
    }

    public Double getUtilizationPercentage() {
        return utilizationPercentage;
    }

    public void setUtilizationPercentage(Double utilizationPercentage) {
        this.utilizationPercentage = utilizationPercentage;
    }

    public List<ShelfSlotDto> getSlots() {
        return slots;
    }

    public void setSlots(List<ShelfSlotDto> slots) {
        this.slots = slots;
    }
}
