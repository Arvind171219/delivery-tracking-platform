package com.logistics.delivery.kafka.consumer;

import com.logistics.delivery.dto.event.DeliveryEvent;
import com.logistics.delivery.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryEventConsumer {

    @KafkaListener(topics = Constants.TOPIC_DELIVERY_EVENTS, groupId = "${spring.kafka.consumer.group-id}")
    public void consumeDeliveryEvent(DeliveryEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("Consumed delivery event: {} - Status: {}",
                    event.getTrackingNumber(), event.getStatus());

            // Process the event (send notifications, update analytics, etc.)
            processDeliveryEvent(event);

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing delivery event: {}", e.getMessage(), e);
        }
    }

    private void processDeliveryEvent(DeliveryEvent event) {
        // Implement business logic: notifications, webhooks, analytics, etc.
        log.debug("Processing delivery event for {}", event.getTrackingNumber());
    }
}
