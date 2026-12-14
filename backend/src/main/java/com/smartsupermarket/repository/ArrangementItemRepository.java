package com.smartsupermarket.repository;

import com.smartsupermarket.entity.ArrangementItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArrangementItemRepository extends JpaRepository<ArrangementItem, Long> {
    List<ArrangementItem> findByArrangementIdOrderByPositionIndexAsc(Long arrangementId);
    List<ArrangementItem> findByArrangementIdAndShelfIdOrderByPositionIndexAsc(Long arrangementId, Long shelfId);
    void deleteByArrangementId(Long arrangementId);
    
    @Query("SELECT ai FROM ArrangementItem ai WHERE ai.arrangement.id = :arrId AND ai.product.id = :productId")
    Optional<ArrangementItem> findByArrangementIdAndProductId(@Param("arrId") Long arrId, @Param("productId") Long productId);
}
