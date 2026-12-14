package com.smartsupermarket.service;

import com.smartsupermarket.entity.AuditLog;
import com.smartsupermarket.entity.User;
import com.smartsupermarket.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void logAction(User user, String username, String action, String entityType, String entityId, String description, String ipAddress) {
        try {
            AuditLog log = new AuditLog(user, username, action, entityType, entityId, description, ipAddress != null ? ipAddress : "127.0.0.1");
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Fail safe - do not break transaction if logging fails
        }
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getLogs(String action, String entityType, String username, Pageable pageable) {
        return auditLogRepository.findWithFilters(
                action != null && !action.isBlank() ? action.trim() : "",
                entityType != null && !entityType.isBlank() ? entityType.trim() : "",
                username != null && !username.isBlank() ? username.trim().toLowerCase() : "",
                pageable
        );
    }
}
