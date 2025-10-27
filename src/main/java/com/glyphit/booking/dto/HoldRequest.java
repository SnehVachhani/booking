package com.glyphit.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
public class HoldRequest {
    private Long showId;
    private List<Long> seatIds;
    private Long userId;
    private String idempotencyKey;
    private int ttlSeconds;
    // Getters and setters
}