package com.lost.fts.messaging.application;

public record ClaimedOutboxEvent(
        Long id,
        String eventId,
        String destinationTopic,
        String payload,
        int attempts,
        String claimedBy
) {
}