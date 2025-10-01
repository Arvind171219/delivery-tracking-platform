package com.logistics.delivery.config;

import com.logistics.delivery.entity.Driver;
import com.logistics.delivery.entity.User;
import com.logistics.delivery.repository.DriverRepository;
import com.logistics.delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            log.info("Checking if demo users exist...");

            // Create admin user if not exists
            if (!userRepository.existsByUsername("admin")) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@delivery.com")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("System Administrator")
                        .role(User.UserRole.ADMIN)
                        .isActive(true)
                        .build();
                userRepository.save(admin);
                log.info("Created admin user");
            }

            // Create test driver user if not exists
            if (!userRepository.existsByUsername("test_driver")) {
                User driverUser = User.builder()
                        .username("test_driver")
                        .email("driver@delivery.com")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("Test Driver")
                        .phone("+1234567890")
                        .role(User.UserRole.DRIVER)
                        .isActive(true)
                        .build();
                driverUser = userRepository.save(driverUser);
                log.info("Created test driver user");

                // Create driver profile
                Driver driver = Driver.builder()
                        .user(driverUser)
                        .licenseNumber("DL123456789")
                        .vehicleType("Motorcycle")
                        .vehicleNumber("ABC-1234")
                        .status(Driver.DriverStatus.AVAILABLE)
                        .currentLatitude(new BigDecimal("40.7128"))
                        .currentLongitude(new BigDecimal("-74.0060"))
                        .rating(new BigDecimal("4.5"))
                        .totalDeliveries(0)
                        .successfulDeliveries(0)
                        .build();
                driverRepository.save(driver);
                log.info("Created test driver profile");
            }

            // Create test customer user if not exists
            if (!userRepository.existsByUsername("test_customer")) {
                User customer = User.builder()
                        .username("test_customer")
                        .email("customer@delivery.com")
                        .password(passwordEncoder.encode("admin123"))
                        .fullName("Test Customer")
                        .phone("+0987654321")
                        .role(User.UserRole.CUSTOMER)
                        .isActive(true)
                        .build();
                userRepository.save(customer);
                log.info("Created test customer user");
            }

            log.info("Data initialization completed!");
        };
    }
}
