package com.profilecard.repository;

import com.profilecard.model.Connection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {
    List<Connection> findByRequesterIdOrRecipientId(Long requesterId, Long recipientId);
    Optional<Connection> findByEventId(String eventId);
    boolean existsByEventId(String eventId);
    boolean existsByRequesterIdAndRecipientId(Long requesterId, Long recipientId);
    void deleteByRequesterIdOrRecipientId(Long requesterId, Long recipientId);
}
