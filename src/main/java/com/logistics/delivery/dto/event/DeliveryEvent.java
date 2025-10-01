package com.logistics.delivery.dto.event;

import com.logistics.delivery.entity.Delivery;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryEvent {

    private Long deliveryId;
    private String trackingNumber;
    private Delivery.DeliveryStatus status;
    private Delivery.DeliveryStatus previousStatus;
    private Long driverId;
    private Long customerId;
    private String description;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public static DeliveryEvent of(Long deliveryId, String trackingNumber,
                                   Delivery.DeliveryStatus newStatus,
                                   Delivery.DeliveryStatus oldStatus) {
        return DeliveryEvent.builder()
                .deliveryId(deliveryId)
                .trackingNumber(trackingNumber)
                .status(newStatus)
                .previousStatus(oldStatus)
                .build();
    }
}
