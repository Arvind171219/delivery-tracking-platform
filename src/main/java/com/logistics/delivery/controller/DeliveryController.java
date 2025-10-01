package com.logistics.delivery.controller;

import com.logistics.delivery.dto.request.AssignDriverRequest;
import com.logistics.delivery.dto.request.CreateDeliveryRequest;
import com.logistics.delivery.dto.request.UpdateDeliveryRequest;
import com.logistics.delivery.dto.request.UpdateStatusRequest;
import com.logistics.delivery.dto.response.ApiResponse;
import com.logistics.delivery.dto.response.DeliveryResponse;
import com.logistics.delivery.entity.Delivery;
import com.logistics.delivery.security.CustomUserDetails;
import com.logistics.delivery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Deliveries", description = "Delivery management endpoints")
@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(summary = "Create a new delivery")
    @PostMapping
    public ResponseEntity<ApiResponse<DeliveryResponse>> createDelivery(
            @Valid @RequestBody CreateDeliveryRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DeliveryResponse response = deliveryService.createDelivery(request, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Delivery created successfully", response));
    }

    @Operation(summary = "Get delivery by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> getDeliveryById(@PathVariable Long id) {
        DeliveryResponse response = deliveryService.getDeliveryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Track delivery by tracking number")
    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> trackDelivery(@PathVariable String trackingNumber) {
        DeliveryResponse response = deliveryService.getDeliveryByTrackingNumber(trackingNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get all deliveries with pagination")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<DeliveryResponse>>> getAllDeliveries(Pageable pageable) {
        Page<DeliveryResponse> response = deliveryService.getAllDeliveries(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get deliveries by status")
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<DeliveryResponse>>> getDeliveriesByStatus(
            @PathVariable Delivery.DeliveryStatus status,
            Pageable pageable) {
        Page<DeliveryResponse> response = deliveryService.getDeliveriesByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update delivery details")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<ApiResponse<DeliveryResponse>> updateDelivery(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeliveryRequest request) {
        DeliveryResponse response = deliveryService.updateDelivery(id, request);
        return ResponseEntity.ok(ApiResponse.success("Delivery updated successfully", response));
    }

    @Operation(summary = "Assign driver to delivery")
    @PostMapping("/{id}/assign-driver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DeliveryResponse>> assignDriver(
            @PathVariable Long id,
            @Valid @RequestBody AssignDriverRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DeliveryResponse response = deliveryService.assignDriver(id, request.getDriverId(), userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Driver assigned successfully", response));
    }

    @Operation(summary = "Update delivery status")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    public ResponseEntity<ApiResponse<DeliveryResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        DeliveryResponse response = deliveryService.updateStatus(id, request, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", response));
    }
}
