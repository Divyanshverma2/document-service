package com.document.dto;

import com.document.enums.ReportFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReportRequest {

    private Long complaintId;

    @NotBlank(message = "Report title is required")
    private String reportTitle;

    private String district;

    private String departmentName;

    @NotNull(message = "Report format is required")
    private ReportFormat format = ReportFormat.PDF;

    private Integer totalComplaints = 0;

    private Integer escalatedCount = 0;

    private Integer resolvedCount = 0;

    private String summaryNotes;
}