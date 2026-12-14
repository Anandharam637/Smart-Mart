package com.smartsupermarket.repository;

import com.smartsupermarket.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByBarcode(String barcode);

    Optional<Product> findByQrCode(String qrCode);

    Boolean existsByBarcode(String barcode);

    List<Product> findByActiveTrue();

    List<Product> findByCategoryIdAndActiveTrue(Long categoryId);

    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(:keyword = '' OR LOWER(p.productName) LIKE CONCAT('%', :keyword, '%') OR " +
           "LOWER(p.barcode) LIKE CONCAT('%', :keyword, '%') OR " +
           "LOWER(p.brand) LIKE CONCAT('%', :keyword, '%')) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:lowStock IS NULL OR (:lowStock = true AND p.stockQuantity <= :stockThreshold)) AND " +
           "(:expiringSoon IS NULL OR (:expiringSoon = true AND p.expiryDate <= :expiryThresholdDate))")
    Page<Product> findWithFilters(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("lowStock") Boolean lowStock,
            @Param("stockThreshold") Integer stockThreshold,
            @Param("expiringSoon") Boolean expiringSoon,
            @Param("expiryThresholdDate") LocalDate expiryThresholdDate,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stockQuantity <= :threshold ORDER BY p.stockQuantity ASC")
    List<Product> findLowStockProducts(@Param("threshold") Integer threshold);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.expiryDate IS NOT NULL AND p.expiryDate <= :thresholdDate ORDER BY p.expiryDate ASC")
    List<Product> findExpiringSoonProducts(@Param("thresholdDate") LocalDate thresholdDate);

    @Query("SELECT p FROM Product p WHERE p.active = true ORDER BY p.popularityScore DESC")
    List<Product> findTopPopularProducts(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.active = true ORDER BY p.profit DESC")
    List<Product> findTopProfitableProducts(Pageable pageable);

    @Query("SELECT p.category.categoryName, COUNT(p) FROM Product p WHERE p.active = true GROUP BY p.category.categoryName")
    List<Object[]> countProductsByCategory();

    @Query("SELECT MAX(p.profit) FROM Product p WHERE p.active = true")
    Double findMaxProfit();
}
