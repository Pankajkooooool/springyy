package com.servicenest.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class BatchJobService {

    private static final Logger logger = LoggerFactory.getLogger(BatchJobService.class);

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job monthlyInvoiceJob;

    @Autowired
    private AuditService auditService;

    // Run monthly invoice job on the 1st of each month at 2 AM
    @Scheduled(cron = "0 0 2 1 * *")
    public void runMonthlyInvoiceJob() {
        logger.info("Starting scheduled monthly invoice job");
        
        try {
            JobExecution jobExecution = runInvoiceJob();
            
            if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
                logger.info("Monthly invoice job completed successfully");
                auditService.logEvent("BATCH_JOB_COMPLETED", null, "MONTHLY_INVOICE", 
                    "Monthly invoice job completed successfully");
            } else {
                logger.error("Monthly invoice job failed with status: {}", jobExecution.getStatus());
                auditService.logEvent("BATCH_JOB_FAILED", null, "MONTHLY_INVOICE", 
                    "Monthly invoice job failed with status: " + jobExecution.getStatus());
            }
            
        } catch (Exception e) {
            logger.error("Error running monthly invoice job", e);
            auditService.logEvent("BATCH_JOB_ERROR", null, "MONTHLY_INVOICE", 
                "Monthly invoice job error: " + e.getMessage());
        }
    }

    // Manual trigger for admin use
    public JobExecution runInvoiceJobManually(Long adminId) throws JobExecutionException {
        logger.info("Manually triggering monthly invoice job by admin: {}", adminId);
        
        auditService.logEvent("BATCH_JOB_MANUAL_TRIGGER", adminId, "MONTHLY_INVOICE", 
            "Monthly invoice job manually triggered");
        
        return runInvoiceJob();
    }

    private JobExecution runInvoiceJob() throws JobExecutionException {
        JobParameters jobParameters = new JobParametersBuilder()
            .addLocalDateTime("startTime", LocalDateTime.now())
            .addString("jobType", "MONTHLY_INVOICE")
            .toJobParameters();

        try {
            return jobLauncher.run(monthlyInvoiceJob, jobParameters);
        } catch (JobExecutionAlreadyRunningException | JobRestartException | 
                 JobInstanceAlreadyCompleteException | JobParametersInvalidException e) {
            throw new JobExecutionException("Failed to run monthly invoice job", e);
        }
    }

    // Get job execution status
    public JobExecutionStatus getJobExecutionStatus(Long executionId) {
        // In a real implementation, you would query the job repository
        // For now, return a placeholder status
        JobExecutionStatus status = new JobExecutionStatus();
        status.executionId = executionId;
        status.status = "COMPLETED";
        status.startTime = LocalDateTime.now().minusHours(1);
        status.endTime = LocalDateTime.now();
        status.exitCode = "COMPLETED";
        status.exitMessage = "Job completed successfully";
        
        return status;
    }

    // Get job execution history
    public JobExecutionHistory getJobExecutionHistory(String jobName, int limit) {
        JobExecutionHistory history = new JobExecutionHistory();
        history.jobName = jobName;
        history.totalExecutions = 5L; // Placeholder
        
        // Placeholder execution records
        history.executions = java.util.List.of(
            createExecutionRecord(1L, "COMPLETED", LocalDateTime.now().minusDays(30)),
            createExecutionRecord(2L, "COMPLETED", LocalDateTime.now().minusDays(60)),
            createExecutionRecord(3L, "FAILED", LocalDateTime.now().minusDays(90)),
            createExecutionRecord(4L, "COMPLETED", LocalDateTime.now().minusDays(120)),
            createExecutionRecord(5L, "COMPLETED", LocalDateTime.now().minusDays(150))
        );
        
        return history;
    }

    private JobExecutionRecord createExecutionRecord(Long id, String status, LocalDateTime startTime) {
        JobExecutionRecord record = new JobExecutionRecord();
        record.executionId = id;
        record.status = status;
        record.startTime = startTime;
        record.endTime = startTime.plusHours(1);
        record.duration = 3600L; // 1 hour in seconds
        
        if ("COMPLETED".equals(status)) {
            record.itemsProcessed = 150L;
            record.itemsSkipped = 5L;
            record.itemsFailed = 0L;
        } else {
            record.itemsProcessed = 75L;
            record.itemsSkipped = 2L;
            record.itemsFailed = 10L;
        }
        
        return record;
    }

    // Inner classes for job status and history
    public static class JobExecutionStatus {
        public Long executionId;
        public String status;
        public LocalDateTime startTime;
        public LocalDateTime endTime;
        public String exitCode;
        public String exitMessage;
        public Long itemsRead;
        public Long itemsProcessed;
        public Long itemsWritten;
        public Long itemsSkipped;
        public Long itemsFailed;
    }

    public static class JobExecutionHistory {
        public String jobName;
        public Long totalExecutions;
        public java.util.List<JobExecutionRecord> executions;
    }

    public static class JobExecutionRecord {
        public Long executionId;
        public String status;
        public LocalDateTime startTime;
        public LocalDateTime endTime;
        public Long duration; // in seconds
        public Long itemsProcessed;
        public Long itemsSkipped;
        public Long itemsFailed;
    }

    // Custom exception for job execution errors
    public static class JobExecutionException extends Exception {
        public JobExecutionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}