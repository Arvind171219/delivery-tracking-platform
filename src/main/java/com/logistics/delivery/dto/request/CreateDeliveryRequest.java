package com.logistics.delivery.dto.request;

import com.logistics.delivery.entity.Delivery;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateDeliveryRequest {

    // Pickup details
    @NotBlank(message = "Pickup name is required")
    private String pickupName;

    @NotBlank(message = "Pickup phone is required")
    private String pickupPhone;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotNull(message = "Pickup latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal pickupLongitude;

    // Delivery details
    @NotBlank(message = "Delivery name is required")
    private String deliveryName;

    @NotBlank(message = "Delivery phone is required")
    private String deliveryPhone;

    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;

    @NotNull(message = "Delivery latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal deliveryLatitude;

    @NotNull(message = "Delivery longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal deliveryLongitude;

    // Package information
    private String packageDescription;

    @Positive(message = "Package weight must be positive")
    private BigDecimal packageWeight;

    @Positive(message = "Package value must be positive")
    private BigDecimal packageValue;

    // Priority and scheduling
    private Delivery.DeliveryPriority priority = Delivery.DeliveryPriority.NORMAL;

    @Future(message = "Scheduled pickup time must be in the future")
    private LocalDateTime scheduledPickupTime;

    private String notes;
}
