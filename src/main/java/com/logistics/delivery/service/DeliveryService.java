package com.logistics.delivery.service;

import com.logistics.delivery.dto.event.DeliveryEvent;
import com.logistics.delivery.dto.request.CreateDeliveryRequest;
import com.logistics.delivery.dto.request.UpdateDeliveryRequest;
import com.logistics.delivery.dto.request.UpdateStatusRequest;
import com.logistics.delivery.dto.response.DeliveryResponse;
import com.logistics.delivery.entity.Delivery;
import com.logistics.delivery.entity.Driver;
import com.logistics.delivery.entity.TrackingHistory;
import com.logistics.delivery.entity.User;
import com.logistics.delivery.exception.BadRequestException;
import com.logistics.delivery.exception.ResourceNotFoundException;
import com.logistics.delivery.kafka.producer.DeliveryEventProducer;
import com.logistics.delivery.mapper.DeliveryMapper;
import com.logistics.delivery.repository.DeliveryRepository;
import com.logistics.delivery.repository.DriverRepository;
import com.logistics.delivery.repository.TrackingHistoryRepository;
import com.logistics.delivery.repository.UserRepository;
import com.logistics.delivery.utils.DistanceCalculator;
import com.logistics.delivery.utils.TrackingNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final TrackingHistoryRepository trackingHistoryRepository;
    private final DeliveryMapper deliveryMapper;
    private final TrackingNumberGenerator trackingNumberGenerator;
    private final DistanceCalculator distanceCalculator;
    private final DeliveryEventProducer deliveryEventProducer;

    @Transactional
    public DeliveryResponse createDelivery(CreateDeliveryRequest request, Long customerId) {
        log.info("Creating new delivery for customer: {}", customerId);

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", customerId));

        Delivery delivery = deliveryMapper.toEntity(request);
        delivery.setCustomer(customer);
        delivery.setTrackingNumber(generateUniqueTrackingNumber());

        // Calculate distance
        BigDecimal distance = distanceCalculator.calculateDistance(
                request.getPickupLatitude(), request.getPickupLongitude(),
                request.getDeliveryLatitude(), request.getDeliveryLongitude()
        );
        delivery.setDistanceKm(distance);

        // Calculate delivery cost (simple formula: base + distance * rate)
        BigDecimal baseCost = BigDecimal.valueOf(5.00);
        BigDecimal perKmRate = BigDecimal.valueOf(2.50);
        BigDecimal cost = baseCost.add(distance.multiply(perKmRate));
        delivery.setDeliveryCost(cost);

        delivery = deliveryRepository.save(delivery);

        // Create tracking history
        createTrackingHistory(delivery, Delivery.DeliveryStatus.PENDING,
                "Delivery created and pending assignment", customerId);

        // Publish event
        deliveryEventProducer.publishDeliveryEvent(
                DeliveryEvent.of(delivery.getId(), delivery.getTrackingNumber(),
                        Delivery.DeliveryStatus.PENDING, null)
        );

        log.info("Delivery created successfully: {}", delivery.getTrackingNumber());
        return deliveryMapper.toResponse(delivery);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "deliveries", key = "#id")
    public DeliveryResponse getDeliveryById(Long id) {
        Delivery delivery = findDeliveryById(id);
        return deliveryMapper.toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public DeliveryResponse getDeliveryByTrackingNumber(String trackingNumber) {
        Delivery delivery = deliveryRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "trackingNumber", trackingNumber));
        return deliveryMapper.toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryResponse> getAllDeliveries(Pageable pageable) {
        return deliveryRepository.findAll(pageable)
                .map(deliveryMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryResponse> getDeliveriesByStatus(Delivery.DeliveryStatus status, Pageable pageable) {
        return deliveryRepository.findByStatus(status, pageable)
                .map(deliveryMapper::toResponse);
    }

    @Transactional
    @CacheEvict(value = "deliveries", key = "#id")
    public DeliveryResponse updateDelivery(Long id, UpdateDeliveryRequest request) {
        Delivery delivery = findDeliveryById(id);

        if (!delivery.canBeAssigned()) {
            throw new BadRequestException("Cannot update delivery in current status: " + delivery.getStatus());
        }

        if (request.getPriority() != null) {
            delivery.setPriority(request.getPriority());
        }
        if (request.getScheduledPickupTime() != null) {
            delivery.setScheduledPickupTime(request.getScheduledPickupTime());
        }
        if (request.getNotes() != null) {
            delivery.setNotes(request.getNotes());
        }

        delivery = deliveryRepository.save(delivery);
        log.info("Delivery updated: {}", delivery.getTrackingNumber());

        return deliveryMapper.toResponse(delivery);
    }

    @Transactional
    @CacheEvict(value = "deliveries", key = "#id")
    public DeliveryResponse assignDriver(Long id, Long driverId, Long assignedBy) {
        Delivery delivery = findDeliveryById(id);
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", "id", driverId));

        if (!delivery.canBeAssigned()) {
            throw new BadRequestException("Delivery cannot be assigned in current status: " + delivery.getStatus());
        }

        if (driver.getStatus() != Driver.DriverStatus.AVAILABLE) {
            throw new BadRequestException("Driver is not available");
        }

        delivery.setDriver(driver);
        delivery.setStatus(Delivery.DeliveryStatus.ASSIGNED);
        delivery = deliveryRepository.save(delivery);

        // Update driver status
        driver.setStatus(Driver.DriverStatus.BUSY);
        driverRepository.save(driver);

        // Create tracking history
        createTrackingHistory(delivery, Delivery.DeliveryStatus.ASSIGNED,
                "Delivery assigned to driver: " + driver.getUser().getFullName(), assignedBy);

        // Publish event
        deliveryEventProducer.publishDeliveryEvent(
                DeliveryEvent.of(delivery.getId(), delivery.getTrackingNumber(),
                        Delivery.DeliveryStatus.ASSIGNED, Delivery.DeliveryStatus.PENDING)
        );

        log.info("Delivery {} assigned to driver {}", delivery.getTrackingNumber(), driverId);
        return deliveryMapper.toResponse(delivery);
    }

    @Transactional
    @CacheEvict(value = "deliveries", key = "#id")
    public DeliveryResponse updateStatus(Long id, UpdateStatusRequest request, Long updatedBy) {
        Delivery delivery = findDeliveryById(id);
        Delivery.DeliveryStatus oldStatus = delivery.getStatus();
        Delivery.DeliveryStatus newStatus = request.getStatus();

        validateStatusTransition(oldStatus, newStatus);

        delivery.setStatus(newStatus);

        // Update timing based on status
        switch (newStatus) {
            case PICKED_UP -> delivery.setActualPickupTime(LocalDateTime.now());
            case DELIVERED -> delivery.setActualDeliveryTime(LocalDateTime.now());
            case FAILED -> delivery.setFailureReason(request.getFailureReason());
            case CANCELLED -> delivery.setCancellationReason(request.getCancellationReason());
        }

        delivery = deliveryRepository.save(delivery);

        // Create tracking history
        createTrackingHistory(delivery, newStatus, request.getNotes(), updatedBy);

        // Publish event
        deliveryEventProducer.publishDeliveryEvent(
                DeliveryEvent.of(delivery.getId(), delivery.getTrackingNumber(), newStatus, oldStatus)
        );

        log.info("Delivery {} status updated: {} -> {}", delivery.getTrackingNumber(), oldStatus, newStatus);
        return deliveryMapper.toResponse(delivery);
    }

    private Delivery findDeliveryById(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "id", id));
    }

    private String generateUniqueTrackingNumber() {
        String trackingNumber;
        do {
            trackingNumber = trackingNumberGenerator.generate();
        } while (deliveryRepository.existsByTrackingNumber(trackingNumber));
        return trackingNumber;
    }

    private void createTrackingHistory(Delivery delivery, Delivery.DeliveryStatus status,
                                      String description, Long userId) {
        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;

        TrackingHistory history = TrackingHistory.builder()
                .delivery(delivery)
                .status(status)
                .description(description)
                .createdBy(user)
                .build();

        trackingHistoryRepository.save(history);
    }

    private void validateStatusTransition(Delivery.DeliveryStatus from, Delivery.DeliveryStatus to) {
        // Add validation logic for valid status transitions
        if (from == Delivery.DeliveryStatus.DELIVERED || from == Delivery.DeliveryStatus.CANCELLED) {
            throw new BadRequestException("Cannot change status from " + from);
        }
    }
}
