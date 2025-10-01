package com.logistics.delivery.dto.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationUpdateEvent {

    private Long driverId;
    private String driverName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal speed;
    private BigDecimal heading;
    private BigDecimal accuracy;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public static LocationUpdateEvent of(Long driverId, BigDecimal latitude, BigDecimal longitude) {
        return LocationUpdateEvent.builder()
                .driverId(driverId)
                .latitude(latitude)
                .longitude(longitude)
                .build();
    }
}
