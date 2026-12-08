package com.lost.fts.notification.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository
        extends JpaRepository<NotificationEntity, Long> {

    Optional<NotificationEntity> findByNotificationRef(
        String notificationRef
    );

    boolean existsByNotificationRef(String notificationRef);

    // Recipient notification history
    List<NotificationEntity> findByRecipientUserIdOrderByCreatedAtDesc(
        Long recipientUserId
    );

    // In-app unread notifications
    List<NotificationEntity>
        findByRecipientUserIdAndChannelAndReadAtIsNullAndStatusOrderByCreatedAtDesc(
            Long recipientUserId,
            NotificationChannel channel,
            NotificationStatus status
        );

    // Count unread in-app notifications
    long countByRecipientUserIdAndChannelAndReadAtIsNullAndStatus(
        Long recipientUserId,
        NotificationChannel channel,
        NotificationStatus status
    );

    // Notifications waiting to be processed
    List<NotificationEntity> findTop100ByStatusOrderByCreatedAtAsc(
        NotificationStatus status
    );

    // Failed notifications whose retry time has arrived
    List<NotificationEntity>
        findTop100ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
            NotificationStatus status,
            Instant currentTime
        );

    // Notification history by channel and status
    List<NotificationEntity> findByChannelAndStatusOrderByCreatedAtDesc(
        NotificationChannel channel,
        NotificationStatus status
    );
}