package com.servicenest.repository;

import com.servicenest.model.Notification;
import com.servicenest.model.enums.NotificationStatus;
import com.servicenest.model.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    Page<Notification> findByUserId(Long userId, Pageable pageable);
    
    Page<Notification> findByUserIdAndNotificationStatus(Long userId, NotificationStatus status, Pageable pageable);
    
    Page<Notification> findByNotificationStatus(NotificationStatus status, Pageable pageable);
    
    Page<Notification> findByNotificationType(NotificationType type, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE n.referenceId = :referenceId AND n.referenceType = :referenceType")
    List<Notification> findByReferenceIdAndReferenceType(
        @Param("referenceId") String referenceId, 
        @Param("referenceType") String referenceType
    );
    
    @Query("SELECT n FROM Notification n WHERE n.scheduledAt <= :currentTime AND n.notificationStatus = 'PENDING'")
    List<Notification> findScheduledNotifications(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT n FROM Notification n WHERE n.notificationStatus = 'FAILED' AND n.retryCount < :maxRetries")
    List<Notification> findFailedNotificationsForRetry(@Param("maxRetries") Integer maxRetries);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.notificationStatus = 'SENT' AND n.readAt IS NULL")
    long countUnreadNotifications(@Param("userId") Long userId);
    
    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.readAt IS NULL ORDER BY n.createdAt DESC")
    List<Notification> findUnreadNotificationsByUser(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate")
    Page<Notification> findByCreatedAtBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable
    );
}