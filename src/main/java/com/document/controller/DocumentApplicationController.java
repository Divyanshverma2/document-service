package com.document.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.document.entity.GeneratedApplication;
import com.document.service.ApplicationService;
import com.document.util.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/documents/complaint/{complaintId}/applications")
@RequiredArgsConstructor
public class DocumentApplicationController {
    private final ApplicationService applicationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<GeneratedApplication>>> getApplications(
            @PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Generated applications",
                applicationService.getByComplaintId(complaintId)));
    }
}
