package com.logistics.delivery.dto.response;

import com.logistics.delivery.entity.Delivery;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackingResponse {

    private String trackingNumber;
    private Delivery.DeliveryStatus status;
    private Delivery.DeliveryPriority priority;

    // Current location info
    private BigDecimal currentLatitude;
    private BigDecimal currentLongitude;
    private LocalDateTime lastLocationUpdate;

    // Destination
    private String deliveryAddress;
    private BigDecimal deliveryLatitude;
    private BigDecimal deliveryLongitude;

    // Driver info
    private String driverName;
    private String vehicleNumber;
    private String driverPhone;

    // Timing
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime actualDeliveryTime;

    // Distance info
    private BigDecimal remainingDistanceKm;
    private BigDecimal totalDistanceKm;

    // History
    private List<TrackingHistoryItem> history;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TrackingHistoryItem {
        private Delivery.DeliveryStatus status;
        private String description;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private LocalDateTime timestamp;
    }
}
