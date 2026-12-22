package com.document.dto;

import com.document.enums.DocumentCategory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DocumentRequest {

    @NotNull(message = "Complaint ID is required")
    private Long complaintId;

    private String trackingId;

    @NotNull(message = "Document category is required")
    private DocumentCategory category;

    private String uploadedBy;
}