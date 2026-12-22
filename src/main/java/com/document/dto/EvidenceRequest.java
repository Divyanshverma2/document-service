package com.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EvidenceRequest {

    @NotNull(message = "Complaint ID is required")
    private Long complaintId;

    private String trackingId;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String locationCaptured;

    private String capturedBy;
}