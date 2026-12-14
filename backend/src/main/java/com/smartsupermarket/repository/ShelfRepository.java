package com.smartsupermarket.repository;

import com.smartsupermarket.entity.Shelf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShelfRepository extends JpaRepository<Shelf, Long> {
    Optional<Shelf> findByShelfCode(String shelfCode);
    Boolean existsByShelfCode(String shelfCode);
    List<Shelf> findByActiveTrue();
    List<Shelf> findByAisleAndActiveTrue(String aisle);
}
