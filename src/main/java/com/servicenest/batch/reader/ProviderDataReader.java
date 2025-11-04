package com.servicenest.batch.reader;

import com.servicenest.batch.dto.ProviderInvoiceData;
import com.servicenest.model.ServiceProvider;
import com.servicenest.model.enums.ProviderStatus;
import com.servicenest.repository.ServiceProviderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Iterator;

public class ProviderDataReader implements ItemReader<ProviderInvoiceData> {

    private static final Logger logger = LoggerFactory.getLogger(ProviderDataReader.class);

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    private Iterator<ServiceProvider> providerIterator;
    private boolean initialized = false;

    @Override
    public ProviderInvoiceData read() throws Exception {
        if (!initialized) {
            initialize();
        }

        if (providerIterator != null && providerIterator.hasNext()) {
            ServiceProvider provider = providerIterator.next();
            return createInvoiceData(provider);
        }

        return null; // End of data
    }

    private void initialize() {
        logger.info("Initializing provider data reader for monthly invoice generation");
        
        // Get all approved providers
        Pageable pageable = PageRequest.of(0, 1000); // Adjust size as needed
        Page<ServiceProvider> providers = serviceProviderRepository.findByProviderStatus(ProviderStatus.APPROVED, pageable);
        
        this.providerIterator = providers.iterator();
        this.initialized = true;
        
        logger.info("Found {} approved providers for invoice generation", providers.getTotalElements());
    }

    private ProviderInvoiceData createInvoiceData(ServiceProvider provider) {
        ProviderInvoiceData invoiceData = new ProviderInvoiceData(
            provider.getUserId(),
            provider.getName(),
            provider.getUser().getEmail()
        );

        // Set invoice period (previous month)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime previousMonth = now.minusMonths(1);
        
        invoiceData.setInvoiceMonth(previousMonth.getMonthValue());
        invoiceData.setInvoiceYear(previousMonth.getYear());
        invoiceData.setProviderAddress(provider.getUser().getAddress());
        
        // Generate invoice number
        String invoiceNumber = String.format("INV-%04d%02d-%06d", 
            invoiceData.getInvoiceYear(), 
            invoiceData.getInvoiceMonth(), 
            provider.getUserId());
        invoiceData.setInvoiceNumber(invoiceNumber);

        logger.debug("Created invoice data for provider: {} ({})", provider.getName(), invoiceNumber);
        
        return invoiceData;
    }
}