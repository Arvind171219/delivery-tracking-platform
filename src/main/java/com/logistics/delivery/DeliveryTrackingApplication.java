package com.logistics.delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.Collections;
import java.util.TimeZone;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.logistics.delivery.repository")
@EnableCaching
@EnableKafka
@EnableAsync
public class DeliveryTrackingApplication {

    static {
        // Force timezone before ANY class loading
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        System.setProperty("user.timezone", "UTC");
        System.setProperty("org.hibernate.timezone", "UTC");
        System.setProperty("spring.jpa.properties.hibernate.jdbc.time_zone", "UTC");
    }

    public static void main(String[] args) {
        // Double ensure timezone is set
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        System.setProperty("user.timezone", "UTC");

        SpringApplication app = new SpringApplication(DeliveryTrackingApplication.class);
        app.setDefaultProperties(Collections.singletonMap("spring.jackson.time-zone", "UTC"));
        app.run(args);
    }
}
