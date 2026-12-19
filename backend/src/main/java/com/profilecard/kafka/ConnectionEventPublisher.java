package com.profilecard.kafka;

import com.profilecard.exception.ApiException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ConnectionEventPublisher {
    private final KafkaTemplate<String, ConnectionEvent> kafka;
    private final String topic;
    public ConnectionEventPublisher(KafkaTemplate<String, ConnectionEvent> kafka,
            @Value("${app.kafka.connection-topic}") String topic) { this.kafka = kafka; this.topic = topic; }
    public void publish(ConnectionEvent event) {
        String key = Math.min(event.requesterId(), event.recipientId()) + ":" + Math.max(event.requesterId(), event.recipientId());
        try { kafka.send(topic, key, event).get(5, TimeUnit.SECONDS); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw unavailable(); }
        catch (ExecutionException | TimeoutException e) { throw unavailable(); }
    }
    private ApiException unavailable() {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Connection messaging is unavailable. Please try again shortly.");
    }
}
