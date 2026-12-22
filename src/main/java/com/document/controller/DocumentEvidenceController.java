package com.document.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.document.dto.EvidenceRequest;
import com.document.entity.Evidence;
import com.document.service.EvidenceService;
import com.document.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/documents/complaint/{complaintId}/evidence")
@RequiredArgsConstructor
public class DocumentEvidenceController {
    private final EvidenceService evidenceService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Evidence>>> get(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Evidence documents",
                evidenceService.getEvidenceByComplaintId(complaintId)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Evidence>> add(
            @PathVariable Long complaintId,
            @Valid @RequestPart("request") EvidenceRequest request,
            @RequestPart("file") MultipartFile file) {
        request.setComplaintId(complaintId);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok("Evidence added", evidenceService.uploadEvidence(request, file)));
    }
}
