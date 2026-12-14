package com.smartsupermarket.repository;

import com.smartsupermarket.entity.Arrangement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArrangementRepository extends JpaRepository<Arrangement, Long> {
    Optional<Arrangement> findFirstByStatusOrderByCreatedAtDesc(String status);
    List<Arrangement> findAllByOrderByCreatedAtDesc();
}
