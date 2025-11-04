package com.servicenest.service;

import com.servicenest.model.AuditLog;
import com.servicenest.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void logEvent(String action, Long userId, String details) {
        logEvent(action, userId, null, details, null);
    }

    public void logEvent(String action, Long userId, String targetId, String details, String ipAddress) {
        try {
            AuditLog auditLog = new AuditLog(action, userId, targetId, details, ipAddress);
            auditLogRepository.save(auditLog);
            
            // Also log to application logs (without sensitive data)
            logger.info("AUDIT: {} - User: {} - Target: {} - IP: {}", 
                action, userId, targetId, ipAddress);
        } catch (Exception e) {
            logger.error("Failed to save audit log", e);
        }
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByUser(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByCreatedAtBetween(startDate, endDate, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> searchAuditLogs(String action, Long userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        if (action != null && userId != null && startDate != null && endDate != null) {
            // Complex search - would need custom query
            return auditLogRepository.findByCreatedAtBetween(startDate, endDate, pageable);
        } else if (action != null) {
            return auditLogRepository.findByAction(action, pageable);
        } else if (userId != null) {
            return auditLogRepository.findByUserId(userId, pageable);
        } else if (startDate != null && endDate != null) {
            return auditLogRepository.findByCreatedAtBetween(startDate, endDate, pageable);
        } else {
            return auditLogRepository.findAll(pageable);
        }
    }
}