package com.lost.fts.messaging.infrastructure.publisher;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.lost.fts.messaging.application.ClaimedOutboxEvent;
import com.lost.fts.messaging.application.OutboxClaimService;
import com.lost.fts.messaging.application.OutboxResultService;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventEntity;
import com.lost.fts.messaging.infrastructure.persistence.OutboxEventRepository;
import com.lost.fts.messaging.infrastructure.persistence.OutboxStatus;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository repository;
    private final OutboxClaimService claimService;
    private final OutboxResultService resultService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private final String workerId;
    private final int maxAttempts;
    private final long leaseSeconds;
    private final long sendTimeoutSeconds;

    public OutboxPublisher(
            OutboxEventRepository repository,
            OutboxClaimService claimService,
            OutboxResultService resultService,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.messaging.outbox.worker-id:${HOSTNAME:local}}")
            String workerId,
            @Value("${app.messaging.outbox.max-attempts:10}")
            int maxAttempts,
            @Value("${app.messaging.outbox.lease-seconds:60}")
            long leaseSeconds,
            @Value("${app.messaging.outbox.send-timeout-seconds:10}")
            long sendTimeoutSeconds) {

        this.repository = repository;
        this.claimService = claimService;
        this.resultService = resultService;
        this.kafkaTemplate = kafkaTemplate;
        this.workerId = workerId;
        this.maxAttempts = maxAttempts;
        this.leaseSeconds = leaseSeconds;
        this.sendTimeoutSeconds = sendTimeoutSeconds;
    }

    @Scheduled(
        fixedDelayString = "${app.messaging.outbox.poll-interval-ms:1000}"
    )
    public void publishPendingEvents() {

        Instant now = Instant.now();

        List<OutboxEventEntity> pending =
                repository
                    .findTop100ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
                            OutboxStatus.PENDING,
                            now
                    );

        List<OutboxEventEntity> expired =
                repository
                    .findTop100ByStatusAndLeaseUntilLessThanEqualOrderByCreatedAtAsc(
                            OutboxStatus.INPROGRESS,
                            now
                    );

        Set<Long> eventIds = new LinkedHashSet<>();

        pending.forEach(event -> eventIds.add(event.getId()));
        expired.forEach(event -> eventIds.add(event.getId()));

        for (Long eventId : eventIds) {
            claimService.claim(
                    eventId,
                    workerId,
                    Instant.now(),
                    Instant.now().plusSeconds(leaseSeconds)
            ).ifPresent(this::publish);
        }
    }

    private void publish(ClaimedOutboxEvent event) {

        try {
            kafkaTemplate.send(
                    event.destinationTopic(),
                    event.eventId(),
                    event.payload()
            ).get(sendTimeoutSeconds, TimeUnit.SECONDS);

            resultService.markPublished(event.id(), workerId);

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            recordFailure(event, "KAFKA_PUBLISH_INTERRUPTED");

        } catch (Exception ex) {

            recordFailure(event, "KAFKA_PUBLISH_FAILED");
        }
    }

    private void recordFailure(
            ClaimedOutboxEvent event,
            String errorCode) {

        long backoffSeconds = Math.min(
                3600L,
                30L * (1L << Math.min(event.attempts(), 7))
        );

        resultService.markFailed(
                event.id(),
                workerId,
                errorCode,
                Instant.now().plusSeconds(backoffSeconds),
                maxAttempts
        );
    }
}