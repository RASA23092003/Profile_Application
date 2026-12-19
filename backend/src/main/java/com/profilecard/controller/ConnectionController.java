package com.profilecard.controller;

import com.profilecard.dto.ConnectionDtos.Acknowledgement;
import com.profilecard.dto.ConnectionDtos.ConnectionResponse;
import com.profilecard.dto.ConnectionDtos.Request;
import com.profilecard.dto.ProfileResponse;
import com.profilecard.exception.ApiException;
import com.profilecard.kafka.ConnectionEvent;
import com.profilecard.kafka.ConnectionEventPublisher;
import com.profilecard.model.Connection;
import com.profilecard.repository.ConnectionRepository;
import com.profilecard.repository.ProfileRepository;
import com.profilecard.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/connections")
@Transactional
public class ConnectionController {
    private final ConnectionRepository connections;
    private final ProfileRepository profiles;
    private final UserRepository users;
    private final ConnectionEventPublisher publisher;
    public ConnectionController(ConnectionRepository connections, ProfileRepository profiles, UserRepository users,
            ConnectionEventPublisher publisher) {
        this.connections = connections; this.profiles = profiles; this.users = users; this.publisher = publisher;
    }
    @GetMapping
    public List<ConnectionResponse> list(Authentication auth) {
        Long currentId = userId(auth);
        return connections.findByRequesterIdOrRecipientId(currentId, currentId).stream()
                .map(connection -> response(connection, currentId)).toList();
    }
    @PostMapping
    public ResponseEntity<Acknowledgement> request(@Valid @RequestBody Request body, Authentication auth) {
        Long requesterId = userId(auth);
        if (!profiles.existsByUserId(requesterId)) throw new ApiException(HttpStatus.BAD_REQUEST, "Create your profile before sending a request.");
        var target = profiles.findById(body.profileId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not found."));
        Long recipientId = target.getUser().getId();
        if (requesterId.equals(recipientId)) throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot send a request to yourself.");
        if (existsEitherDirection(requesterId, recipientId)) throw new ApiException(HttpStatus.CONFLICT, "A request or connection already exists with this person.");
        String eventId = UUID.randomUUID().toString();
        publisher.publish(ConnectionEvent.requested(eventId, requesterId, recipientId));
        return ResponseEntity.accepted().body(new Acknowledgement(eventId, "QUEUED", "Connection request queued."));
    }
    @PostMapping("/{id}/accept")
    public ResponseEntity<Acknowledgement> accept(@PathVariable String id, Authentication auth) {
        Long recipientId = userId(auth);
        Long connectionId;
        try { connectionId = Long.valueOf(id); }
        catch (NumberFormatException e) { throw new ApiException(HttpStatus.NOT_FOUND, "Connection request not found."); }
        var connection = connections.findById(connectionId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Connection request not found."));
        if (!connection.getRecipient().getId().equals(recipientId)) throw new ApiException(HttpStatus.NOT_FOUND, "Connection request not found.");
        if (connection.getStatus() != Connection.Status.PENDING) throw new ApiException(HttpStatus.CONFLICT, "This request has already been accepted.");
        if (connection.getEventId() == null) { connection.setEventId(UUID.randomUUID().toString()); connections.save(connection); }
        publisher.publish(ConnectionEvent.accepted(connection.getEventId(), connection.getRequester().getId(), recipientId));
        return ResponseEntity.accepted().body(new Acknowledgement(id, "QUEUED", "Acceptance queued."));
    }
    private boolean existsEitherDirection(Long a, Long b) {
        return connections.existsByRequesterIdAndRecipientId(a, b) || connections.existsByRequesterIdAndRecipientId(b, a);
    }
    private ConnectionResponse response(Connection connection, Long currentId) {
        boolean outgoing = connection.getRequester().getId().equals(currentId);
        var other = outgoing ? connection.getRecipient() : connection.getRequester();
        var profile = profiles.findByUserId(other.getId()).orElseThrow();
        String status = connection.getStatus() == Connection.Status.PENDING ? "PENDING" : "CONNECTED";
        return new ConnectionResponse(connection.getId(), ProfileResponse.from(profile), status, outgoing ? "OUTGOING" : "INCOMING");
    }
    private Long userId(Authentication auth) { return users.findByEmailIgnoreCase(auth.getName()).orElseThrow().getId(); }
}
