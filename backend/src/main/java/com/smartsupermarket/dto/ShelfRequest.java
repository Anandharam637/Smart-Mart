package com.smartsupermarket.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ShelfRequest {

    @NotBlank(message = "Shelf code is required (e.g. SH-A1)")
    private String shelfCode;

    @NotBlank(message = "Shelf name is required")
    private String shelfName;

    @NotBlank(message = "Aisle is required (e.g. Aisle A)")
    private String aisle;

    @NotBlank(message = "Section is required (e.g. Dairy)")
    private String section;

    @NotNull(message = "Number of rows is required")
    @Min(value = 1, message = "Shelf must have at least 1 row")
    private Integer numberOfRows = 3;

    @NotNull(message = "Number of columns is required")
    @Min(value = 1, message = "Shelf must have at least 1 column")
    private Integer numberOfColumns = 4;

    private Double width = 120.0;
    private Double height = 180.0;
    private Boolean active = true;

    public ShelfRequest() {}

    // Getters and Setters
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
}
