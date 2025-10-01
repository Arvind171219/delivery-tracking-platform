package com.logistics.delivery.controller;

import com.logistics.delivery.dto.request.UpdateLocationRequest;
import com.logistics.delivery.dto.response.ApiResponse;
import com.logistics.delivery.dto.response.DriverResponse;
import com.logistics.delivery.entity.Driver;
import com.logistics.delivery.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Drivers", description = "Driver management endpoints")
@RestController
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DriverController {

    private final DriverService driverService;

    @Operation(summary = "Get driver by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> getDriverById(@PathVariable Long id) {
        DriverResponse response = driverService.getDriverById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get all available drivers")
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<DriverResponse>>> getAvailableDrivers() {
        List<DriverResponse> response = driverService.getAvailableDrivers();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Find nearby available drivers")
    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<DriverResponse>>> findNearbyDrivers(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(required = false) Double radiusKm) {
        List<DriverResponse> response = driverService.findNearbyDrivers(latitude, longitude, radiusKm);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update driver location")
    @PutMapping("/{id}/location")
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLocationRequest request) {
        driverService.updateDriverLocation(id, request);
        return ResponseEntity.ok(ApiResponse.success("Location updated successfully", null));
    }

    @Operation(summary = "Update driver status")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @PathVariable Long id,
            @RequestParam Driver.DriverStatus status) {
        driverService.updateDriverStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", null));
    }
}
