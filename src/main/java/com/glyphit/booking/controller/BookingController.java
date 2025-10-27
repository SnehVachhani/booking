// src/main/java/com/glyphit/booking/controller/BookingController.java
package com.glyphit.booking.controller;

import com.glyphit.booking.dto.BookingRequest;
import com.glyphit.booking.dto.ConfirmBookingResponse;
import com.glyphit.booking.model.ApiResponse;
import com.glyphit.booking.model.Booking;
import com.glyphit.booking.service.BookingService;
import com.glyphit.booking.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Booking>> createBooking(@Valid @RequestBody BookingRequest request) {
        Booking createdBooking = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>("SUCCESS", "Booking created successfully", createdBooking)
        );
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<Booking>> confirmBooking(@Valid @RequestBody BookingRequest request) {
        Booking confirmedBooking = bookingService.confirmBooking(request.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>("SUCCESS", "Booking confirmed successfully", confirmedBooking)
        );
    }

    @PostMapping("/confirm-internal")
    public ConfirmBookingResponse confirmBookingInternal(@Valid @RequestBody BookingRequest request) {
        ConfirmBookingResponse confirmedBookingInternal = bookingService.confirmBookingInternal(request.getId());
        return confirmedBookingInternal;
    }

    @PostMapping("/cancel")
    public ResponseEntity<ApiResponse<Booking>> cancelBooking(@Valid @RequestBody BookingRequest request) {
        Booking canceledBooking = bookingService.cancelBooking(request.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>("SUCCESS", "Booking canceled successfully", canceledBooking)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Booking>> getBookingById(@PathVariable Long id) {
        Booking booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(
                new ApiResponse<>("SUCCESS", "Booking retrieved successfully", booking)
        );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<Booking>> updateBooking(@Valid @RequestBody BookingRequest request) {
        Booking updatedBooking = bookingService.updateBooking(request.toEntity());
        return ResponseEntity.ok(
                new ApiResponse<>("SUCCESS", "Booking updated successfully", updatedBooking)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Booking>>> getAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(
                new ApiResponse<>("SUCCESS", "Bookings retrieved successfully", bookings)
        );
    }
}
