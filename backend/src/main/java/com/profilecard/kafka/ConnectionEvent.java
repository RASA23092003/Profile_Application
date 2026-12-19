package com.profilecard.kafka;

import java.time.Instant;

public record ConnectionEvent(String type, String connectionId, Long requesterId, Long recipientId, Instant occurredAt) {
    public static ConnectionEvent requested(String id, Long requester, Long recipient) {
        return new ConnectionEvent("REQUESTED", id, requester, recipient, Instant.now());
    }
    public static ConnectionEvent accepted(String id, Long requester, Long recipient) {
        return new ConnectionEvent("ACCEPTED", id, requester, recipient, Instant.now());
    }
}
