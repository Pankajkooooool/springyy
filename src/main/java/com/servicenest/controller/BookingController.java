package com.servicenest.controller;

import com.servicenest.dto.booking.BookingRequest;
import com.servicenest.dto.booking.BookingResponse;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Booking Management", description = "Booking management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // Booking Creation and Retrieval
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create booking", description = "Create a new service booking (Customer only)")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        // TODO: Extract customer ID from JWT token
        Long customerId = 1L; // Placeholder
        BookingResponse response = bookingService.createBooking(customerId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get booking by ID", description = "Get booking details by ID")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long bookingId) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        BookingResponse response = bookingService.getBookingById(bookingId, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my bookings", description = "Get current customer's bookings")
    public ResponseEntity<Page<BookingResponse>> getMyBookings(
            @PageableDefault(size = 20) Pageable pageable) {
        // TODO: Extract customer ID from JWT token
        Long customerId = 1L; // Placeholder
        Page<BookingResponse> bookings = bookingService.getCustomerBookings(customerId, pageable);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Get provider bookings", description = "Get current provider's bookings")
    public ResponseEntity<Page<BookingResponse>> getProviderBookings(
            @PageableDefault(size = 20) Pageable pageable) {
        // TODO: Extract provider ID from JWT token
        Long providerId = 1L; // Placeholder
        Page<BookingResponse> bookings = bookingService.getProviderBookings(providerId, pageable);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get bookings by status", description = "Get bookings by status (Admin only)")
    public ResponseEntity<Page<BookingResponse>> getBookingsByStatus(
            @PathVariable BookingStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<BookingResponse> bookings = bookingService.getBookingsByStatus(status, pageable);
        return ResponseEntity.ok(bookings);
    }

    // Booking Status Management
    @PutMapping("/{bookingId}/confirm")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Confirm booking", description = "Confirm a pending booking (Service Provider only)")
    public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Long bookingId) {
        // TODO: Extract provider ID from JWT token
        Long providerId = 1L; // Placeholder
        BookingResponse response = bookingService.confirmBooking(bookingId, providerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{bookingId}/start")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Start booking", description = "Start a confirmed booking (Service Provider only)")
    public ResponseEntity<BookingResponse> startBooking(@PathVariable Long bookingId) {
        // TODO: Extract provider ID from JWT token
        Long providerId = 1L; // Placeholder
        BookingResponse response = bookingService.startBooking(bookingId, providerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{bookingId}/complete")
    @PreAuthorize("hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Complete booking", description = "Complete an in-progress booking (Service Provider only)")
    public ResponseEntity<BookingResponse> completeBooking(
            @PathVariable Long bookingId,
            @RequestParam(required = false) String providerNotes) {
        // TODO: Extract provider ID from JWT token
        Long providerId = 1L; // Placeholder
        BookingResponse response = bookingService.completeBooking(bookingId, providerId, providerNotes);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{bookingId}/cancel")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('SERVICE_PROVIDER')")
    @Operation(summary = "Cancel booking", description = "Cancel a booking")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long bookingId,
            @RequestParam String cancellationReason) {
        // TODO: Extract user ID from JWT token
        Long userId = 1L; // Placeholder
        BookingResponse response = bookingService.cancelBooking(bookingId, userId, cancellationReason);
        return ResponseEntity.ok(response);
    }
}