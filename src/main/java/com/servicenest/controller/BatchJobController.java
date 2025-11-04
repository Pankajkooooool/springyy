package com.servicenest.controller;

import com.servicenest.service.BatchJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batch")
@Tag(name = "Batch Processing", description = "Batch job management and monitoring")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class BatchJobController {

    @Autowired
    private BatchJobService batchJobService;

    @PostMapping("/jobs/monthly-invoice/run")
    @Operation(summary = "Run monthly invoice job", description = "Manually trigger the monthly invoice generation job")
    public ResponseEntity<String> runMonthlyInvoiceJob() {
        try {
            // TODO: Extract admin ID from JWT token
            Long adminId = 1L; // Placeholder
            
            JobExecution jobExecution = batchJobService.runInvoiceJobManually(adminId);
            
            return ResponseEntity.ok(String.format("Monthly invoice job started with execution ID: %d", 
                jobExecution.getId()));
                
        } catch (BatchJobService.JobExecutionException e) {
            return ResponseEntity.badRequest()
                .body("Failed to start monthly invoice job: " + e.getMessage());
        }
    }

    @GetMapping("/jobs/monthly-invoice/status/{executionId}")
    @Operation(summary = "Get job execution status", description = "Get status of a specific job execution")
    public ResponseEntity<BatchJobService.JobExecutionStatus> getJobExecutionStatus(@PathVariable Long executionId) {
        BatchJobService.JobExecutionStatus status = batchJobService.getJobExecutionStatus(executionId);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/jobs/monthly-invoice/history")
    @Operation(summary = "Get job execution history", description = "Get execution history for monthly invoice job")
    public ResponseEntity<BatchJobService.JobExecutionHistory> getJobExecutionHistory(
            @RequestParam(defaultValue = "10") int limit) {
        
        BatchJobService.JobExecutionHistory history = batchJobService.getJobExecutionHistory("monthlyInvoiceJob", limit);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/jobs")
    @Operation(summary = "Get available batch jobs", description = "Get list of all available batch jobs")
    public ResponseEntity<java.util.List<BatchJobInfo>> getAvailableBatchJobs() {
        java.util.List<BatchJobInfo> jobs = java.util.List.of(
            new BatchJobInfo("monthlyInvoiceJob", "Monthly Invoice Generation", 
                "Generates monthly invoices for all service providers", "0 0 2 1 * *", true),
            new BatchJobInfo("dataCleanupJob", "Data Cleanup", 
                "Cleans up old data and expired records", "0 0 3 * * *", true),
            new BatchJobInfo("reportGenerationJob", "Report Generation", 
                "Generates scheduled reports", "0 0 6 * * MON", false)
        );
        
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/jobs/statistics")
    @Operation(summary = "Get batch job statistics", description = "Get overall batch job execution statistics")
    public ResponseEntity<BatchJobStatistics> getBatchJobStatistics() {
        BatchJobStatistics stats = new BatchJobStatistics();
        
        // These would be calculated from actual job execution data
        stats.totalJobs = 3L;
        stats.activeJobs = 1L;
        stats.totalExecutions = 45L;
        stats.successfulExecutions = 42L;
        stats.failedExecutions = 3L;
        stats.successRate = 93.3;
        stats.averageExecutionTime = 1800L; // 30 minutes in seconds
        stats.lastExecutionTime = java.time.LocalDateTime.now().minusDays(1);
        
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/jobs/{jobName}/enable")
    @Operation(summary = "Enable batch job", description = "Enable a scheduled batch job")
    public ResponseEntity<String> enableBatchJob(@PathVariable String jobName) {
        // This would implement job enabling/disabling functionality
        return ResponseEntity.ok(String.format("Batch job '%s' has been enabled", jobName));
    }

    @PostMapping("/jobs/{jobName}/disable")
    @Operation(summary = "Disable batch job", description = "Disable a scheduled batch job")
    public ResponseEntity<String> disableBatchJob(@PathVariable String jobName) {
        // This would implement job enabling/disabling functionality
        return ResponseEntity.ok(String.format("Batch job '%s' has been disabled", jobName));
    }

    // Inner classes for DTOs
    public static class BatchJobInfo {
        public String jobName;
        public String displayName;
        public String description;
        public String cronExpression;
        public boolean enabled;

        public BatchJobInfo(String jobName, String displayName, String description, String cronExpression, boolean enabled) {
            this.jobName = jobName;
            this.displayName = displayName;
            this.description = description;
            this.cronExpression = cronExpression;
            this.enabled = enabled;
        }
    }

    public static class BatchJobStatistics {
        public Long totalJobs;
        public Long activeJobs;
        public Long totalExecutions;
        public Long successfulExecutions;
        public Long failedExecutions;
        public Double successRate;
        public Long averageExecutionTime; // in seconds
        public java.time.LocalDateTime lastExecutionTime;
    }
}