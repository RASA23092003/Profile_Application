package com.profilecard.kafka;

import com.profilecard.model.Connection;
import com.profilecard.repository.ConnectionRepository;
import com.profilecard.repository.ProfileRepository;
import com.profilecard.repository.UserRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ConnectionEventConsumer {
    private final ConnectionRepository connections;
    private final ProfileRepository profiles;
    private final UserRepository users;
    public ConnectionEventConsumer(ConnectionRepository connections, ProfileRepository profiles, UserRepository users) {
        this.connections = connections; this.profiles = profiles; this.users = users;
    }
    @KafkaListener(topics = "${app.kafka.connection-topic}")
    @Transactional
    public void consume(ConnectionEvent event) {
        switch (event.type()) {
            case "REQUESTED" -> createRequest(event);
            case "ACCEPTED" -> acceptRequest(event);
            default -> throw new IllegalArgumentException("Unsupported connection event type: " + event.type());
        }
    }
    private void createRequest(ConnectionEvent event) {
        if (connections.existsByEventId(event.connectionId())) return;
        if (connections.existsByRequesterIdAndRecipientId(event.requesterId(), event.recipientId())
                || connections.existsByRequesterIdAndRecipientId(event.recipientId(), event.requesterId())) return;
        var requester = users.findById(event.requesterId()).orElseThrow();
        var recipient = users.findById(event.recipientId()).orElseThrow();
        if (!profiles.existsByUserId(event.requesterId()) || !profiles.existsByUserId(event.recipientId())) return;
        connections.save(new Connection(event.connectionId(), requester, recipient));
    }
    private void acceptRequest(ConnectionEvent event) {
        var connection = connections.findByEventId(event.connectionId()).orElse(null);
        if (connection == null) return;
        if (!connection.getRequester().getId().equals(event.requesterId())
                || !connection.getRecipient().getId().equals(event.recipientId())) return;
        connection.setStatus(Connection.Status.CONNECTED);
    }
}
