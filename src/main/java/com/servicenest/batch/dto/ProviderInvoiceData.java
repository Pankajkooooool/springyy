package com.servicenest.batch.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProviderInvoiceData {
    
    private Long providerId;
    private String providerName;
    private String providerEmail;
    private String providerAddress;
    
    private int invoiceMonth;
    private int invoiceYear;
    private String invoiceNumber;
    private LocalDateTime invoiceDate;
    
    private List<BookingDetail> completedBookings;
    private BigDecimal totalEarnings;
    private BigDecimal platformFee;
    private BigDecimal netEarnings;
    private int totalBookingsCount;
    
    private BigDecimal taxAmount;
    private BigDecimal finalAmount;
    
    // Constructors
    public ProviderInvoiceData() {}

    public ProviderInvoiceData(Long providerId, String providerName, String providerEmail) {
        this.providerId = providerId;
        this.providerName = providerName;
        this.providerEmail = providerEmail;
        this.invoiceDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getProviderEmail() { return providerEmail; }
    public void setProviderEmail(String providerEmail) { this.providerEmail = providerEmail; }

    public String getProviderAddress() { return providerAddress; }
    public void setProviderAddress(String providerAddress) { this.providerAddress = providerAddress; }

    public int getInvoiceMonth() { return invoiceMonth; }
    public void setInvoiceMonth(int invoiceMonth) { this.invoiceMonth = invoiceMonth; }

    public int getInvoiceYear() { return invoiceYear; }
    public void setInvoiceYear(int invoiceYear) { this.invoiceYear = invoiceYear; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public LocalDateTime getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDateTime invoiceDate) { this.invoiceDate = invoiceDate; }

    public List<BookingDetail> getCompletedBookings() { return completedBookings; }
    public void setCompletedBookings(List<BookingDetail> completedBookings) { this.completedBookings = completedBookings; }

    public BigDecimal getTotalEarnings() { return totalEarnings; }
    public void setTotalEarnings(BigDecimal totalEarnings) { this.totalEarnings = totalEarnings; }

    public BigDecimal getPlatformFee() { return platformFee; }
    public void setPlatformFee(BigDecimal platformFee) { this.platformFee = platformFee; }

    public BigDecimal getNetEarnings() { return netEarnings; }
    public void setNetEarnings(BigDecimal netEarnings) { this.netEarnings = netEarnings; }

    public int getTotalBookingsCount() { return totalBookingsCount; }
    public void setTotalBookingsCount(int totalBookingsCount) { this.totalBookingsCount = totalBookingsCount; }

    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }

    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }

    // Inner class for booking details
    public static class BookingDetail {
        private Long bookingId;
        private String serviceName;
        private LocalDateTime bookingDate;
        private BigDecimal amount;
        private String customerName;

        // Constructors
        public BookingDetail() {}

        public BookingDetail(Long bookingId, String serviceName, LocalDateTime bookingDate, 
                           BigDecimal amount, String customerName) {
            this.bookingId = bookingId;
            this.serviceName = serviceName;
            this.bookingDate = bookingDate;
            this.amount = amount;
            this.customerName = customerName;
        }

        // Getters and Setters
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

        public String getServiceName() { return serviceName; }
        public void setServiceName(String serviceName) { this.serviceName = serviceName; }

        public LocalDateTime getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }

        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
    }
}