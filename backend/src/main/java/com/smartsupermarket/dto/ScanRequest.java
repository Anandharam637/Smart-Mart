package com.smartsupermarket.dto;

import jakarta.validation.constraints.NotBlank;

public class ScanRequest {

    @NotBlank(message = "Barcode or QR code is required")
    private String code;

    private String scanType = "BARCODE"; // BARCODE, QR, MANUAL

    public ScanRequest() {}

    public ScanRequest(String code, String scanType) {
        this.code = code;
        this.scanType = scanType != null ? scanType : "BARCODE";
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getScanType() {
        return scanType;
    }

    public void setScanType(String scanType) {
        this.scanType = scanType;
    }
}
