package com.smartsupermarket.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ArrangementItemDto {
    private Long id;
    private Long arrangementId;
    private Long productId;
    private String productName;
    private String productBarcode;
    private String categoryName;
    private String categoryColor;
    private BigDecimal productPrice;
    private BigDecimal productProfit;
    private Integer productStock;
    private Double productPopularity;
    private Integer productCategoryPriority;
    private LocalDate productExpiryDate;
    private String productImageUrl;
    private Long shelfId;
    private String shelfCode;
    private String shelfName;
    private String shelfAisle;
    private Long slotId;
    private String slotCode;
    private Integer rowNumber;
    private Integer columnNumber;
    private Double priorityScore;
    private Double slotVisibilityScore;
    private Double assignmentScore;
    private Integer positionIndex;
    private String placementReason;

    public ArrangementItemDto() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getArrangementId() {
        return arrangementId;
    }

    public void setArrangementId(Long arrangementId) {
        this.arrangementId = arrangementId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductBarcode() {
        return productBarcode;
    }

    public void setProductBarcode(String productBarcode) {
        this.productBarcode = productBarcode;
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

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public BigDecimal getProductProfit() {
        return productProfit;
    }

    public void setProductProfit(BigDecimal productProfit) {
        this.productProfit = productProfit;
    }

    public Integer getProductStock() {
        return productStock;
    }

    public void setProductStock(Integer productStock) {
        this.productStock = productStock;
    }

    public Double getProductPopularity() {
        return productPopularity;
    }

    public void setProductPopularity(Double productPopularity) {
        this.productPopularity = productPopularity;
    }

    public Integer getProductCategoryPriority() {
        return productCategoryPriority;
    }

    public void setProductCategoryPriority(Integer productCategoryPriority) {
        this.productCategoryPriority = productCategoryPriority;
    }

    public LocalDate getProductExpiryDate() {
        return productExpiryDate;
    }

    public void setProductExpiryDate(LocalDate productExpiryDate) {
        this.productExpiryDate = productExpiryDate;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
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

    public String getShelfName() {
        return shelfName;
    }

    public void setShelfName(String shelfName) {
        this.shelfName = shelfName;
    }

    public String getShelfAisle() {
        return shelfAisle;
    }

    public void setShelfAisle(String shelfAisle) {
        this.shelfAisle = shelfAisle;
    }

    public Long getSlotId() {
        return slotId;
    }

    public void setSlotId(Long slotId) {
        this.slotId = slotId;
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
}
