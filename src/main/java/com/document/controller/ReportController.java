package com.document.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.document.dto.ReportRequest;
import com.document.entity.GeneratedReport;
import com.document.service.ReportService;
import com.document.util.ApiResponse;
import com.document.enums.ReportFormat;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<GeneratedReport>> generate(@Valid @RequestBody ReportRequest request) {
        GeneratedReport report = reportService.generateReport(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Report generated", report));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GeneratedReport>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("All reports", reportService.getAllReports()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GeneratedReport>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Report details", reportService.getReport(id)));
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<List<GeneratedReport>>> getByComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint reports",
                reportService.getReportsByComplaintId(complaintId)));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] bytes = reportService.downloadReportFormat(id, ReportFormat.PDF);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report_" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/{id}/word")
    public ResponseEntity<byte[]> downloadWord(@PathVariable Long id) {
        byte[] bytes = reportService.downloadReportFormat(id, ReportFormat.DOCX);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report_" + id + ".docx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(bytes);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        byte[] bytes = reportService.downloadReport(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report_" + id + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }
}