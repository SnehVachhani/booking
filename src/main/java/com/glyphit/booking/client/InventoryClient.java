package com.glyphit.booking.client;

import com.glyphit.booking.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Point this to your Inventory service base path. For local dev use e.g. http://localhost:8081
 */
@FeignClient(name = "inventory-service", url = "${inventory.service.url:http://localhost:8080}")
public interface InventoryClient {

    @PostMapping("/api/inventory/seats/availability")
    AvailabilityResponse checkAvailability(@RequestBody AvailabilityRequest request);

    @PostMapping("/api/inventory/seats/hold")
    HoldResponse holdSeats(@RequestBody HoldRequest request);

    @PostMapping("/api/inventory/seats/confirm")
    BasicResponse confirmSeats(@RequestBody ConfirmRequest request);

    @PostMapping("/api/inventory/seats/release")
    BasicResponse releaseSeats(@RequestBody ReleaseRequest request);

    // --- DTOs as nested static classes for convenience (or place in separate files) ---

}