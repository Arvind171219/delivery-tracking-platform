package com.logistics.delivery.dto.request;

import com.logistics.delivery.entity.Delivery;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateDeliveryRequest {

    private Delivery.DeliveryPriority priority;
    private LocalDateTime scheduledPickupTime;
    private String notes;
}
