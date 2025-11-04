package com.servicenest.batch.writer;

import com.servicenest.batch.dto.ProviderInvoiceData;
import com.servicenest.service.NotificationService;
import com.servicenest.model.User;
import com.servicenest.model.enums.NotificationType;
import com.servicenest.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

public class InvoiceWriter implements ItemWriter<ProviderInvoiceData> {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceWriter.class);

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    private static final String INVOICE_DIRECTORY = "invoices";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public void write(Chunk<? extends ProviderInvoiceData> chunk) throws Exception {
        logger.info("Writing {} invoices to files and sending notifications", chunk.size());

        // Ensure invoice directory exists
        createInvoiceDirectory();

        for (ProviderInvoiceData invoiceData : chunk) {
            try {
                // Generate invoice file
                String invoiceFilePath = generateInvoiceFile(invoiceData);
                
                // Send email notification to provider
                sendInvoiceNotification(invoiceData, invoiceFilePath);
                
                logger.info("Generated invoice {} for provider: {}", 
                    invoiceData.getInvoiceNumber(), invoiceData.getProviderName());
                
            } catch (Exception e) {
                logger.error("Error processing invoice for provider: {}", invoiceData.getProviderName(), e);
                // In a real implementation, you might want to handle this more gracefully
                // or add the failed invoice to a retry queue
            }
        }
    }

    private void createInvoiceDirectory() throws IOException {
        Path invoiceDir = Paths.get(INVOICE_DIRECTORY);
        if (!Files.exists(invoiceDir)) {
            Files.createDirectories(invoiceDir);
            logger.info("Created invoice directory: {}", invoiceDir.toAbsolutePath());
        }
    }

    private String generateInvoiceFile(ProviderInvoiceData invoiceData) throws IOException {
        String fileName = String.format("%s_%s.txt", 
            invoiceData.getInvoiceNumber(), 
            invoiceData.getProviderName().replaceAll("\\s+", "_"));
        
        Path filePath = Paths.get(INVOICE_DIRECTORY, fileName);

        try (FileWriter writer = new FileWriter(filePath.toFile())) {
            // Write invoice header
            writer.write("=".repeat(60) + "\n");
            writer.write("                    SERVICENEST INVOICE\n");
            writer.write("=".repeat(60) + "\n\n");

            // Invoice details
            writer.write(String.format("Invoice Number: %s\n", invoiceData.getInvoiceNumber()));
            writer.write(String.format("Invoice Date: %s\n", invoiceData.getInvoiceDate().format(DATE_FORMATTER)));
            writer.write(String.format("Invoice Period: %02d/%d\n\n", invoiceData.getInvoiceMonth(), invoiceData.getInvoiceYear()));

            // Provider details
            writer.write("BILL TO:\n");
            writer.write("-".repeat(20) + "\n");
            writer.write(String.format("Provider: %s\n", invoiceData.getProviderName()));
            writer.write(String.format("Email: %s\n", invoiceData.getProviderEmail()));
            if (invoiceData.getProviderAddress() != null) {
                writer.write(String.format("Address: %s\n", invoiceData.getProviderAddress()));
            }
            writer.write("\n");

            // Booking details
            writer.write("COMPLETED BOOKINGS:\n");
            writer.write("-".repeat(40) + "\n");
            writer.write(String.format("%-12s %-20s %-12s %-15s %s\n", 
                "Booking ID", "Service", "Date", "Amount", "Customer"));
            writer.write("-".repeat(80) + "\n");

            for (ProviderInvoiceData.BookingDetail booking : invoiceData.getCompletedBookings()) {
                writer.write(String.format("%-12d %-20s %-12s $%-14.2f %s\n",
                    booking.getBookingId(),
                    truncate(booking.getServiceName(), 20),
                    booking.getBookingDate().format(DATE_FORMATTER),
                    booking.getAmount(),
                    truncate(booking.getCustomerName(), 15)));
            }

            writer.write("-".repeat(80) + "\n");

            // Financial summary
            writer.write("\nFINANCIAL SUMMARY:\n");
            writer.write("-".repeat(30) + "\n");
            writer.write(String.format("Total Bookings: %d\n", invoiceData.getTotalBookingsCount()));
            writer.write(String.format("Gross Earnings: $%.2f\n", invoiceData.getTotalEarnings()));
            writer.write(String.format("Platform Fee (5%%): $%.2f\n", invoiceData.getPlatformFee()));
            writer.write(String.format("Net Earnings: $%.2f\n", invoiceData.getNetEarnings()));
            writer.write(String.format("Tax (10%%): $%.2f\n", invoiceData.getTaxAmount()));
            writer.write("-".repeat(30) + "\n");
            writer.write(String.format("FINAL AMOUNT: $%.2f\n", invoiceData.getFinalAmount()));
            writer.write("=".repeat(30) + "\n\n");

            // Footer
            writer.write("Thank you for being a valued ServiceNest provider!\n");
            writer.write("For questions about this invoice, please contact support@servicenest.com\n");
        }

        return filePath.toString();
    }

    private void sendInvoiceNotification(ProviderInvoiceData invoiceData, String invoiceFilePath) {
        try {
            User provider = userRepository.findById(invoiceData.getProviderId()).orElse(null);
            if (provider != null) {
                String title = String.format("Monthly Invoice - %s", invoiceData.getInvoiceNumber());
                String message = String.format(
                    "Your monthly invoice for %02d/%d is ready!\n\n" +
                    "Invoice Summary:\n" +
                    "- Total Bookings: %d\n" +
                    "- Gross Earnings: $%.2f\n" +
                    "- Platform Fee: $%.2f\n" +
                    "- Final Amount: $%.2f\n\n" +
                    "Invoice file: %s\n\n" +
                    "Thank you for your continued partnership with ServiceNest!",
                    invoiceData.getInvoiceMonth(),
                    invoiceData.getInvoiceYear(),
                    invoiceData.getTotalBookingsCount(),
                    invoiceData.getTotalEarnings(),
                    invoiceData.getPlatformFee(),
                    invoiceData.getFinalAmount(),
                    invoiceFilePath
                );

                notificationService.sendNotification(
                    provider, 
                    title, 
                    message, 
                    NotificationType.EMAIL,
                    invoiceData.getInvoiceNumber(),
                    "INVOICE"
                );

                logger.debug("Sent invoice notification to provider: {}", invoiceData.getProviderEmail());
            }
        } catch (Exception e) {
            logger.error("Error sending invoice notification to provider: {}", invoiceData.getProviderEmail(), e);
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength - 3) + "..." : text;
    }
}