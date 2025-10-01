package com.logistics.delivery.config;

import com.logistics.delivery.utils.Constants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.partitions:3}")
    private int partitions;

    @Value("${app.kafka.replication-factor:1}")
    private int replicationFactor;

    @Bean
    public NewTopic deliveryEventsTopic() {
        return TopicBuilder.name(Constants.TOPIC_DELIVERY_EVENTS)
                .partitions(partitions)
                .replicas(replicationFactor)
                .build();
    }

    @Bean
    public NewTopic locationUpdatesTopic() {
        return TopicBuilder.name(Constants.TOPIC_LOCATION_UPDATES)
                .partitions(partitions)
                .replicas(replicationFactor)
                .build();
    }

    @Bean
    public NewTopic notificationEventsTopic() {
        return TopicBuilder.name(Constants.TOPIC_NOTIFICATION_EVENTS)
                .partitions(partitions)
                .replicas(replicationFactor)
                .build();
    }
}
