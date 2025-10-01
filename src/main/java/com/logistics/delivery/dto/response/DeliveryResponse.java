package com.logistics.delivery.dto.response;

import com.logistics.delivery.entity.Delivery;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryResponse {

    private Long id;
    private String trackingNumber;

    // Customer info
    private Long customerId;
    private String customerName;

    // Driver info
    private Long driverId;
    private String driverName;
    private String vehicleNumber;

    // Pickup details
    private String pickupName;
    private String pickupPhone;
    private String pickupAddress;
    private BigDecimal pickupLatitude;
    private BigDecimal pickupLongitude;

    // Delivery details
    private String deliveryName;
    private String deliveryPhone;
    private String deliveryAddress;
    private BigDecimal deliveryLatitude;
    private BigDecimal deliveryLongitude;

    // Package information
    private String packageDescription;
    private BigDecimal packageWeight;
    private BigDecimal packageValue;

    // Status and timing
    private Delivery.DeliveryStatus status;
    private Delivery.DeliveryPriority priority;

    private LocalDateTime scheduledPickupTime;
    private LocalDateTime actualPickupTime;
    private LocalDateTime estimatedDeliveryTime;
    private LocalDateTime actualDeliveryTime;

    // Distance and cost
    private BigDecimal distanceKm;
    private BigDecimal deliveryCost;

    // Additional info
    private String notes;
    private String cancellationReason;
    private String failureReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
