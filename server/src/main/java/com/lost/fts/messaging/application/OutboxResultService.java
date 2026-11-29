package com.lost.fts.messaging.application;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lost.fts.messaging.infrastructure.persistence.OutboxEventEntity;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventRepository;

@Service
public class OutboxResultService {

    private final OutboxEventRepository repository;

    public OutboxResultService(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void markPublished(Long id, String workerId) {

        OutboxEventEntity event = getClaimedEvent(id, workerId);

        event.markPublished(Instant.now());

        repository.save(event);
    }

    @Transactional
    public void markFailed(
            Long id,
            String workerId,
            String errorCode,
            Instant retryAt,
            int maxAttempts) {

        OutboxEventEntity event = getClaimedEvent(id, workerId);

        event.recordPublishFailure(
                errorCode,
                retryAt,
                maxAttempts
        );

        repository.save(event);
    }

    private OutboxEventEntity getClaimedEvent(
            Long id,
            String workerId) {

        OutboxEventEntity event = repository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new IllegalStateException("Outbox event not found"));

        if (!workerId.equals(event.getClaimedBy())) {
            throw new IllegalStateException(
                    "Outbox event is not owned by this worker"
            );
        }

        return event;
    }
}