package com.glyphit.booking.dto;

// src/main/java/com/glyphit/booking/dto/ConfirmRequest.java

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@AllArgsConstructor
@Getter
@Setter
public class ConfirmRequest {
    @NotNull(message = "Hold token is required")
    private String holdToken;

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotNull(message = "Seat IDs are required")
    private List<Long> seatIds;
}
