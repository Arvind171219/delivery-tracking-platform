package com.logistics.delivery.kafka.producer;

import com.logistics.delivery.dto.event.DeliveryEvent;
import com.logistics.delivery.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryEventProducer {

    private final KafkaTemplate<String, DeliveryEvent> kafkaTemplate;

    public void publishDeliveryEvent(DeliveryEvent event) {
        log.debug("Publishing delivery event: {}", event.getTrackingNumber());

        CompletableFuture<SendResult<String, DeliveryEvent>> future =
                kafkaTemplate.send(Constants.TOPIC_DELIVERY_EVENTS, event.getTrackingNumber(), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish delivery event for {}: {}",
                        event.getTrackingNumber(), ex.getMessage());
            } else {
                log.debug("Delivery event published successfully for {}",
                        event.getTrackingNumber());
            }
        });
    }
}
