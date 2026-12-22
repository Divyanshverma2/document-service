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
import org.springframework.web.bind.annotation.PutMapping;

import com.document.dto.ApplicationRequest;
import com.document.entity.GeneratedApplication;
import com.document.service.ApplicationService;
import com.document.enums.ReportFormat;
import com.document.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<GeneratedApplication>> generate(@Valid @RequestBody ApplicationRequest request) {
        GeneratedApplication generated = applicationService.generateApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application generated", generated));
    }

    @PostMapping("/generate-all")
    public ResponseEntity<ApiResponse<List<GeneratedApplication>>> generateAll(
            @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok("Authority applications generated",
                        applicationService.generateAllApplications(request)));
    }

    @GetMapping("/templates")
    public ResponseEntity<ApiResponse<List<String>>> templates() {
        return ResponseEntity.ok(ApiResponse.ok("Application templates",
                List.of("English Application", "Hindi Application", "Gram Pradhan", "SHO", "ASP", "DSP/CO", "Jansunwai")));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GeneratedApplication>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Application fetched", applicationService.getApplication(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GeneratedApplication>> update(
            @PathVariable Long id, @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Application updated",
                applicationService.updateApplication(id, request)));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] bytes = applicationService.downloadApplicationFormat(id, ReportFormat.PDF);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"application_" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/{id}/word")
    public ResponseEntity<byte[]> downloadWord(@PathVariable Long id) {
        byte[] bytes = applicationService.downloadApplicationFormat(id, ReportFormat.DOCX);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"application_" + id + ".docx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(bytes);
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<List<GeneratedApplication>>> getByComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Generated applications", applicationService.getByComplaintId(complaintId)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        byte[] bytes = applicationService.downloadApplication(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"application_" + id + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }
}