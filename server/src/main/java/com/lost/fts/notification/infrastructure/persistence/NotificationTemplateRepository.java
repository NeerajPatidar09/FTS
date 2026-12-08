package com.lost.fts.notification.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTemplateRepository
        extends JpaRepository<NotificationTemplateEntity, Long> {

    Optional<NotificationTemplateEntity> findByTemplateCodeAndChannel(
        String templateCode,
        NotificationChannel channel
    );

    boolean existsByTemplateCodeAndChannel(
        String templateCode,
        NotificationChannel channel
    );

    List<NotificationTemplateEntity> findByStatusOrderByCreatedAtDesc(
        NotificationTemplateStatus status
    );

    List<NotificationTemplateEntity> findByEventTypeAndStatus(
        String eventType,
        NotificationTemplateStatus status
    );

    Optional<NotificationTemplateEntity>
        findByTemplateCodeAndChannelAndStatus(
            String templateCode,
            NotificationChannel channel,
            NotificationTemplateStatus status
        );

    List<NotificationTemplateEntity>
        findByEventTypeAndChannelAndStatus(
            String eventType,
            NotificationChannel channel,
            NotificationTemplateStatus status
        );
}