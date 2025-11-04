package com.servicenest.controller;

import com.servicenest.service.ReportingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Advanced Reporting", description = "Advanced reporting and analytics endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class ReportingController {

    @Autowired
    private ReportingService reportingService;

    @GetMapping("/business")
    @Operation(summary = "Generate business report", description = "Generate comprehensive business report")
    public ResponseEntity<ReportingService.BusinessReport> generateBusinessReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        ReportingService.BusinessReport report = reportingService.generateBusinessReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/financial")
    @Operation(summary = "Generate financial report", description = "Generate detailed financial report")
    public ResponseEntity<ReportingService.FinancialReport> generateFinancialReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        ReportingService.FinancialReport report = reportingService.generateFinancialReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/user-activity")
    @Operation(summary = "Generate user activity report", description = "Generate user activity and engagement report")
    public ResponseEntity<ReportingService.UserActivityReport> generateUserActivityReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        ReportingService.UserActivityReport report = reportingService.generateUserActivityReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/provider-performance")
    @Operation(summary = "Generate provider performance report", description = "Generate provider performance analysis")
    public ResponseEntity<ReportingService.ProviderPerformanceReport> generateProviderPerformanceReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        ReportingService.ProviderPerformanceReport report = reportingService.generateProviderPerformanceReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/business/export/json")
    @Operation(summary = "Export business report as JSON", description = "Export business report in JSON format")
    public ResponseEntity<byte[]> exportBusinessReportAsJson(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) throws IOException {
        
        ReportingService.BusinessReport report = reportingService.generateBusinessReport(startDate, endDate);
        byte[] jsonData = reportingService.exportReportAsJson(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDispositionFormData("attachment", "business-report.json");
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(jsonData);
    }

    @GetMapping("/financial/export/json")
    @Operation(summary = "Export financial report as JSON", description = "Export financial report in JSON format")
    public ResponseEntity<byte[]> exportFinancialReportAsJson(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) throws IOException {
        
        ReportingService.FinancialReport report = reportingService.generateFinancialReport(startDate, endDate);
        byte[] jsonData = reportingService.exportReportAsJson(report);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDispositionFormData("attachment", "financial-report.json");
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(jsonData);
    }

    @GetMapping("/templates")
    @Operation(summary = "Get available report templates", description = "Get list of available report templates")
    public ResponseEntity<java.util.List<ReportTemplate>> getReportTemplates() {
        java.util.List<ReportTemplate> templates = java.util.List.of(
            new ReportTemplate("BUSINESS", "Business Report", "Comprehensive business performance report"),
            new ReportTemplate("FINANCIAL", "Financial Report", "Detailed financial analysis and metrics"),
            new ReportTemplate("USER_ACTIVITY", "User Activity Report", "User engagement and activity analysis"),
            new ReportTemplate("PROVIDER_PERFORMANCE", "Provider Performance Report", "Service provider performance metrics"),
            new ReportTemplate("CUSTOM", "Custom Report", "Build your own custom report")
        );
        
        return ResponseEntity.ok(templates);
    }

    @PostMapping("/schedule")
    @Operation(summary = "Schedule recurring report", description = "Schedule a report to be generated automatically")
    public ResponseEntity<String> scheduleRecurringReport(@RequestBody ScheduleReportRequest request) {
        // This would implement report scheduling functionality
        // For now, just return success message
        return ResponseEntity.ok(String.format("Report '%s' scheduled to run %s", 
            request.reportType, request.frequency));
    }

    // Inner classes for request/response DTOs
    public static class ReportTemplate {
        public String type;
        public String name;
        public String description;

        public ReportTemplate(String type, String name, String description) {
            this.type = type;
            this.name = name;
            this.description = description;
        }
    }

    public static class ScheduleReportRequest {
        public String reportType;
        public String frequency; // DAILY, WEEKLY, MONTHLY
        public LocalDateTime startDate;
        public LocalDateTime endDate;
        public String emailRecipients;
        public String format; // JSON, CSV, PDF
    }
}