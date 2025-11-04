package com.servicenest.service;

import com.servicenest.dto.booking.BookingRequest;
import com.servicenest.dto.booking.BookingResponse;
import com.servicenest.dto.provider.ServiceProviderServiceResponse;
import com.servicenest.dto.service.ServiceCategoryResponse;
import com.servicenest.dto.service.ServiceResponse;
import com.servicenest.dto.user.UserResponse;
import com.servicenest.exception.ResourceNotFoundException;
import com.servicenest.model.*;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceProviderServiceRepository serviceProviderServiceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private NotificationService notificationService;

    // Booking Creation and Management
    public BookingResponse createBooking(Long customerId, BookingRequest request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        ServiceProviderService providerService = serviceProviderServiceRepository.findById(request.getServiceProviderServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service provider service not found with id: " + request.getServiceProviderServiceId()));

        // Validate booking time
        validateBookingTime(request.getBookingDateTime(), providerService);

        // Check for conflicts
        validateBookingConflicts(providerService.getServiceProvider().getUserId(), request.getBookingDateTime(), request.getDurationMinutes());

        // Calculate total amount
        BigDecimal totalAmount = calculateBookingAmount(providerService, request.getDurationMinutes());

        Booking booking = new Booking(customer, providerService, request.getBookingDateTime(), 
                request.getServiceAddress(), totalAmount);
        booking.setDurationMinutes(request.getDurationMinutes());
        booking.setCustomerNotes(request.getCustomerNotes());

        booking = bookingRepository.save(booking);

        auditService.logEvent("BOOKING_CREATED", customerId, booking.getId().toString(),
                String.format("Created booking for service: %s, amount: %s", 
                        providerService.getService().getName(), totalAmount));

        // Send notifications
        notificationService.sendBookingConfirmationNotification(customer, booking);
        notificationService.sendNewBookingNotification(providerService.getServiceProvider().getUser(), booking);

        return convertToBookingResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        // Check if user has access to this booking
        if (!booking.getCustomer().getId().equals(userId) && 
            !booking.getServiceProviderService().getServiceProvider().getUserId().equals(userId)) {
            throw new RuntimeException("Access denied to this booking");
        }

        return convertToBookingResponse(booking);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getCustomerBookings(Long customerId, Pageable pageable) {
        return bookingRepository.findByCustomerId(customerId, pageable)
                .map(this::convertToBookingResponse);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getProviderBookings(Long providerId, Pageable pageable) {
        return bookingRepository.findByServiceProviderServiceServiceProviderUserId(providerId, pageable)
                .map(this::convertToBookingResponse);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getBookingsByStatus(BookingStatus status, Pageable pageable) {
        return bookingRepository.findByStatus(status, pageable)
                .map(this::convertToBookingResponse);
    }

    // Booking Status Management
    public BookingResponse confirmBooking(Long bookingId, Long providerId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getServiceProviderService().getServiceProvider().getUserId().equals(providerId)) {
            throw new RuntimeException("Only the assigned service provider can confirm this booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException("Only pending bookings can be confirmed");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        booking = bookingRepository.save(booking);

        auditService.logEvent("BOOKING_CONFIRMED", providerId, booking.getId().toString(),
                "Booking confirmed by service provider");

        // Send status update notification
        notificationService.sendBookingStatusUpdateNotification(
                booking.getCustomer(), booking, "PENDING", "CONFIRMED");

        return convertToBookingResponse(booking);
    }

    public BookingResponse startBooking(Long bookingId, Long providerId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getServiceProviderService().getServiceProvider().getUserId().equals(providerId)) {
            throw new RuntimeException("Only the assigned service provider can start this booking");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Only confirmed bookings can be started");
        }

        booking.setStatus(BookingStatus.IN_PROGRESS);
        booking = bookingRepository.save(booking);

        auditService.logEvent("BOOKING_STARTED", providerId, booking.getId().toString(),
                "Booking started by service provider");

        return convertToBookingResponse(booking);
    }

    public BookingResponse completeBooking(Long bookingId, Long providerId, String providerNotes) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getServiceProviderService().getServiceProvider().getUserId().equals(providerId)) {
            throw new RuntimeException("Only the assigned service provider can complete this booking");
        }

        if (booking.getStatus() != BookingStatus.IN_PROGRESS) {
            throw new RuntimeException("Only in-progress bookings can be completed");
        }

        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompletedAt(LocalDateTime.now());
        booking.setProviderNotes(providerNotes);
        booking = bookingRepository.save(booking);

        // Update provider statistics
        updateProviderStatistics(providerId);

        auditService.logEvent("BOOKING_COMPLETED", providerId, booking.getId().toString(),
                "Booking completed by service provider");

        return convertToBookingResponse(booking);
    }

    public BookingResponse cancelBooking(Long bookingId, Long userId, String cancellationReason) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        // Check if user has permission to cancel
        boolean isCustomer = booking.getCustomer().getId().equals(userId);
        boolean isProvider = booking.getServiceProviderService().getServiceProvider().getUserId().equals(userId);

        if (!isCustomer && !isProvider) {
            throw new RuntimeException("Only the customer or service provider can cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Cannot cancel a completed or already cancelled booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(cancellationReason);
        booking = bookingRepository.save(booking);

        String actor = isCustomer ? "customer" : "service provider";
        auditService.logEvent("BOOKING_CANCELLED", userId, booking.getId().toString(),
                String.format("Booking cancelled by %s. Reason: %s", actor, cancellationReason));

        return convertToBookingResponse(booking);
    }

    // Validation methods
    private void validateBookingTime(LocalDateTime bookingDateTime, ServiceProviderService providerService) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minBookingTime = now.plusHours(providerService.getAdvanceBookingHours());

        if (bookingDateTime.isBefore(minBookingTime)) {
            throw new RuntimeException(String.format("Booking must be at least %d hours in advance", 
                    providerService.getAdvanceBookingHours()));
        }

        if (!providerService.getIsAvailable()) {
            throw new RuntimeException("This service is currently not available");
        }
    }

    private void validateBookingConflicts(Long providerId, LocalDateTime bookingDateTime, Integer durationMinutes) {
        LocalDateTime endTime = bookingDateTime.plusMinutes(durationMinutes != null ? durationMinutes : 60);
        
        List<Booking> conflictingBookings = bookingRepository.findProviderBookingsInDateRange(
                providerId, bookingDateTime, endTime);

        if (!conflictingBookings.isEmpty()) {
            throw new RuntimeException("Service provider is not available at the requested time");
        }
    }

    private BigDecimal calculateBookingAmount(ServiceProviderService providerService, Integer durationMinutes) {
        BigDecimal basePrice = providerService.getPricing();
        
        // Simple calculation - can be enhanced based on pricing unit
        if ("per hour".equals(providerService.getPricingUnit()) && durationMinutes != null) {
            BigDecimal hours = BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, BigDecimal.ROUND_HALF_UP);
            return basePrice.multiply(hours);
        }
        
        return basePrice;
    }

    private void updateProviderStatistics(Long providerId) {
        // This would update the provider's total bookings count
        // Implementation depends on requirements
    }

    // Helper methods
    private BookingResponse convertToBookingResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setBookingDateTime(booking.getBookingDateTime());
        response.setDurationMinutes(booking.getDurationMinutes());
        response.setServiceAddress(booking.getServiceAddress());
        response.setCustomerNotes(booking.getCustomerNotes());
        response.setProviderNotes(booking.getProviderNotes());
        response.setStatus(booking.getStatus());
        response.setTotalAmount(booking.getTotalAmount());
        response.setConfirmedAt(booking.getConfirmedAt());
        response.setCompletedAt(booking.getCompletedAt());
        response.setCancelledAt(booking.getCancelledAt());
        response.setCancellationReason(booking.getCancellationReason());
        response.setCreatedAt(booking.getCreatedAt());
        response.setUpdatedAt(booking.getUpdatedAt());

        // Convert customer info
        if (booking.getCustomer() != null) {
            User customer = booking.getCustomer();
            UserResponse customerResponse = new UserResponse(
                    customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone(),
                    customer.getAddress(), customer.getRole(), customer.getStatus(),
                    customer.getCreatedAt(), customer.getUpdatedAt()
            );
            response.setCustomer(customerResponse);
        }

        // Convert service provider service info
        if (booking.getServiceProviderService() != null) {
            ServiceProviderService sps = booking.getServiceProviderService();
            ServiceProviderServiceResponse spsResponse = new ServiceProviderServiceResponse();
            spsResponse.setId(sps.getId());
            spsResponse.setPricing(sps.getPricing());
            spsResponse.setPricingUnit(sps.getPricingUnit());
            spsResponse.setIsAvailable(sps.getIsAvailable());
            spsResponse.setDescription(sps.getDescription());
            spsResponse.setAdvanceBookingHours(sps.getAdvanceBookingHours());

            // Convert service info
            if (sps.getService() != null) {
                com.servicenest.model.Service service = sps.getService();
                ServiceCategoryResponse categoryResponse = new ServiceCategoryResponse(
                        service.getCategory().getServiceCategoryId(),
                        service.getCategory().getName(),
                        service.getCategory().getDescription(),
                        service.getCategory().getIsActive(),
                        0L,
                        service.getCategory().getCreatedAt(),
                        service.getCategory().getUpdatedAt()
                );

                ServiceResponse serviceResponse = new ServiceResponse(
                        service.getServiceId(),
                        service.getName(),
                        service.getDescription(),
                        categoryResponse,
                        service.getIsActive(),
                        0L,
                        service.getCreatedAt(),
                        service.getUpdatedAt()
                );
                spsResponse.setService(serviceResponse);
            }

            response.setServiceProviderService(spsResponse);
        }

        return response;
    }
}