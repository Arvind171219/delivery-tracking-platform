package com.logistics.delivery.kafka.producer;

import com.logistics.delivery.dto.event.LocationUpdateEvent;
import com.logistics.delivery.entity.Location;
import com.logistics.delivery.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocationEventProducer {

    private final KafkaTemplate<String, LocationUpdateEvent> kafkaTemplate;

    public void publishLocationUpdate(Location location) {
        LocationUpdateEvent event = LocationUpdateEvent.builder()
                .driverId(location.getDriverId())
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .speed(location.getSpeed())
                .heading(location.getHeading())
                .accuracy(location.getAccuracy())
                .build();

        kafkaTemplate.send(Constants.TOPIC_LOCATION_UPDATES, String.valueOf(location.getDriverId()), event);
        log.debug("Location update published for driver {}", location.getDriverId());
    }
}
