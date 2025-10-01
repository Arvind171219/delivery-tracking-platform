package com.logistics.delivery.repository;

import com.logistics.delivery.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByUserId(Long userId);

    Optional<Driver> findByLicenseNumber(String licenseNumber);

    List<Driver> findByStatus(Driver.DriverStatus status);

    /**
     * Find available drivers within a radius using Haversine formula
     * @param latitude center latitude
     * @param longitude center longitude
     * @param radiusKm search radius in kilometers
     * @return list of available drivers within radius
     */
    @Query(value = """
        SELECT d.* FROM drivers d
        WHERE d.status = 'AVAILABLE'
        AND d.current_latitude IS NOT NULL
        AND d.current_longitude IS NOT NULL
        AND (
            6371 * acos(
                cos(radians(:latitude)) * cos(radians(d.current_latitude)) *
                cos(radians(d.current_longitude) - radians(:longitude)) +
                sin(radians(:latitude)) * sin(radians(d.current_latitude))
            )
        ) <= :radiusKm
        ORDER BY (
            6371 * acos(
                cos(radians(:latitude)) * cos(radians(d.current_latitude)) *
                cos(radians(d.current_longitude) - radians(:longitude)) +
                sin(radians(:latitude)) * sin(radians(d.current_latitude))
            )
        ) ASC
        LIMIT 10
        """, nativeQuery = true)
    List<Driver> findAvailableDriversWithinRadius(
            @Param("latitude") BigDecimal latitude,
            @Param("longitude") BigDecimal longitude,
            @Param("radiusKm") Double radiusKm
    );

    @Query("SELECT COUNT(d) FROM Delivery d WHERE d.driver.id = :driverId AND d.status IN ('ASSIGNED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY')")
    Long countActiveDeliveriesByDriverId(@Param("driverId") Long driverId);
}
