package com.profilecard.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@EnableKafka
public class KafkaConfiguration {
    @Bean NewTopic connectionEventsTopic(@Value("${app.kafka.connection-topic}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }
}
