package com.logistics.delivery.entity;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Location DTO for Redis storage and real-time tracking
 * This is not a JPA entity, but a simple POJO for caching driver locations
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long driverId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal speed;
    private BigDecimal heading;
    private BigDecimal accuracy;
    private LocalDateTime timestamp;

    // Helper method to create location from coordinates
    public static Location of(BigDecimal latitude, BigDecimal longitude) {
        return Location.builder()
                .latitude(latitude)
                .longitude(longitude)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
