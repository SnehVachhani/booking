package com.glyphit.booking.service;

import com.glyphit.booking.client.InventoryClient;
import com.glyphit.booking.dto.*;
import com.glyphit.booking.exception.ResourceNotFoundException;
import com.glyphit.booking.model.*;
import com.glyphit.booking.repository.BookingRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * BookingService: orchestrates creating a booking by requesting inventory holds,
 * persisting booking and items, and later confirming or releasing seats.
 */
@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);
    private final BookingRepository bookingRepository;
    private final InventoryClient inventoryClient;

    public BookingService(BookingRepository bookingRepository, InventoryClient inventoryClient) {
        this.bookingRepository = bookingRepository;
        this.inventoryClient = inventoryClient;
    }

    /**
     * Create a booking request:
     * 1) Check idempotency
     * 2) Verify seat availability with Inventory
     * 3) Request Inventory to place a hold
     * 4) Persist booking and items (status PENDING)
     *
     * Returns persisted Booking entity.
     */
    @Transactional
    public Booking createBooking(BookingRequest req) {
        logger.info("Creating booking for userId={}, showId={}", req.getUserId(), req.getShowId());

        if (req == null) {
            logger.error("BookingRequest is null");
            throw new IllegalArgumentException("BookingRequest required");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            logger.error("No items provided in BookingRequest");
            throw new IllegalArgumentException("At least one seat is required");
        }

        // 1. idempotency: if client supplied idempotencyKey, return existing booking
        String idem = req.getIdempotencyKey();
        if (StringUtils.hasText(idem)) {
            Optional<Booking> existing = bookingRepository.findByIdempotencyKey(idem);
            if (existing.isPresent()) {
                logger.info("Returning existing booking for idempotencyKey={}", idem);
                return existing.get();
            }
        }

        Long showId = req.getShowId();
        List<Long> seatIds = req.getItems().stream().map(BookingItemRequest::getSeatId).collect(Collectors.toList());
        Long userId = req.getUserId();

        // 2. check availability
        logger.info("Checking availability for showId={}, seatIds={}", showId, seatIds);
        AvailabilityResponse avail = inventoryClient.checkAvailability(new AvailabilityRequest(showId, seatIds));
        if (avail == null || !avail.getAvailable()) {
            List<Long> failed = avail == null ? Collections.emptyList() : avail.getUnavailableSeatIds();
            logger.error("Seats not available for showId={}, getUnavailableSeatIds={}", showId, failed);
            throw new IllegalStateException("Requested seats not available: " + failed);
        }

        if (avail.getTotalAmount()!=null  && !req.getTotalAmount().equals(avail.getTotalAmount())) {
            logger.error("Sum not matching with seats sum for showId={}, given Sum={},db Sum={}", showId,req.getTotalAmount(),avail.getTotalAmount());
            throw new IllegalStateException("Sum not matching with seats sum");
        }

        // 3. place hold (ttl seconds default 300s)
        logger.info("Holding seats for showId={}, seatIds={}", showId, seatIds);
        HoldResponse holdResp = inventoryClient.holdSeats(new HoldRequest(showId, seatIds, userId, idem, 300));
        if (holdResp == null || !holdResp.getSuccess()) {
            List<Long> failed = holdResp == null ? Collections.emptyList() : holdResp.getFailedSeatIds();
            logger.error("Failed to hold seats for showId={}, getFailedSeatIds={}", showId, failed);
            throw new IllegalStateException("Failed to hold seats: " + failed);
        }

        String getHoldToken = holdResp.getHoldToken();
        logger.info("Hold successful. getHoldToken={}, expiresAt={}", getHoldToken, holdResp.getExpiresAtEpochMillis());

        // 4. persist booking + booking items
        Booking booking = req.toEntity(); // using your toEntity() - ensure it sets fields correctly
        booking.setStatus(BookingStatus.PENDING);
        booking.setHoldToken(getHoldToken);
        booking.setIdempotencyKey(idem);
        booking.setCreatedAt(Instant.now());
        booking.setUpdatedAt(Instant.now());

        // map booking items
        List<BookingItem> items = req.getItems().stream()
                .map(this::mapItemRequestToEntity)
                .collect(Collectors.toList());

        // attach items to booking properly
        items.forEach(item -> {
            item.setBooking(booking);
        });
        booking.setItems(items);

        Booking saved = bookingRepository.save(booking);
        logger.info("Booking created successfully. BookingId={}", saved.getId());
        return saved;
    }

    private BookingItem mapItemRequestToEntity(BookingItemRequest r) {
        BookingItem item = new BookingItem();
        item.setSeatId(r.getSeatId());
        item.setSeatNumber(r.getSeatNumber());
        item.setPrice(r.getPrice());
        item.setStatus("PENDING");
        return item;
    }

    /**
     * Called after payment succeeds (or as part of the saga) to confirm seats and finalize booking.
     */
    @Transactional
    public Booking confirmBooking(Long bookingId) {
        logger.info("Confirming bookingId={}", bookingId);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        if (BookingStatus.CONFIRMED.equals(booking.getStatus())) {
            logger.info("BookingId={} already confirmed. Returning existing booking", bookingId);
            return booking; // idempotent: already confirmed
        }

        // call inventory to confirm hold -> booked (pass getHoldToken)
        String getHoldToken = booking.getHoldToken();
        List<Long> seatIds = booking.getItems().stream().map(BookingItem::getSeatId).collect(Collectors.toList());
        ConfirmRequest req = new ConfirmRequest(getHoldToken, booking.getShowId(), seatIds);
        logger.info("Confirming hold for bookingId={}, getHoldToken={}", bookingId, getHoldToken);
        BasicResponse resp = inventoryClient.confirmSeats(req);
        if (resp == null || !resp.getSuccess()) {
            logger.error("Inventory confirm failed for bookingId={}. getMessage: {}", bookingId, resp == null ? "null" : resp.getMessage());
            throw new IllegalStateException("Inventory confirm failed: " + (resp == null ? "null" : resp.getMessage()));
        }
        if (resp.getTotalAmount()!=null  && !booking.getTotalAmount().equals(resp.getTotalAmount())) {
            logger.error("Sum not matching with seats sum for showId={}, given Sum={},db Sum={}", booking.getShowId(),booking.getTotalAmount(),resp.getTotalAmount());
            throw new IllegalStateException("Sum not matching with seats sum");
        }
        // update booking status
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setUpdatedAt(Instant.now());
        booking.getItems().forEach(it -> it.setStatus("BOOKED"));
        Booking updated = bookingRepository.save(booking);
        logger.info("BookingId={} confirmed successfully", bookingId);
        return updated;
    }


    @Transactional
    public ConfirmBookingResponse confirmBookingInternal(Long bookingId) {
        logger.info("Confirming bookingId={}", bookingId);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        if (BookingStatus.CONFIRMED.equals(booking.getStatus())) {
            logger.info("BookingId={} already confirmed. Returning existing booking", bookingId);
            return new ConfirmBookingResponse(true, "Already Confirmed",0D); // idempotent: already confirmed
        }

        // call inventory to confirm hold -> booked (pass getHoldToken)
        String getHoldToken = booking.getHoldToken();
        List<Long> seatIds = booking.getItems().stream().map(BookingItem::getSeatId).collect(Collectors.toList());
        ConfirmRequest req = new ConfirmRequest(getHoldToken, booking.getShowId(), seatIds);
        logger.info("Confirming hold for bookingId={}, getHoldToken={}", bookingId, getHoldToken);
        BasicResponse resp = inventoryClient.confirmSeats(req);
        if (resp == null || !resp.getSuccess()) {
            logger.error("Inventory confirm failed for bookingId={}. getMessage: {}", bookingId, resp == null ? "null" : resp.getMessage());
            throw new IllegalStateException("Inventory confirm failed: " + (resp == null ? "null" : resp.getMessage()));
        }
        if (resp.getTotalAmount()!=null  && !booking.getTotalAmount().equals(resp.getTotalAmount())) {
            logger.error("Sum not matching with seats sum for showId={}, given Sum={},db Sum={}", booking.getShowId(),booking.getTotalAmount(),resp.getTotalAmount());
            throw new IllegalStateException("Sum not matching with seats sum");
        }
        // update booking status
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setUpdatedAt(Instant.now());
        booking.getItems().forEach(it -> it.setStatus("BOOKED"));
        Booking updated = bookingRepository.save(booking);
        logger.info("BookingId={} confirmed successfully", bookingId);
        return new ConfirmBookingResponse(true, "Confirmed",resp.getTotalAmount());

    }

    /**
     * Cancel booking - release seats if hold exists or if not yet confirmed.
     */
    @Transactional
    public Booking cancelBooking(Long bookingId) {
        logger.info("Cancelling bookingId={}", bookingId);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        if (BookingStatus.CONFIRMED.name().equals(booking.getStatus())) {
            logger.error("Cannot cancel confirmed bookingId={}", bookingId);
            throw new IllegalStateException("Cannot cancel already confirmed booking");
        }

        String getHoldToken = booking.getHoldToken();
        List<Long> seatIds = booking.getItems().stream()
                .map(BookingItem::getSeatId)
                .collect(Collectors.toList());

        try {
            // Attempt to release seats via inventory service
            BasicResponse releaseResp = inventoryClient.releaseSeats(
                    new ReleaseRequest(getHoldToken, booking.getShowId(), seatIds)
            );
            if (releaseResp.getTotalAmount()!=null  && !booking.getTotalAmount().equals(releaseResp.getTotalAmount())) {
                logger.error("Sum not matching with seats sum for showId={}, given Sum={},db Sum={}", booking.getShowId(),booking.getTotalAmount(),releaseResp.getTotalAmount());
                throw new IllegalStateException("Sum not matching with seats sum");
            }
            if (!releaseResp.getSuccess()) {
                List<Long> failedSeats = releaseResp.getSeatIds();
                logger.error("Failed to release seats for bookingId={}, failedSeats={}", bookingId, failedSeats);

                // Mark failed seats in booking items
                for (BookingItem item : booking.getItems()) {
                    if (failedSeats.contains(item.getSeatId())) {
                        item.setStatus("RELEASE_FAILED");
                    } else {
                        item.setStatus("CANCELLED");
                    }
                }
            } else {
                // All seats were successfully released
                booking.getItems().forEach(item -> item.setStatus("CANCELLED"));
            }
        } catch (Exception e) {
            logger.warn("Failed to release hold for bookingId={}. Error: {}", bookingId, e.getMessage());
            // Mark all items as failed if the call to inventory failed
            booking.getItems().forEach(item -> item.setStatus("RELEASE_FAILED"));
        }

        // Mark booking as cancelled regardless of release outcome
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(Instant.now());
        Booking updated = bookingRepository.save(booking);
        logger.info("BookingId={} cancelled successfully", bookingId);
        return updated;
    }




    /* helper fetchers */

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Transactional
    public Booking updateBooking(Booking update) {
        if (update.getId() == null) {
            logger.error("Booking ID is null in update request");
            throw new IllegalArgumentException("id required");
        }
        Booking existing = bookingRepository.findById(update.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + update.getId()));
        // apply allowed updates - keep business invariants
        existing.setTotalAmount(update.getTotalAmount());
        existing.setCurrency(update.getCurrency());
        existing.setUpdatedAt(Instant.now());
        logger.info("BookingId={} updated successfully", update.getId());
        return bookingRepository.save(existing);
    }

    @Transactional
    public void deleteBooking(Long id) {
        logger.info("Deleting bookingId={}", id);
        Booking b = getBookingById(id);

        // Optionally release seats if booking is not confirmed
        if (!BookingStatus.CONFIRMED.name().equals(b.getStatus())) {
            try {
                BasicResponse releaseResp = inventoryClient.releaseSeats(
                        new ReleaseRequest(b.getHoldToken(), b.getShowId(),
                                b.getItems().stream().map(BookingItem::getSeatId).collect(Collectors.toList()))
                );

                if (!releaseResp.getSuccess()) {
                    List<Long> failedSeats = releaseResp.getSeatIds();
                    logger.error("Failed to release seats for deleted bookingId={}, failedSeats={}", id, failedSeats);
                }
            } catch (Exception ignored) {
                logger.warn("Failed to release seats for deleted bookingId={}", id);
            }
        }

        bookingRepository.delete(b);
        logger.info("BookingId={} deleted successfully", id);
    }
}
