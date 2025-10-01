package com.logistics.delivery.repository;

import com.logistics.delivery.entity.TrackingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackingHistoryRepository extends JpaRepository<TrackingHistory, Long> {

    List<TrackingHistory> findByDeliveryIdOrderByCreatedAtDesc(Long deliveryId);

    @Query("SELECT th FROM TrackingHistory th WHERE th.delivery.trackingNumber = :trackingNumber ORDER BY th.createdAt DESC")
    List<TrackingHistory> findByTrackingNumberOrderByCreatedAtDesc(@Param("trackingNumber") String trackingNumber);

    @Query("SELECT th FROM TrackingHistory th WHERE th.delivery.id = :deliveryId AND th.latitude IS NOT NULL AND th.longitude IS NOT NULL ORDER BY th.createdAt DESC")
    List<TrackingHistory> findLocationHistoryByDeliveryId(@Param("deliveryId") Long deliveryId);
}
