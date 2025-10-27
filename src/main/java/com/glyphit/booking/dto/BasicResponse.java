package com.glyphit.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
public class BasicResponse {
    private boolean success;
    private String message;
    private List<Long> seatIds;
    private Double totalAmount;

    public boolean getSuccess() {
        return  success;
    }
}