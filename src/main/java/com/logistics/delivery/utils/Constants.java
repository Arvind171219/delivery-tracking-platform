package com.logistics.delivery.utils;

public final class Constants {

    private Constants() {
        // Prevent instantiation
    }

    // Redis Keys
    public static final String REDIS_DRIVER_LOCATION_PREFIX = "driver:location:";
    public static final String REDIS_DELIVERY_CACHE_PREFIX = "delivery:cache:";
    public static final String REDIS_ROUTE_CACHE_PREFIX = "route:cache:";
    public static final String REDIS_ETA_CACHE_PREFIX = "eta:cache:";

    // Kafka Topics
    public static final String TOPIC_DELIVERY_EVENTS = "delivery-events";
    public static final String TOPIC_LOCATION_UPDATES = "location-updates";
    public static final String TOPIC_NOTIFICATION_EVENTS = "notification-events";

    // Cache Names
    public static final String CACHE_DELIVERIES = "deliveries";
    public static final String CACHE_DRIVERS = "drivers";
    public static final String CACHE_ROUTES = "routes";

    // TTL values (in seconds)
    public static final long LOCATION_TTL = 30L;
    public static final long DELIVERY_CACHE_TTL = 300L; // 5 minutes
    public static final long ROUTE_CACHE_TTL = 300L; // 5 minutes
    public static final long ETA_CACHE_TTL = 60L; // 1 minute

    // Business rules
    public static final double PROXIMITY_RADIUS_KM = 10.0;
    public static final double AVERAGE_SPEED_KMH = 40.0;
    public static final int MAX_DRIVER_DELIVERIES = 5;
    public static final int EARTH_RADIUS_KM = 6371;

    // Tracking number format
    public static final String TRACKING_NUMBER_PREFIX = "DLV";
    public static final int TRACKING_NUMBER_RANDOM_LENGTH = 6;

    // Security
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
}
