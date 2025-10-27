// src/main/java/com/example/payment/dto/ConfirmBookingResponse.java
package com.glyphit.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@AllArgsConstructor
public class ConfirmBookingResponse {
    private boolean success;
    private String message;
    private Double totalAmount;
}
