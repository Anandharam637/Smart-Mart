package com.smartsupermarket.repository;

import com.smartsupermarket.entity.ShelfSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShelfSlotRepository extends JpaRepository<ShelfSlot, Long> {

    Optional<ShelfSlot> findBySlotCode(String slotCode);

    Boolean existsBySlotCode(String slotCode);

    List<ShelfSlot> findByShelfIdAndActiveTrueOrderByRowNumberAscColumnNumberAsc(Long shelfId);

    List<ShelfSlot> findByActiveTrueOrderByVisibilityScoreDesc();

    List<ShelfSlot> findByCurrentProductId(Long productId);

    @Query("SELECT COUNT(s) FROM ShelfSlot s WHERE s.active = true")
    Long countTotalActiveSlots();

    @Query("SELECT COUNT(s) FROM ShelfSlot s WHERE s.active = true AND s.currentProduct IS NOT NULL")
    Long countOccupiedSlots();

    @Query("SELECT s.shelf.shelfName, COUNT(s), SUM(CASE WHEN s.currentProduct IS NOT NULL THEN 1 ELSE 0 END) " +
           "FROM ShelfSlot s WHERE s.active = true GROUP BY s.shelf.id, s.shelf.shelfName")
    List<Object[]> getShelfUtilizationStats();

    @Query("SELECT s FROM ShelfSlot s WHERE s.currentProduct.id = :productId AND s.active = true")
    Optional<ShelfSlot> findByProductId(@Param("productId") Long productId);
}
