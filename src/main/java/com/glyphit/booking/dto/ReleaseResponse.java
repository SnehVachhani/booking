package com.glyphit.booking.dto;

import lombok.Data;

@Data
public class ReleaseResponse {
    private boolean success;
    private String message;
    private Double totalAmount;
}