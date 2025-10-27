package com.glyphit.booking.dto;
// src/main/java/com/glyphit/booking/dto/BookingRequest.java

import com.glyphit.booking.model.Booking;
import com.glyphit.booking.model.BookingStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.*;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BookingRequest {

    private Long id;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotNull(message = "Booking status is required")
    private BookingStatus status;

    @Positive(message = "Total amount must be positive")
    private Double totalAmount;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "Hold token is required")
    private String holdToken;

    @NotBlank(message = "Idempotency key is required")
    private String idempotencyKey;

    @NotNull(message = "Created at is required")
    private OffsetDateTime createdAt;

    @NotNull(message = "Updated at is required")
    private OffsetDateTime updatedAt;

    @Size(min = 1, message = "At least one booking item is required")
    @NotNull(message = "Booking Items  cannot be empty")
    private List<BookingItemRequest> items;

    public Booking toEntity() {
        Booking booking = new Booking();
        booking.setId(id);
        booking.setUserId(userId);
        booking.setShowId(showId);
        booking.setStatus(status);
        booking.setTotalAmount(totalAmount);
        booking.setCurrency(currency);
        booking.setHoldToken(holdToken);
        booking.setIdempotencyKey(idempotencyKey);
        return booking;
    }
}
