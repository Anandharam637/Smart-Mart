package com.smartsupermarket.repository;

import com.smartsupermarket.entity.ProductScan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductScanRepository extends JpaRepository<ProductScan, Long> {
    List<ProductScan> findAllByOrderByScannedAtDesc(Pageable pageable);
    List<ProductScan> findByBarcodeOrderByScannedAtDesc(String barcode);
    List<ProductScan> findByProductIdOrderByScannedAtDesc(Long productId);
}
