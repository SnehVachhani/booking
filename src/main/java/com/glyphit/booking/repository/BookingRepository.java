// src/main/java/com/glyphit/booking/repository/BookingRepository.java
package com.glyphit.booking.repository;

import com.glyphit.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findById(Long id);
    boolean existsById(Long id);
    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

}
