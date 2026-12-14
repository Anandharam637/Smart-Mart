package com.smartsupermarket.repository;

import com.smartsupermarket.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByCategoryName(String categoryName);
    Boolean existsByCategoryName(String categoryName);
    List<Category> findByActiveTrueOrderByPriorityDesc();
    List<Category> findAllByOrderByPriorityDesc();
}
