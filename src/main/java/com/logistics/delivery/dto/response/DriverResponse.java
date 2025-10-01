package com.logistics.delivery.dto.response;

import com.logistics.delivery.entity.Driver;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverResponse {

    private Long id;
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String phone;

    private String licenseNumber;
    private String vehicleType;
    private String vehicleNumber;
    private Driver.DriverStatus status;

    private BigDecimal currentLatitude;
    private BigDecimal currentLongitude;
    private LocalDateTime lastLocationUpdate;

    private BigDecimal rating;
    private Integer totalDeliveries;
    private Integer successfulDeliveries;
    private Double successRate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
