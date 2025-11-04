package com.servicenest.batch;

import com.servicenest.batch.dto.ProviderInvoiceData;
import com.servicenest.batch.processor.InvoiceProcessor;
import com.servicenest.batch.reader.ProviderDataReader;
import com.servicenest.batch.writer.InvoiceWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class MonthlyInvoiceBatchConfig {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Bean
    public ItemReader<ProviderInvoiceData> providerDataReader() {
        return new ProviderDataReader();
    }

    @Bean
    public ItemProcessor<ProviderInvoiceData, ProviderInvoiceData> invoiceProcessor() {
        return new InvoiceProcessor();
    }

    @Bean
    public ItemWriter<ProviderInvoiceData> invoiceWriter() {
        return new InvoiceWriter();
    }

    @Bean
    public Step invoiceGenerationStep() {
        return new StepBuilder("invoiceGenerationStep", jobRepository)
                .<ProviderInvoiceData, ProviderInvoiceData>chunk(10, transactionManager)
                .reader(providerDataReader())
                .processor(invoiceProcessor())
                .writer(invoiceWriter())
                .build();
    }

    @Bean
    public Job monthlyInvoiceJob() {
        return new JobBuilder("monthlyInvoiceJob", jobRepository)
                .start(invoiceGenerationStep())
                .build();
    }
}