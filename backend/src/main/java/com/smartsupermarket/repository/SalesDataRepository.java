package com.smartsupermarket.repository;

import com.smartsupermarket.entity.SalesData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesDataRepository extends JpaRepository<SalesData, Long> {

    List<SalesData> findByProductIdOrderBySalesDateDesc(Long productId);

    @Query("SELECT sd FROM SalesData sd WHERE sd.salesDate BETWEEN :startDate AND :endDate ORDER BY sd.salesDate DESC")
    List<SalesData> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(sd.quantitySold) FROM SalesData sd WHERE sd.product.id = :productId AND sd.salesDate >= :sinceDate")
    Integer getRecentSalesVolume(@Param("productId") Long productId, @Param("sinceDate") LocalDate sinceDate);

    @Query("SELECT SUM(sd.revenue), SUM(sd.profitGenerated), SUM(sd.quantitySold) FROM SalesData sd")
    List<Object[]> getSalesTotals();
}
