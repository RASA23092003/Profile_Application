package com.profilecard.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "connections", uniqueConstraints = @UniqueConstraint(columnNames = { "requester_id", "recipient_id" }))
public class Connection {
    public enum Status { PENDING, CONNECTED, ACCEPTED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true, length = 36) private String eventId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "requester_id", nullable = false) private User requester;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "recipient_id", nullable = false) private User recipient;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private Status status = Status.PENDING;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected Connection() { }
    public Connection(String eventId, User requester, User recipient) { this.eventId = eventId; this.requester = requester; this.recipient = recipient; }
    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public User getRequester() { return requester; }
    public User getRecipient() { return recipient; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
