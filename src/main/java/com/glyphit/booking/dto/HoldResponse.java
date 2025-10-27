package com.glyphit.booking.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class HoldResponse {
    private boolean success;
    private String holdToken;
    private Long expiresAtEpochMillis;
    private List<Long> failedSeatIds;
    private Double totalAmount;

    public boolean getSuccess() {

        return success;
    }
}