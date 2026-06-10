package com.project.bookevcharge.Controller;

import com.project.bookevcharge.DTO.BookingDTO;
import com.project.bookevcharge.DTO.BookingResponseDTO;
import com.project.bookevcharge.Entity.Booking;
import com.project.bookevcharge.Entity.User;
import com.project.bookevcharge.Service.BookingService;
import com.project.bookevcharge.Service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
@Slf4j
@Tag(name = "Booking Management", description = "EV charging slot booking endpoints")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new booking")
    public ResponseEntity<BookingResponseDTO> createBooking(@Valid @RequestBody BookingDTO bookingDTO) {
        User currentUser = getCurrentUser();
        Booking booking = bookingService.createBooking(currentUser, bookingDTO);
        BookingResponseDTO response = bookingService.convertToResponseDTO(booking);

        log.info("Booking created for user {}: {}", currentUser.getUsername(), booking.getReferenceNumber());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get booking details by ID")
    public ResponseEntity<BookingResponseDTO> getBooking(@PathVariable Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        BookingResponseDTO response = bookingService.convertToResponseDTO(booking);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reference/{referenceNumber}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get booking by reference number")
    public ResponseEntity<BookingResponseDTO> getBookingByReference(@PathVariable String referenceNumber) {
        Booking booking = bookingService.getBookingByReference(referenceNumber);
        BookingResponseDTO response = bookingService.convertToResponseDTO(booking);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-bookings")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all bookings for the current user (paginated)")
    public ResponseEntity<Page<BookingResponseDTO>> getMyBookings(Pageable pageable) {
        User currentUser = getCurrentUser();
        Page<Booking> bookingsPage = bookingService.getUserBookings(currentUser.getId(), pageable);
        Page<BookingResponseDTO> responsePage = bookingsPage.map(bookingService::convertToResponseDTO);
        return ResponseEntity.ok(responsePage);
    }

    @PutMapping("/{bookingId}/cancel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cancel a booking")
    public ResponseEntity<BookingResponseDTO> cancelBooking(@PathVariable Long bookingId) {
        User currentUser = getCurrentUser();
        Booking booking = bookingService.cancelBooking(bookingId, currentUser);
        BookingResponseDTO response = bookingService.convertToResponseDTO(booking);

        log.info("Booking cancelled: {}", booking.getReferenceNumber());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{bookingId}/confirm")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STATION_OWNER')")
    @Operation(summary = "Confirm a pending booking (Admin/Station Owner only)")
    public ResponseEntity<BookingResponseDTO> confirmBooking(@PathVariable Long bookingId) {
        Booking booking = bookingService.confirmBooking(bookingId);
        BookingResponseDTO response = bookingService.convertToResponseDTO(booking);

        log.info("Booking confirmed: {}", booking.getReferenceNumber());
        return ResponseEntity.ok(response);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.getUserByUsername(username);
    }
}

