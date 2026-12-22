package com.document.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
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
@RequestMapping("/api/v1/evidences")
@RequiredArgsConstructor
public class EvidenceController {

    private final EvidenceService evidenceService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Evidence>> upload(
            @Valid @RequestPart("request") EvidenceRequest request,
            @RequestPart("file") MultipartFile file
    ) {
        Evidence created = evidenceService.uploadEvidence(request, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Evidence uploaded", created));
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<List<Evidence>>> getByComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Evidences fetched", evidenceService.getEvidenceByComplaintId(complaintId)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        byte[] bytes = evidenceService.downloadEvidence(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"evidence_" + id + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }
}