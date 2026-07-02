package com.hospital.notificationservice.repository;

import com.hospital.notificationservice.domain.Notification;
import com.hospital.notificationservice.domain.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByNotificationId(String notificationId);

    Page<Notification> findByRecipientIdAndRecipientTypeOrderByCreatedAtDesc(Long recipientId, String recipientType, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE " +
           "n.recipientId = :recipientId AND n.recipientType = :recipientType AND " +
           "(:status IS NULL OR n.status = :status) " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findByRecipientAndStatus(
            @Param("recipientId") Long recipientId,
            @Param("recipientType") String recipientType,
            @Param("status") NotificationStatus status,
            Pageable pageable
    );

    @Query("SELECT COUNT(n) FROM Notification n WHERE " +
           "n.recipientId = :recipientId AND n.recipientType = :recipientType AND " +
           "n.status = 'SENT' AND n.channel = 'IN_APP' AND n.readAt IS NULL")
    long countUnreadInAppNotifications(@Param("recipientId") Long recipientId, @Param("recipientType") String recipientType);

    @Modifying
    @Query("UPDATE Notification n SET n.status = 'READ', n.readAt = :readTime " +
           "WHERE n.recipientId = :recipientId AND n.recipientType = :recipientType AND " +
           "n.channel = 'IN_APP' AND n.readAt IS NULL")
    int markAllAsRead(@Param("recipientId") Long recipientId, @Param("recipientType") String recipientType, @Param("readTime") LocalDateTime readTime);

    List<Notification> findByStatusAndRetryCountLessThan(NotificationStatus status, int maxRetries);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.createdAt < :cutoff")
    int deleteNotificationsOlderThan(@Param("cutoff") LocalDateTime cutoff);

    @Query("SELECT MAX(n.notificationId) FROM Notification n WHERE n.notificationId LIKE :prefix")
    String findMaxNotificationId(@Param("prefix") String prefix);
}
