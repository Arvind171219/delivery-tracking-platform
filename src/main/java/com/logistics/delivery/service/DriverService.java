package com.logistics.delivery.service;

import com.logistics.delivery.dto.request.UpdateLocationRequest;
import com.logistics.delivery.dto.response.DriverResponse;
import com.logistics.delivery.entity.Driver;
import com.logistics.delivery.entity.Location;
import com.logistics.delivery.exception.ResourceNotFoundException;
import com.logistics.delivery.kafka.producer.LocationEventProducer;
import com.logistics.delivery.mapper.DriverMapper;
import com.logistics.delivery.repository.DriverRepository;
import com.logistics.delivery.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverMapper driverMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final LocationEventProducer locationEventProducer;

    @Transactional(readOnly = true)
    public DriverResponse getDriverById(Long id) {
        Driver driver = findDriverById(id);
        return driverMapper.toResponse(driver);
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> getAvailableDrivers() {
        return driverRepository.findByStatus(Driver.DriverStatus.AVAILABLE).stream()
                .map(driverMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> findNearbyDrivers(BigDecimal latitude, BigDecimal longitude, Double radiusKm) {
        Double radius = radiusKm != null ? radiusKm : Constants.PROXIMITY_RADIUS_KM;
        return driverRepository.findAvailableDriversWithinRadius(latitude, longitude, radius).stream()
                .map(driverMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateDriverLocation(Long driverId, UpdateLocationRequest request) {
        Driver driver = findDriverById(driverId);

        // Update database
        driver.setCurrentLatitude(request.getLatitude());
        driver.setCurrentLongitude(request.getLongitude());
        driver.setLastLocationUpdate(LocalDateTime.now());
        driverRepository.save(driver);

        // Update Redis cache with TTL
        Location location = Location.builder()
                .driverId(driverId)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .speed(request.getSpeed())
                .heading(request.getHeading())
                .accuracy(request.getAccuracy())
                .timestamp(LocalDateTime.now())
                .build();

        String key = Constants.REDIS_DRIVER_LOCATION_PREFIX + driverId;
        redisTemplate.opsForValue().set(key, location, Constants.LOCATION_TTL, TimeUnit.SECONDS);

        // Publish location update event
        locationEventProducer.publishLocationUpdate(location);

        log.debug("Updated location for driver {}: {}, {}", driverId,
                request.getLatitude(), request.getLongitude());
    }

    @Transactional
    public void updateDriverStatus(Long driverId, Driver.DriverStatus status) {
        Driver driver = findDriverById(driverId);
        driver.setStatus(status);
        driverRepository.save(driver);
        log.info("Driver {} status updated to {}", driverId, status);
    }

    public Location getDriverCurrentLocation(Long driverId) {
        String key = Constants.REDIS_DRIVER_LOCATION_PREFIX + driverId;
        return (Location) redisTemplate.opsForValue().get(key);
    }

    private Driver findDriverById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", "id", id));
    }
}
