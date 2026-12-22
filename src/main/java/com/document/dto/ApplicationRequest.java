package com.document.dto;

import com.document.enums.ReportFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationRequest {

    @NotNull(message = "Complaint ID is required")
    private Long complaintId;

    private String trackingId;

    private String language = "EN";

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Body is required")
    private String body;

    @NotBlank(message = "Applicant name is required")
    private String applicantName;

    private String applicantPhone;

    @NotBlank(message = "Authority name is required")
    private String authorityName;

    private String authorityDesignation;

    @NotBlank(message = "District is required")
    private String district;

    private ReportFormat format = ReportFormat.PDF;
}