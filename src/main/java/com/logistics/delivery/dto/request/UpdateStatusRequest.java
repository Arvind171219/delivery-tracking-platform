package com.logistics.delivery.dto.request;

import com.logistics.delivery.entity.Delivery;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStatusRequest {

    @NotNull(message = "Status is required")
    private Delivery.DeliveryStatus status;

    private String notes;
    private String failureReason;
    private String cancellationReason;
}
