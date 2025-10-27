package com.glyphit.booking.dto;

import lombok.Data;

@Data
public class ConfirmResponse {
    private boolean success;
    private String message;
    private Double totalAmount;
}