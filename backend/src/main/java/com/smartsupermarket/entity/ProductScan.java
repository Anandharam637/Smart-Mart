package com.smartsupermarket.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_scans")
public class ProductScan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, length = 100)
    private String barcode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "scanned_by")
    private User scannedBy;

    @Column(name = "scan_type", nullable = false, length = 30)
    private String scanType = "BARCODE"; // BARCODE, QR, MANUAL

    @Column(name = "scanned_at", updatable = false)
    private LocalDateTime scannedAt = LocalDateTime.now();

    public ProductScan() {}

    public ProductScan(Product product, String barcode, User scannedBy, String scanType) {
        this.product = product;
        this.barcode = barcode;
        this.scannedBy = scannedBy;
        this.scanType = scanType != null ? scanType : "BARCODE";
        this.scannedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public User getScannedBy() {
        return scannedBy;
    }

    public void setScannedBy(User scannedBy) {
        this.scannedBy = scannedBy;
    }

    public String getScanType() {
        return scanType;
    }

    public void setScanType(String scanType) {
        this.scanType = scanType;
    }

    public LocalDateTime getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(LocalDateTime scannedAt) {
        this.scannedAt = scannedAt;
    }
}
