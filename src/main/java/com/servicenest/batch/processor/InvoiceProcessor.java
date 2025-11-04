package com.servicenest.batch.processor;

import com.servicenest.batch.dto.ProviderInvoiceData;
import com.servicenest.model.Booking;
import com.servicenest.model.Payment;
import com.servicenest.model.enums.BookingStatus;
import com.servicenest.model.enums.PaymentStatus;
import com.servicenest.repository.BookingRepository;
import com.servicenest.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InvoiceProcessor implements ItemProcessor<ProviderInvoiceData, ProviderInvoiceData> {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceProcessor.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // Platform fee percentage (5%)
    private static final BigDecimal PLATFORM_FEE_RATE = BigDecimal.valueOf(0.05);
    
    // Tax rate (10% - this would be configurable in real implementation)
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.10);

    @Override
    public ProviderInvoiceData process(ProviderInvoiceData invoiceData) throws Exception {
        logger.debug("Processing invoice for provider: {} ({})", 
            invoiceData.getProviderName(), invoiceData.getInvoiceNumber());

        // Calculate date range for the invoice month
        LocalDateTime startDate = LocalDateTime.of(invoiceData.getInvoiceYear(), invoiceData.getInvoiceMonth(), 1, 0, 0);
        LocalDateTime endDate = startDate.plusMonths(1).minusSeconds(1);

        // Get completed bookings for the provider in the invoice period
        List<ProviderInvoiceData.BookingDetail> bookingDetails = getCompletedBookings(
            invoiceData.getProviderId(), startDate, endDate);

        if (bookingDetails.isEmpty()) {
            logger.debug("No completed bookings found for provider: {} in period {}-{}", 
                invoiceData.getProviderName(), invoiceData.getInvoiceMonth(), invoiceData.getInvoiceYear());
            return null; // Skip providers with no bookings
        }

        // Set booking details
        invoiceData.setCompletedBookings(bookingDetails);
        invoiceData.setTotalBookingsCount(bookingDetails.size());

        // Calculate total earnings
        BigDecimal totalEarnings = bookingDetails.stream()
            .map(ProviderInvoiceData.BookingDetail::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        invoiceData.setTotalEarnings(totalEarnings);

        // Calculate platform fee
        BigDecimal platformFee = totalEarnings.multiply(PLATFORM_FEE_RATE)
            .setScale(2, RoundingMode.HALF_UP);
        invoiceData.setPlatformFee(platformFee);

        // Calculate net earnings (after platform fee)
        BigDecimal netEarnings = totalEarnings.subtract(platformFee);
        invoiceData.setNetEarnings(netEarnings);

        // Calculate tax (on net earnings)
        BigDecimal taxAmount = netEarnings.multiply(TAX_RATE)
            .setScale(2, RoundingMode.HALF_UP);
        invoiceData.setTaxAmount(taxAmount);

        // Calculate final amount (net earnings - tax)
        BigDecimal finalAmount = netEarnings.subtract(taxAmount);
        invoiceData.setFinalAmount(finalAmount);

        logger.info("Processed invoice for provider: {} - Total: {}, Platform Fee: {}, Tax: {}, Final: {}", 
            invoiceData.getProviderName(), totalEarnings, platformFee, taxAmount, finalAmount);

        return invoiceData;
    }

    private List<ProviderInvoiceData.BookingDetail> getCompletedBookings(Long providerId, 
                                                                        LocalDateTime startDate, 
                                                                        LocalDateTime endDate) {
        List<ProviderInvoiceData.BookingDetail> bookingDetails = new ArrayList<>();

        // Get completed bookings for the provider in the date range
        Pageable pageable = PageRequest.of(0, 1000); // Adjust size as needed
        Page<Booking> completedBookings = bookingRepository
            .findByServiceProviderServiceServiceProviderUserIdAndStatus(providerId, BookingStatus.COMPLETED, pageable);

        for (Booking booking : completedBookings) {
            // Check if booking was completed in the invoice period
            if (booking.getCompletedAt() != null && 
                booking.getCompletedAt().isAfter(startDate) && 
                booking.getCompletedAt().isBefore(endDate)) {

                // Get payment for this booking
                Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
                
                if (payment != null && payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                    ProviderInvoiceData.BookingDetail detail = new ProviderInvoiceData.BookingDetail(
                        booking.getId(),
                        booking.getServiceProviderService().getService().getName(),
                        booking.getCompletedAt(),
                        payment.getAmount(),
                        booking.getCustomer().getName()
                    );
                    bookingDetails.add(detail);
                }
            }
        }

        return bookingDetails;
    }
}