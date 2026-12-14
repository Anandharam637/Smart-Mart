package com.smartsupermarket.dto;

import java.time.LocalDate;

public class ReportFilterRequest {
    private String reportType; // INVENTORY, SHELF_UTILIZATION, ARRANGEMENT, SALES, EXPIRY, AUDIT
    private Long categoryId;
    private Long shelfId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String stockStatus; // ALL, LOW_STOCK, IN_STOCK, OUT_OF_STOCK
    private String format = "json"; // json, csv, excel, pdf

    public ReportFilterRequest() {}

    // Getters and Setters
    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getShelfId() {
        return shelfId;
    }

    public void setShelfId(Long shelfId) {
        this.shelfId = shelfId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}
