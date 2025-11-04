package com.servicenest.dto.audit;

import java.time.LocalDateTime;

public class AuditLogResponse {
    
    private Long id;
    private String action;
    private Long userId;
    private String userName;
    private String targetId;
    private String details;
    private String ipAddress;
    private LocalDateTime createdAt;

    // Constructors
    public AuditLogResponse() {}

    public AuditLogResponse(Long id, String action, Long userId, String userName, 
                           String targetId, String details, String ipAddress, LocalDateTime createdAt) {
        this.id = id;
        this.action = action;
        this.userId = userId;
        this.userName = userName;
        this.targetId = targetId;
        this.details = details;
        this.ipAddress = ipAddress;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}