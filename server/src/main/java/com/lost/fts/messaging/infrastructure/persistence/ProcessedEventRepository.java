package com.lost.fts.messaging.infrastructure.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEventEntity, Long> {

    boolean existsByConsumerNameAndEventId(String consumerName, String eventId);

    Optional<ProcessedEventEntity> findByConsumerNameAndEventId(
            String consumerName,
            String eventId
    );
}
