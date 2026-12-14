package com.smartsupermarket.dto;

public class ShelfSlotDto {
    private Long id;
    private Long shelfId;
    private String shelfCode;
    private String slotCode;
    private Integer rowNumber;
    private Integer columnNumber;
    private Double visibilityScore;
    private Integer capacity;
    private Long currentProductId;
    private String currentProductName;
    private String currentProductBarcode;
    private String currentProductCategory;
    private String currentProductImage;
    private Double currentProductPriority;
    private java.math.BigDecimal currentProductPrice;
    private Integer currentProductStock;
    private Boolean active;

    public ShelfSlotDto() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getShelfId() {
        return shelfId;
    }

    public void setShelfId(Long shelfId) {
        this.shelfId = shelfId;
    }

    public String getShelfCode() {
        return shelfCode;
    }

    public void setShelfCode(String shelfCode) {
        this.shelfCode = shelfCode;
    }

    public String getSlotCode() {
        return slotCode;
    }

    public void setSlotCode(String slotCode) {
        this.slotCode = slotCode;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNumber = rowNumber;
    }

    public Integer getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(Integer columnNumber) {
        this.columnNumber = columnNumber;
    }

    public Double getVisibilityScore() {
        return visibilityScore;
    }

    public void setVisibilityScore(Double visibilityScore) {
        this.visibilityScore = visibilityScore;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Long getCurrentProductId() {
        return currentProductId;
    }

    public void setCurrentProductId(Long currentProductId) {
        this.currentProductId = currentProductId;
    }

    public String getCurrentProductName() {
        return currentProductName;
    }

    public void setCurrentProductName(String currentProductName) {
        this.currentProductName = currentProductName;
    }

    public String getCurrentProductBarcode() {
        return currentProductBarcode;
    }

    public void setCurrentProductBarcode(String currentProductBarcode) {
        this.currentProductBarcode = currentProductBarcode;
    }

    public String getCurrentProductCategory() {
        return currentProductCategory;
    }

    public void setCurrentProductCategory(String currentProductCategory) {
        this.currentProductCategory = currentProductCategory;
    }

    public String getCurrentProductImage() {
        return currentProductImage;
    }

    public void setCurrentProductImage(String currentProductImage) {
        this.currentProductImage = currentProductImage;
    }

    public Double getCurrentProductPriority() {
        return currentProductPriority;
    }

    public void setCurrentProductPriority(Double currentProductPriority) {
        this.currentProductPriority = currentProductPriority;
    }

    public java.math.BigDecimal getCurrentProductPrice() {
        return currentProductPrice;
    }

    public void setCurrentProductPrice(java.math.BigDecimal currentProductPrice) {
        this.currentProductPrice = currentProductPrice;
    }

    public Integer getCurrentProductStock() {
        return currentProductStock;
    }

    public void setCurrentProductStock(Integer currentProductStock) {
        this.currentProductStock = currentProductStock;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
