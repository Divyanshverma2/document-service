package com.document.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.document.dto.DocumentRequest;
import com.document.dto.DocumentResponse;
import com.document.service.DocumentService;
import com.document.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadAlias(
            @Valid @RequestPart("request") DocumentRequest request,
            @RequestPart("file") MultipartFile file) {
        return upload(request, file);
    }

    @PostMapping(value = "/upload/multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> uploadMultiple(
            @Valid @RequestPart("request") DocumentRequest request,
            @RequestPart("files") List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok("Documents uploaded",
                        documentService.uploadMultipleDocuments(request, files)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentResponse>> upload(
            @Valid @RequestPart("request") DocumentRequest request,
            @RequestPart("file") MultipartFile file
    ) {
        DocumentResponse created = documentService.uploadDocument(request, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document uploaded", created));
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getByComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Documents fetched", documentService.getDocumentsByComplaintId(complaintId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentResponse>> getMetadata(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Document metadata", documentService.getDocumentMetadata(id)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        DocumentResponse meta = documentService.getDocumentMetadata(id);
        byte[] bytes = documentService.downloadDocument(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.ok("Document deleted", null));
    }
}