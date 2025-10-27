package com.glyphit.booking.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "booking_items")
public class BookingItem extends SoftDeleteBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Seat ID is required")
    private Long seatId;

    @NotBlank(message = "Seat number is required")
    private String seatNumber;

    @Positive(message = "Price must be positive")
    private BigDecimal price;

    @NotBlank(message = "Item status is required")
    private String status;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;
}
