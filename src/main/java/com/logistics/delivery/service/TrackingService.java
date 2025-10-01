package com.logistics.delivery.service;

import com.logistics.delivery.dto.response.TrackingResponse;
import com.logistics.delivery.entity.Delivery;
import com.logistics.delivery.entity.Location;
import com.logistics.delivery.entity.TrackingHistory;
import com.logistics.delivery.exception.ResourceNotFoundException;
import com.logistics.delivery.repository.DeliveryRepository;
import com.logistics.delivery.repository.TrackingHistoryRepository;
import com.logistics.delivery.utils.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private final DeliveryRepository deliveryRepository;
    private final TrackingHistoryRepository trackingHistoryRepository;
    private final DriverService driverService;
    private final DistanceCalculator distanceCalculator;

    @Transactional(readOnly = true)
    public TrackingResponse trackDelivery(String trackingNumber) {
        Delivery delivery = deliveryRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "trackingNumber", trackingNumber));

        TrackingResponse response = TrackingResponse.builder()
                .trackingNumber(delivery.getTrackingNumber())
                .status(delivery.getStatus())
                .priority(delivery.getPriority())
                .deliveryAddress(delivery.getDeliveryAddress())
                .deliveryLatitude(delivery.getDeliveryLatitude())
                .deliveryLongitude(delivery.getDeliveryLongitude())
                .estimatedDeliveryTime(delivery.getEstimatedDeliveryTime())
                .actualDeliveryTime(delivery.getActualDeliveryTime())
                .totalDistanceKm(delivery.getDistanceKm())
                .build();

        // Add driver and current location info
        if (delivery.getDriver() != null) {
            response.setDriverName(delivery.getDriver().getUser().getFullName());
            response.setVehicleNumber(delivery.getDriver().getVehicleNumber());
            response.setDriverPhone(delivery.getDriver().getUser().getPhone());

            // Get real-time location from Redis
            Location currentLocation = driverService.getDriverCurrentLocation(delivery.getDriver().getId());
            if (currentLocation != null) {
                response.setCurrentLatitude(currentLocation.getLatitude());
                response.setCurrentLongitude(currentLocation.getLongitude());
                response.setLastLocationUpdate(currentLocation.getTimestamp());

                // Calculate remaining distance
                BigDecimal remainingDistance = distanceCalculator.calculateDistance(
                        currentLocation.getLatitude(), currentLocation.getLongitude(),
                        delivery.getDeliveryLatitude(), delivery.getDeliveryLongitude()
                );
                response.setRemainingDistanceKm(remainingDistance);

                // Calculate and update ETA
                Long etaMinutes = distanceCalculator.calculateETA(remainingDistance, currentLocation.getSpeed());
                if (etaMinutes > 0) {
                    response.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(etaMinutes));
                }
            }
        }

        // Add tracking history
        List<TrackingHistory> history = trackingHistoryRepository
                .findByTrackingNumberOrderByCreatedAtDesc(trackingNumber);

        response.setHistory(history.stream()
                .map(h -> TrackingResponse.TrackingHistoryItem.builder()
                        .status(h.getStatus())
                        .description(h.getDescription())
                        .latitude(h.getLatitude())
                        .longitude(h.getLongitude())
                        .timestamp(h.getCreatedAt())
                        .build())
                .collect(Collectors.toList()));

        return response;
    }

    @Transactional(readOnly = true)
    public List<TrackingResponse.TrackingHistoryItem> getTrackingHistory(String trackingNumber) {
        List<TrackingHistory> history = trackingHistoryRepository
                .findByTrackingNumberOrderByCreatedAtDesc(trackingNumber);

        return history.stream()
                .map(h -> TrackingResponse.TrackingHistoryItem.builder()
                        .status(h.getStatus())
                        .description(h.getDescription())
                        .latitude(h.getLatitude())
                        .longitude(h.getLongitude())
                        .timestamp(h.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}
