package com.logistics.delivery.utils;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates unique tracking numbers in the format: DLV-YYYYMMDD-XXXXXX
 * Example: DLV-20250115-A3K9M2
 */
@Component
public class TrackingNumberGenerator {

    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a unique tracking number
     * @return tracking number in format DLV-YYYYMMDD-XXXXXX
     */
    public String generate() {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        String randomPart = generateRandomString(Constants.TRACKING_NUMBER_RANDOM_LENGTH);
        return String.format("%s-%s-%s", Constants.TRACKING_NUMBER_PREFIX, datePart, randomPart);
    }

    /**
     * Generates a random alphanumeric string
     * @param length length of the random string
     * @return random alphanumeric string
     */
    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(ALPHANUMERIC.length());
            sb.append(ALPHANUMERIC.charAt(index));
        }
        return sb.toString();
    }

    /**
     * Validates tracking number format
     * @param trackingNumber tracking number to validate
     * @return true if valid, false otherwise
     */
    public boolean isValid(String trackingNumber) {
        if (trackingNumber == null || trackingNumber.isEmpty()) {
            return false;
        }

        String pattern = "^" + Constants.TRACKING_NUMBER_PREFIX + "-\\d{8}-[A-Z0-9]{" +
                        Constants.TRACKING_NUMBER_RANDOM_LENGTH + "}$";
        return trackingNumber.matches(pattern);
    }
}
