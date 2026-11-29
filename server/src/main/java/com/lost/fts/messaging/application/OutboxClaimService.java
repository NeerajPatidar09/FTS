package com.lost.fts.messaging.application;

import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventEntity;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventRepository;

@Service
public class OutboxClaimService {

    private final OutboxEventRepository repository;

    public OutboxClaimService(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Optional<ClaimedOutboxEvent> claim(
            Long eventId,
            String workerId,
            Instant now,
            Instant leaseUntil) {

        OutboxEventEntity event = repository.findByIdForUpdate(eventId)
                .orElse(null);

        if (event == null) {
            return Optional.empty();
        }

        try {
            event.claim(workerId, now, leaseUntil);
        } catch (IllegalStateException ex) {
            // Another worker claimed it, or it is not due yet.
            return Optional.empty();
        }

        repository.saveAndFlush(event);

        return Optional.of(new ClaimedOutboxEvent(
                event.getId(),
                event.getEventId(),
                event.getDestinationTopic(),
                event.getPayload().toString(),
                event.getAttempts(),
                event.getClaimedBy()
        ));
    }
}