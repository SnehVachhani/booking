package com.glyphit.booking.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@DiscriminatorValue("booking")
@SQLDelete(sql = "UPDATE booking SET deleted = true, deleted_at = now() WHERE id = ?")
@Where(clause = "deleted = false")
public class Booking extends SoftDeleteBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Show ID is required")
    private Long showId;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Booking status is required")
    private BookingStatus status;

    @Positive(message = "Total amount must be positive")
    private Double totalAmount;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "Hold token is required")
    private String holdToken;

    @NotBlank(message = "Idempotency key is required")
    private String idempotencyKey;


    @Valid
    @NotNull(message = "Booking list cannot be null")
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingItem> items = new ArrayList<>();
}
