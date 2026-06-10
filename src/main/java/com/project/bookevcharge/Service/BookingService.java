package com.project.bookevcharge.Service;

import com.project.bookevcharge.DTO.BookingDTO;
import com.project.bookevcharge.DTO.BookingResponseDTO;
import com.project.bookevcharge.Entity.Booking;
import com.project.bookevcharge.Entity.ChargingSlot;
import com.project.bookevcharge.Entity.Station;
import com.project.bookevcharge.Entity.User;
import com.project.bookevcharge.Exception.BookingConflictException;
import com.project.bookevcharge.Exception.ResourceNotFoundException;
import com.project.bookevcharge.Exception.ValidationException;
import com.project.bookevcharge.Repository.BookingRepository;
import com.project.bookevcharge.Repository.ChargingSlotRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ChargingSlotRepository chargingSlotRepository;

    @Autowired
    private StationService stationService;

    /**
     * Create a new booking after validating time slot availability.
     */
    @Transactional
    public Booking createBooking(User user, BookingDTO bookingDTO) {
        // 1. Validate charging slot exists
        ChargingSlot slot = chargingSlotRepository.findById(bookingDTO.getChargingSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging slot not found with ID: " + bookingDTO.getChargingSlotId()));

        // 2. Validate slot is available
        if (slot.getStatus() != ChargingSlot.SlotStatus.AVAILABLE) {
            throw new ValidationException("Charging slot is not available. Current status: " + slot.getStatus());
        }

        // 3. Validate time range
        if (bookingDTO.getStartTime().isAfter(bookingDTO.getEndTime())) {
            throw new ValidationException("Start time must be before end time");
        }
        if (bookingDTO.getStartTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book in the past");
        }

        // 4. Check for time conflicts with existing bookings on the same slot
        List<Booking> existingBookings = bookingRepository.findByChargingSlotId(slot.getId());
        for (Booking existing : existingBookings) {
            if (existing.getStatus() == Booking.BookingStatus.CANCELLED
                    || existing.getStatus() == Booking.BookingStatus.COMPLETED
                    || existing.getStatus() == Booking.BookingStatus.NO_SHOW) {
                continue; // Skip cancelled/completed bookings
            }
            boolean overlaps = bookingDTO.getStartTime().isBefore(existing.getEndTime())
                    && bookingDTO.getEndTime().isAfter(existing.getStartTime());
            if (overlaps) {
                throw new BookingConflictException(
                        "Time slot conflict: an existing booking occupies " +
                                existing.getStartTime() + " to " + existing.getEndTime());
            }
        }

        // 5. Calculate cost
        Duration duration = Duration.between(bookingDTO.getStartTime(), bookingDTO.getEndTime());
        double hours = duration.toMinutes() / 60.0;
        Station station = slot.getStation();
        double totalCost = hours * (station.getPricePerHour() != null ? station.getPricePerHour() : 0.0);
        totalCost = Math.round(totalCost * 100.0) / 100.0;

        // 6. Generate reference number
        String referenceNumber = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 7. Create booking
        Booking booking = Booking.builder()
                .user(user)
                .chargingSlot(slot)
                .referenceNumber(referenceNumber)
                .startTime(bookingDTO.getStartTime())
                .endTime(bookingDTO.getEndTime())
                .status(Booking.BookingStatus.PENDING)
                .totalCost(totalCost)
                .isNotifyEnabled(bookingDTO.getIsNotifyEnabled() != null ? bookingDTO.getIsNotifyEnabled() : false)
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created: {} for user: {}", referenceNumber, user.getUsername());

        // 8. Update available slots count
        int currentAvailable = station.getAvailableSlots() != null ? station.getAvailableSlots() : 0;
        if (currentAvailable > 0) {
            stationService.updateAvailableSlots(station.getId(), currentAvailable - 1);
        }

        return savedBooking;
    }

    /**
     * Get booking by ID.
     */
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
    }

    /**
     * Get booking by reference number.
     */
    public Booking getBookingByReference(String referenceNumber) {
        return bookingRepository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with reference: " + referenceNumber));
    }

    /**
     * Get all bookings for a user (paginated).
     */
    public Page<Booking> getUserBookings(Long userId, Pageable pageable) {
        return bookingRepository.findByUserId(userId, pageable);
    }

    /**
     * Cancel a booking. Only PENDING or CONFIRMED bookings can be cancelled.
     */
    @Transactional
    public Booking cancelBooking(Long bookingId, User user) {
        Booking booking = getBookingById(bookingId);

        // Ensure the user owns this booking
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new ValidationException("You can only cancel your own bookings");
        }

        // Validate status allows cancellation
        if (booking.getStatus() != Booking.BookingStatus.PENDING
                && booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new ValidationException(
                    "Cannot cancel a booking with status: " + booking.getStatus());
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        Booking savedBooking = bookingRepository.save(booking);

        // Restore available slot count
        Station station = booking.getChargingSlot().getStation();
        int currentAvailable = station.getAvailableSlots() != null ? station.getAvailableSlots() : 0;
        stationService.updateAvailableSlots(station.getId(), currentAvailable + 1);

        log.info("Booking cancelled: {}", booking.getReferenceNumber());
        return savedBooking;
    }

    /**
     * Confirm a pending booking.
     */
    @Transactional
    public Booking confirmBooking(Long bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new ValidationException("Only PENDING bookings can be confirmed");
        }
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    /**
     * Convert Booking entity to BookingResponseDTO.
     */
    public BookingResponseDTO convertToResponseDTO(Booking booking) {
        return BookingResponseDTO.builder()
                .id(booking.getId())
                .referenceNumber(booking.getReferenceNumber())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .status(booking.getStatus().name())
                .totalCost(booking.getTotalCost())
                .stationName(booking.getChargingSlot().getStation().getName())
                .slotNumber(booking.getChargingSlot().getSlotNumber())
                .connectorType(booking.getChargingSlot().getConnector() != null
                        ? booking.getChargingSlot().getConnector().getConnectorType() : null)
                .isNotifyEnabled(booking.getIsNotifyEnabled())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}

