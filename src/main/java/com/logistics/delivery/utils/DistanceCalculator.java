package com.logistics.delivery.utils;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility class for calculating distances between geographical coordinates
 * Uses the Haversine formula for accurate distance calculation
 */
@Component
public class DistanceCalculator {

    /**
     * Calculate distance between two points using Haversine formula
     *
     * @param lat1 Latitude of point 1
     * @param lon1 Longitude of point 1
     * @param lat2 Latitude of point 2
     * @param lon2 Longitude of point 2
     * @return Distance in kilometers
     */
    public BigDecimal calculateDistance(BigDecimal lat1, BigDecimal lon1,
                                       BigDecimal lat2, BigDecimal lon2) {

        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return BigDecimal.ZERO;
        }

        double lat1Rad = Math.toRadians(lat1.doubleValue());
        double lon1Rad = Math.toRadians(lon1.doubleValue());
        double lat2Rad = Math.toRadians(lat2.doubleValue());
        double lon2Rad = Math.toRadians(lon2.doubleValue());

        double deltaLat = lat2Rad - lat1Rad;
        double deltaLon = lon2Rad - lon1Rad;

        // Haversine formula
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distance = Constants.EARTH_RADIUS_KM * c;

        return BigDecimal.valueOf(distance).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate estimated time of arrival (ETA) in minutes
     *
     * @param distanceKm Distance in kilometers
     * @param averageSpeedKmh Average speed in km/h (defaults to constant if null)
     * @return ETA in minutes
     */
    public Long calculateETA(BigDecimal distanceKm, BigDecimal averageSpeedKmh) {
        if (distanceKm == null || distanceKm.compareTo(BigDecimal.ZERO) == 0) {
            return 0L;
        }

        BigDecimal speed = averageSpeedKmh != null ? averageSpeedKmh :
                          BigDecimal.valueOf(Constants.AVERAGE_SPEED_KMH);

        if (speed.compareTo(BigDecimal.ZERO) == 0) {
            return 0L;
        }

        // Time in hours = Distance / Speed
        BigDecimal timeInHours = distanceKm.divide(speed, 4, RoundingMode.HALF_UP);

        // Convert to minutes
        BigDecimal timeInMinutes = timeInHours.multiply(BigDecimal.valueOf(60));

        return timeInMinutes.longValue();
    }

    /**
     * Check if a point is within a certain radius of another point
     *
     * @param lat1 Latitude of center point
     * @param lon1 Longitude of center point
     * @param lat2 Latitude of point to check
     * @param lon2 Longitude of point to check
     * @param radiusKm Radius in kilometers
     * @return true if point 2 is within radius of point 1
     */
    public boolean isWithinRadius(BigDecimal lat1, BigDecimal lon1,
                                  BigDecimal lat2, BigDecimal lon2,
                                  double radiusKm) {
        BigDecimal distance = calculateDistance(lat1, lon1, lat2, lon2);
        return distance.doubleValue() <= radiusKm;
    }

    /**
     * Calculate bearing (direction) from point 1 to point 2
     *
     * @param lat1 Latitude of point 1
     * @param lon1 Longitude of point 1
     * @param lat2 Latitude of point 2
     * @param lon2 Longitude of point 2
     * @return Bearing in degrees (0-360)
     */
    public BigDecimal calculateBearing(BigDecimal lat1, BigDecimal lon1,
                                       BigDecimal lat2, BigDecimal lon2) {
        double lat1Rad = Math.toRadians(lat1.doubleValue());
        double lon1Rad = Math.toRadians(lon1.doubleValue());
        double lat2Rad = Math.toRadians(lat2.doubleValue());
        double lon2Rad = Math.toRadians(lon2.doubleValue());

        double deltaLon = lon2Rad - lon1Rad;

        double y = Math.sin(deltaLon) * Math.cos(lat2Rad);
        double x = Math.cos(lat1Rad) * Math.sin(lat2Rad) -
                   Math.sin(lat1Rad) * Math.cos(lat2Rad) * Math.cos(deltaLon);

        double bearing = Math.toDegrees(Math.atan2(y, x));

        // Normalize to 0-360
        bearing = (bearing + 360) % 360;

        return BigDecimal.valueOf(bearing).setScale(2, RoundingMode.HALF_UP);
    }
}
