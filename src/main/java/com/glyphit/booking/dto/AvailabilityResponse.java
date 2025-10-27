package com.glyphit.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class AvailabilityResponse{
    boolean available;
    List<Long> unavailableSeatIds;
    Double totalAmount;

    public boolean getAvailable() {
        return available;
    }
}

//    public void AvailabilityRequest(Long showId, List<Long> seatIds) {}
//    public void AvailabilityResponse(boolean available, List<Long> unavailableSeatIds) {}
//
//    public void HoldRequest(Long showId, List<Long> seatIds, Long userId, String idempotencyKey, Integer ttlSeconds) {}
//    public void HoldResponse(boolean success, String holdToken, Long expiresAtEpochMillis, List<Long> failedSeatIds) {}
//
//    public void ConfirmRequest(String holdToken, Long showId, List<Long> seatIds) {}
//    public void ReleaseRequest(String holdToken, Long showId, List<Long> seatIds) {}
//    public void BasicResponse(boolean success, String message) {}
