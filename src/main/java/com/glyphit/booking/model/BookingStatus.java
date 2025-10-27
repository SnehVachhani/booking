package com.glyphit.booking.model;


import org.antlr.v4.runtime.misc.NotNull;

public enum BookingStatus {
    @NotNull
    PENDING,
    CONFIRMED,
    CANCELLED,
}
