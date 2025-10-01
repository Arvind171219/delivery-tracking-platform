package com.logistics.delivery.repository;

import com.logistics.delivery.entity.Delivery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByTrackingNumber(String trackingNumber);

    Page<Delivery> findByCustomerId(Long customerId, Pageable pageable);

    Page<Delivery> findByDriverId(Long driverId, Pageable pageable);

    Page<Delivery> findByStatus(Delivery.DeliveryStatus status, Pageable pageable);

    Page<Delivery> findByStatusAndPriority(
            Delivery.DeliveryStatus status,
            Delivery.DeliveryPriority priority,
            Pageable pageable
    );

    List<Delivery> findByDriverIdAndStatusIn(
            Long driverId,
            List<Delivery.DeliveryStatus> statuses
    );

    @Query("SELECT d FROM Delivery d WHERE d.status = :status AND d.createdAt >= :since")
    List<Delivery> findRecentByStatus(
            @Param("status") Delivery.DeliveryStatus status,
            @Param("since") LocalDateTime since
    );

    @Query("SELECT d FROM Delivery d WHERE d.driver.id = :driverId AND d.status IN ('ASSIGNED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY')")
    List<Delivery> findActiveDeliveriesByDriver(@Param("driverId") Long driverId);

    @Query("SELECT COUNT(d) FROM Delivery d WHERE d.status = :status")
    Long countByStatus(@Param("status") Delivery.DeliveryStatus status);

    boolean existsByTrackingNumber(String trackingNumber);
}
