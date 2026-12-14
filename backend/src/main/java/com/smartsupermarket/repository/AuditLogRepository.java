package com.smartsupermarket.repository;

import com.smartsupermarket.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:action = '' OR a.action = :action) AND " +
           "(:entityType = '' OR a.entityType = :entityType) AND " +
           "(:username = '' OR LOWER(a.username) LIKE CONCAT('%', :username, '%')) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findWithFilters(
            @Param("action") String action,
            @Param("entityType") String entityType,
            @Param("username") String username,
            Pageable pageable
    );

    List<AuditLog> findTop10ByOrderByTimestampDesc();
}
