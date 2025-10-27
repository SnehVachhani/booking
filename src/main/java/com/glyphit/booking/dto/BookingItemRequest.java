package com.glyphit.booking.dto;
// src/main/java/com/glyphit/booking/dto/BookingItemRequest.java

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingItemRequest {
    @NotNull(message = "Seat ID is required")
    private Long seatId;

    @NotBlank(message = "Seat number is required")
    private String seatNumber;

    @Positive(message = "Price must be positive")
    private BigDecimal price;

    @NotBlank(message = "Item status is required")
    private String status;
}
