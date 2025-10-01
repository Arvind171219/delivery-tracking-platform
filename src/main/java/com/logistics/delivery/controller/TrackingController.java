package com.logistics.delivery.controller;

import com.logistics.delivery.dto.response.ApiResponse;
import com.logistics.delivery.dto.response.TrackingResponse;
import com.logistics.delivery.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tracking", description = "Real-time delivery tracking endpoints")
@RestController
@RequestMapping("/api/v1/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    @Operation(summary = "Get real-time tracking information")
    @GetMapping("/{trackingNumber}/live")
    public ResponseEntity<ApiResponse<TrackingResponse>> getLiveTracking(@PathVariable String trackingNumber) {
        TrackingResponse response = trackingService.trackDelivery(trackingNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get tracking history")
    @GetMapping("/{trackingNumber}/history")
    public ResponseEntity<ApiResponse<List<TrackingResponse.TrackingHistoryItem>>> getTrackingHistory(
            @PathVariable String trackingNumber) {
        List<TrackingResponse.TrackingHistoryItem> response = trackingService.getTrackingHistory(trackingNumber);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
